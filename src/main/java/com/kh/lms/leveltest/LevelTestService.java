package com.kh.lms.leveltest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.kh.lms.LmsRows;
import com.kh.lms.diagnosis.DiagnosisService;
import com.kh.lms.rule.RuleAssetService;

/**
 * 레벨테스트 정의(lms_level_test) · 응시 발급(lms_test_attempt, access_token) · 자동채점.
 *
 * 응시는 lms-student 공개 API(/api/public/level-tests/{token}) 가 받아 lms_test_answer 에 저장하고 status=SUBMITTED 로 둔다.
 * 채점은 여기서: 정답은 레거시 khqstn.jungdap(객관식 보기 번호) / khqstnans.answord(주관식), 규칙은 lms_rule_asset 활성 LEVEL_TEST_SCORING.
 * 수치는 코드로만 산출하고 AI 는 쓰지 않는다 (요구사항 2). 채점 후 진단서 DRAFT 를 만들고 설명 문구만 AI 큐에 요청한다.
 */
@Service
public class LevelTestService {

    private static final Logger log = LoggerFactory.getLogger(LevelTestService.class);
    public static final String RULE_CODE = "LEVEL_TEST_SCORING";
    private static final String ATTEMPT_COLUMNS = "a.sn, a.test_sn AS testSn, a.student_sn AS studentSn, a.intake_sn AS intakeSn, a.access_token AS accessToken, "
            + "a.token_expires AS tokenExpires, a.status, a.started_at AS startedAt, a.submitted_at AS submittedAt, a.total_score AS totalScore, a.max_score AS maxScore, "
            + "a.area_scores AS areaScoresJson, a.scored_at AS scoredAt, a.scored_by AS scoredBy, a.created_at AS createdAt, "
            + "t.title AS testTitle, t.legacy_testcode AS legacyTestcode, t.duration_min AS durationMin, s.name AS studentName, m.id AS onlineId, s.grade AS studentGrade, s.school AS studentSchool, s.status AS studentStatus, "
            + "(SELECT d.sn FROM lms_diagnosis d WHERE d.attempt_sn = a.sn ORDER BY d.sn DESC LIMIT 1) AS diagnosisSn, "
            + "(SELECT COUNT(*) FROM lms_test_answer x WHERE x.attempt_sn = a.sn AND x.answer IS NOT NULL AND x.answer <> '') AS answeredCount";

    private final JdbcTemplate jdbc;
    private final RuleAssetService rules;
    private final DiagnosisService diagnoses;
    private final ObjectMapper json;
    private final String studentBaseUrl;
    private final int tokenDays;

    public LevelTestService(JdbcTemplate jdbc, RuleAssetService rules, DiagnosisService diagnoses, ObjectMapper json,
            @Value("${app.student.base-url:http://localhost:8081}") String studentBaseUrl,
            @Value("${app.leveltest.token-days:7}") int tokenDays) {
        this.jdbc = jdbc;
        this.rules = rules;
        this.diagnoses = diagnoses;
        this.json = json;
        this.studentBaseUrl = studentBaseUrl.replaceAll("/+$", "");
        this.tokenDays = tokenDays;
    }

    // ------------------------------------------------------------------ 시험 정의

    public List<Map<String, Object>> listTests() {
        return LmsRows.normalize(jdbc.queryForList("SELECT t.sn, t.title, t.legacy_testcode AS legacyTestcode, t.scoring_rule_sn AS scoringRuleSn, t.duration_min AS durationMin, t.status, t.created_at AS createdAt, "
                + "(SELECT COUNT(*) FROM wiz_test w JOIN khtestqstn r ON r.tsn = w.sn WHERE w.testcode = t.legacy_testcode) AS questionCount, "
                + "(SELECT COUNT(*) FROM lms_test_attempt a WHERE a.test_sn = t.sn) AS attemptCount "
                + "FROM lms_level_test t ORDER BY t.status, t.sn DESC"));
    }

    /** 문항이 연결된 레거시 시험(wiz_test) 목록 — 레벨테스트 정의의 문항 소스 후보. */
    public List<Map<String, Object>> sources() {
        return jdbc.queryForList("SELECT w.testcode, w.testname, w.showset, COUNT(r.qsn) AS questionCount, "
                + "(SELECT `time` FROM wiz_testsub x WHERE x.testcode = w.testcode LIMIT 1) AS durationMin, "
                + "(SELECT GROUP_CONCAT(DISTINCT q.qsri ORDER BY q.qsri) FROM khtestqstn r2 JOIN khqstn q ON q.sn = r2.qsn WHERE r2.tsn = w.sn) AS areas "
                + "FROM wiz_test w JOIN khtestqstn r ON r.tsn = w.sn GROUP BY w.sn, w.testcode, w.testname, w.showset HAVING questionCount > 0 ORDER BY questionCount DESC, w.testcode");
    }

    @Transactional
    public Map<String, Object> createTest(String title, String legacyTestcode, Integer durationMin, String actor) {
        if (title == null || title.isBlank() || title.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제목은 1~100자여야 합니다.");
        }
        if (legacyTestcode == null || legacyTestcode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문항 소스 시험 코드(legacyTestcode)가 필요합니다.");
        }
        Integer qn = jdbc.queryForObject("SELECT COUNT(*) FROM wiz_test w JOIN khtestqstn r ON r.tsn = w.sn WHERE w.testcode = ?", Integer.class, legacyTestcode.strip());
        if (qn == null || qn == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "해당 시험 코드에 연결된 문항이 없습니다: " + legacyTestcode);
        }
        Long ruleSn = rules.active(RULE_CODE).map(r -> ((Number) r.get("sn")).longValue()).orElse(null);
        jdbc.update("INSERT INTO lms_level_test (title, legacy_testcode, scoring_rule_sn, duration_min, status) VALUES (?, ?, ?, ?, 'ACTIVE')",
                title.strip(), legacyTestcode.strip(), ruleSn, durationMin);
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        log.info("level test {} created by {} (source {}, {} questions)", sn, actor, legacyTestcode, qn);
        return listTests().stream().filter(t -> ((Number) t.get("sn")).longValue() == sn).findFirst().orElseThrow();
    }

    @Transactional
    public void setTestStatus(long sn, String status) {
        if (!"ACTIVE".equals(status) && !"RETIRED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status 는 ACTIVE 또는 RETIRED 여야 합니다.");
        }
        if (jdbc.update("UPDATE lms_level_test SET status = ? WHERE sn = ?", status, sn) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "레벨테스트 정의가 없습니다.");
        }
    }

    // ------------------------------------------------------------------ 발급

    public String url(String token) {
        return studentBaseUrl + "/level-test/" + token;
    }

    /**
     * 응시 링크 발급. 같은 학생·시험에 열린(ISSUED/IN_PROGRESS) 응시가 있으면 새로 만들지 않고 그 링크를 돌려준다.
     * 알림톡은 업체 미정이라 lms_notification 에 MOCK 발송 이력만 남긴다.
     */
    @Transactional
    public Map<String, Object> issue(long studentSn, Long intakeSn, Long testSn, String actor) {
        List<Map<String, Object>> student = jdbc.queryForList("SELECT s.sn, s.name, g.phone FROM lms_student s LEFT JOIN lms_guardian g ON g.sn = s.guardian_sn WHERE s.sn = ?", studentSn);
        if (student.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "학생이 없습니다: " + studentSn);
        }
        if (testSn == null) {
            List<Long> active = jdbc.queryForList("SELECT sn FROM lms_level_test WHERE status = 'ACTIVE' ORDER BY sn DESC LIMIT 1", Long.class);
            if (active.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "활성 레벨테스트 정의가 없습니다. 먼저 레벨테스트를 등록하세요.");
            }
            testSn = active.get(0);
        } else if (jdbc.queryForObject("SELECT COUNT(*) FROM lms_level_test WHERE sn = ? AND status = 'ACTIVE'", Integer.class, testSn) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "활성 상태가 아닌 레벨테스트입니다: " + testSn);
        }
        List<Long> open = jdbc.queryForList("SELECT sn FROM lms_test_attempt WHERE student_sn = ? AND test_sn = ? AND status IN ('ISSUED','IN_PROGRESS') "
                + "AND (token_expires IS NULL OR token_expires > NOW()) ORDER BY sn DESC LIMIT 1", Long.class, studentSn, testSn);
        long attemptSn;
        boolean reused = !open.isEmpty();
        if (reused) {
            attemptSn = open.get(0);
        } else {
            String token = UUID.randomUUID().toString().replace("-", "");
            jdbc.update("INSERT INTO lms_test_attempt (test_sn, student_sn, intake_sn, access_token, token_expires, status) VALUES (?, ?, ?, ?, NOW() + INTERVAL ? DAY, 'ISSUED')",
                    testSn, studentSn, intakeSn, token, tokenDays);
            attemptSn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            String phone = (String) student.get(0).get("phone");
            if (phone != null && !phone.isBlank()) {
                jdbc.update("INSERT INTO lms_notification (student_sn, channel, recipient_phone, template_code, payload, status, provider, attempts, sent_at) "
                        + "VALUES (?, 'ALIMTALK', ?, 'LEVEL_TEST_LINK', ?, 'SENT', 'MOCK', 1, NOW())",
                        studentSn, phone, toJson(Map.of("studentName", student.get(0).get("name"), "url", url(token), "expiresDays", tokenDays)));
            }
            if (intakeSn != null) {
                jdbc.update("INSERT INTO lms_intake_log (intake_sn, from_status, to_status, note, actor) SELECT sn, status, status, ?, ? FROM lms_intake WHERE sn = ?",
                        "레벨테스트 링크 발급: attempt_sn=" + attemptSn, actor, intakeSn);
            }
            log.info("level test attempt {} issued for student {} by {}", attemptSn, studentSn, actor);
        }
        Map<String, Object> out = attemptDetail(attemptSn);
        out.put("reused", reused);
        return out;
    }

    // ------------------------------------------------------------------ 조회

    public Map<String, Object> listAttempts(String status, String q, Long studentSn, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            where.append(" AND a.status = ?");
            args.add(status.toUpperCase());
        }
        if (studentSn != null) {
            where.append(" AND a.student_sn = ?");
            args.add(studentSn);
        }
        if (q != null && !q.isBlank()) {
            where.append(" AND (s.name LIKE ? OR t.title LIKE ?)");
            args.add("%" + q.strip() + "%");
            args.add("%" + q.strip() + "%");
        }
        int safeSize = Math.max(5, Math.min(size, 100));
        int safePage = Math.max(1, page);
        String from = " FROM lms_test_attempt a JOIN lms_level_test t ON t.sn = a.test_sn JOIN lms_student s ON s.sn = a.student_sn LEFT JOIN wiz_member m ON m.id = s.userid";
        Integer total = jdbc.queryForObject("SELECT COUNT(*)" + from + where, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> items = jdbc.queryForList("SELECT " + ATTEMPT_COLUMNS + from + where + " ORDER BY a.created_at DESC, a.sn DESC LIMIT ? OFFSET ?", args.toArray());
        items.forEach(this::decorate);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", safePage);
        body.put("size", safeSize);
        body.put("totalItems", total);
        body.put("totalPages", Math.max(1, (total + safeSize - 1) / safeSize));
        body.put("items", items);
        return body;
    }

    public Map<String, Object> stats() {
        Map<String, Object> by = new LinkedHashMap<>();
        for (String s : List.of("ISSUED", "IN_PROGRESS", "SUBMITTED", "SCORED")) {
            by.put(s, 0);
        }
        for (Map<String, Object> r : jdbc.queryForList("SELECT status, COUNT(*) AS cnt FROM lms_test_attempt GROUP BY status")) {
            by.put(String.valueOf(r.get("status")), ((Number) r.get("cnt")).intValue());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("byStatus", by);
        out.put("activeTests", jdbc.queryForObject("SELECT COUNT(*) FROM lms_level_test WHERE status = 'ACTIVE'", Integer.class));
        out.put("expired", jdbc.queryForObject("SELECT COUNT(*) FROM lms_test_attempt WHERE status IN ('ISSUED','IN_PROGRESS') AND token_expires < NOW()", Integer.class));
        return out;
    }

    public Optional<Map<String, Object>> findAttempt(long sn) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + ATTEMPT_COLUMNS
                + " FROM lms_test_attempt a JOIN lms_level_test t ON t.sn = a.test_sn JOIN lms_student s ON s.sn = a.student_sn LEFT JOIN wiz_member m ON m.id = s.userid WHERE a.sn = ?", sn);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(decorate(rows.get(0)));
    }

    /** 응시 상세: 문항별 응답·정답·정오 (운영자용, 정답 포함). */
    public Map<String, Object> attemptDetail(long sn) {
        Map<String, Object> a = findAttempt(sn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "응시 건이 없습니다."));
        Map<String, Object> out = new LinkedHashMap<>(a);
        Map<String, Map<String, Object>> answers = new LinkedHashMap<>();
        for (Map<String, Object> r : jdbc.queryForList("SELECT question_ref, answer, correct, score, max_score, answered_at FROM lms_test_answer WHERE attempt_sn = ?", sn)) {
            answers.put(String.valueOf(r.get("question_ref")), r);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Question q : questions(String.valueOf(a.get("legacyTestcode")))) {
            Map<String, Object> r = answers.get(q.id);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", q.id);
            item.put("no", q.order);
            item.put("area", q.area);
            item.put("areaLabel", LmsRows.areaLabel(q.area));
            item.put("title", q.title);
            item.put("options", q.options);
            item.put("answerMode", q.choice() ? "choice" : "text");
            item.put("correctAnswer", q.choice() ? q.correctChoice : String.join(" / ", q.textAnswers));
            item.put("gradable", q.gradable());
            item.put("answer", r == null ? null : r.get("answer"));
            item.put("correct", r == null ? null : r.get("correct"));
            item.put("score", r == null ? null : r.get("score"));
            item.put("maxScore", r == null ? null : r.get("max_score"));
            item.put("answeredAt", r == null ? null : r.get("answered_at"));
            items.add(LmsRows.normalize(item));
        }
        out.put("questions", items);
        return out;
    }

    private Map<String, Object> decorate(Map<String, Object> row) {
        LmsRows.normalize(row);
        row.put("url", url(String.valueOf(row.get("accessToken"))));
        Object js = row.remove("areaScoresJson");
        row.put("areaScores", js == null ? null : fromJson(String.valueOf(js)));
        return row;
    }

    // ------------------------------------------------------------------ 채점

    public record Question(String id, int order, String area, String title, List<String> options, String correctChoice, List<String> textAnswers) {
        boolean choice() {
            return !options.isEmpty();
        }

        boolean gradable() {
            return choice() ? correctChoice != null : !textAnswers.isEmpty();
        }
    }

    public List<Question> questions(String testCode) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT q.sn AS id, q.qsri AS area, q.title, q.qstsubject AS question, q.ans1, q.ans2, q.ans3, q.ans4, q.ans5, q.jungdap, "
                + "(SELECT GROUP_CONCAT(a.answord SEPARATOR '\u0001') FROM khqstnans a WHERE a.qstsn = q.sn) AS textAnswers "
                + "FROM wiz_test t JOIN khtestqstn r ON r.tsn = t.sn JOIN khqstn q ON q.sn = r.qsn WHERE t.testcode = ? ORDER BY r.tord, q.sn", testCode);
        List<Question> out = new ArrayList<>();
        int order = 0;
        for (Map<String, Object> r : rows) {
            List<String> options = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                String v = text(r.get("ans" + i));
                if (!v.isBlank()) {
                    options.add(v);
                }
            }
            String jungdap = text(r.get("jungdap")).trim();
            String correctChoice = null;
            if (!options.isEmpty()) {
                if (jungdap.matches("[1-5]") && Integer.parseInt(jungdap) <= options.size()) {
                    correctChoice = jungdap;
                } else {
                    for (int i = 0; i < options.size(); i++) {
                        if (!jungdap.isEmpty() && options.get(i).trim().equalsIgnoreCase(jungdap)) {
                            correctChoice = String.valueOf(i + 1);
                        }
                    }
                }
            }
            List<String> textAnswers = new ArrayList<>();
            for (String t : text(r.get("textAnswers")).split("\u0001")) {
                if (!t.isBlank()) {
                    textAnswers.add(t.trim());
                }
            }
            if (options.isEmpty() && textAnswers.isEmpty() && !jungdap.isEmpty()) {
                textAnswers.add(jungdap);
            }
            String title = text(r.get("title")).isBlank() ? plain(r.get("question")) : text(r.get("title"));
            out.add(new Question(String.valueOf(r.get("id")), ++order, LmsRows.areaCode(text(r.get("area"))), title, options, correctChoice, textAnswers));
        }
        return out;
    }

    /** 채점 규칙(JSON). 없거나 깨졌으면 기본값. */
    public Map<String, Object> scoringRule() {
        Map<String, Object> dflt = new LinkedHashMap<>();
        dflt.put("areas", List.of("GRAMMAR", "VOCAB", "READING", "LISTENING", "WRITING"));
        dflt.put("pointsPerItem", 1);
        dflt.put("levelBands", List.of(Map.of("level", "A", "minPct", 85), Map.of("level", "B", "minPct", 65), Map.of("level", "C", "minPct", 0)));
        return rules.active(RULE_CODE).map(r -> {
            Map<String, Object> m = fromJson(String.valueOf(r.get("content")));
            if (m == null) {
                return dflt;
            }
            m.put("ruleSn", r.get("sn"));
            m.put("ruleVersion", r.get("version"));
            return m;
        }).orElse(dflt);
    }

    @SuppressWarnings("unchecked")
    public static String levelFor(double pct, Map<String, Object> rule) {
        List<Map<String, Object>> bands = new ArrayList<>((List<Map<String, Object>>) rule.getOrDefault("levelBands", List.of()));
        bands.sort((x, y) -> Double.compare(num(y.get("minPct")), num(x.get("minPct"))));
        for (Map<String, Object> b : bands) {
            if (pct >= num(b.get("minPct"))) {
                return String.valueOf(b.get("level"));
            }
        }
        return bands.isEmpty() ? "C" : String.valueOf(bands.get(bands.size() - 1).get("level"));
    }

    /**
     * 제출된 응시를 채점한다. 문항별 정오·점수를 lms_test_answer 에, 합계·영역별 점수를 lms_test_attempt 에 쓰고 진단서 DRAFT 를 만든다.
     * actor="AUTO" 는 워커. 운영자는 SCORED 건도 재채점할 수 있다(진단서는 새로 만들지 않고 수치만 갱신).
     */
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> score(long attemptSn, String actor) {
        Map<String, Object> a = findAttempt(attemptSn).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "응시 건이 없습니다."));
        String status = String.valueOf(a.get("status"));
        boolean rescore = "SCORED".equals(status);
        if (!"SUBMITTED".equals(status) && !(rescore && !"AUTO".equals(actor))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, status + " 상태는 채점할 수 없습니다. (SUBMITTED 만 채점)");
        }
        Map<String, Object> rule = scoringRule();
        double points = num(rule.getOrDefault("pointsPerItem", 1));
        Map<String, Double> weights = new LinkedHashMap<>();
        if (rule.get("areaWeights") instanceof Map<?, ?> w) {
            w.forEach((k, v) -> weights.put(String.valueOf(k), num(v)));
        }
        Map<String, Object> saved = new LinkedHashMap<>();
        for (Map<String, Object> r : jdbc.queryForList("SELECT question_ref, answer FROM lms_test_answer WHERE attempt_sn = ?", attemptSn)) {
            saved.put(String.valueOf(r.get("question_ref")), r.get("answer"));
        }
        Map<String, double[]> byArea = new LinkedHashMap<>();
        for (Object area : (List<Object>) rule.getOrDefault("areas", List.of())) {
            byArea.put(String.valueOf(area), new double[2]);
        }
        double total = 0;
        double max = 0;
        int gradable = 0;
        for (Question q : questions(String.valueOf(a.get("legacyTestcode")))) {
            String answer = saved.get(q.id) == null ? "" : String.valueOf(saved.get(q.id)).trim();
            Boolean correct = null;
            double itemMax = 0;
            if (q.gradable()) {
                itemMax = points * weights.getOrDefault(q.area, 1.0);
                gradable++;
                if (q.choice()) {
                    correct = answer.equals(q.correctChoice);
                } else {
                    correct = q.textAnswers.stream().anyMatch(t -> t.equalsIgnoreCase(answer));
                }
            }
            double itemScore = Boolean.TRUE.equals(correct) ? itemMax : 0;
            total += itemScore;
            max += itemMax;
            byArea.computeIfAbsent(q.area, k -> new double[2]);
            byArea.get(q.area)[0] += itemScore;
            byArea.get(q.area)[1] += itemMax;
            jdbc.update("INSERT INTO lms_test_answer (attempt_sn, question_ref, question_no, area_code, answer, correct, score, max_score) VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE question_no = VALUES(question_no), area_code = VALUES(area_code), correct = VALUES(correct), score = VALUES(score), max_score = VALUES(max_score)",
                    attemptSn, q.id, q.order, q.area, answer.isEmpty() ? null : answer, correct == null ? null : (correct ? "Y" : "N"), itemScore, itemMax);
        }
        if (gradable == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "채점 가능한 문항이 없습니다 (정답 미등록). 시험 정의를 확인하세요.");
        }
        double pct = max == 0 ? 0 : total * 100.0 / max;
        String level = levelFor(pct, rule);
        Map<String, Object> areaScores = new LinkedHashMap<>();
        for (Map.Entry<String, double[]> e : byArea.entrySet()) {
            if (e.getValue()[1] == 0 && !((List<Object>) rule.getOrDefault("areas", List.of())).contains(e.getKey())) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("score", round(e.getValue()[0]));
            m.put("max", round(e.getValue()[1]));
            double apct = e.getValue()[1] == 0 ? 0 : e.getValue()[0] * 100.0 / e.getValue()[1];
            m.put("pct", round(apct));
            m.put("level", e.getValue()[1] == 0 ? null : levelFor(apct, rule));
            areaScores.put(e.getKey(), m);
        }
        jdbc.update("UPDATE lms_test_attempt SET total_score = ?, max_score = ?, area_scores = ?, status = 'SCORED', scored_at = NOW(), scored_by = ? WHERE sn = ?",
                round(total), round(max), toJson(areaScores), actor, attemptSn);
        jdbc.update("UPDATE lms_student SET status = 'TESTED' WHERE sn = ? AND status = 'PROSPECT'", a.get("studentSn"));
        long studentSn = ((Number) a.get("studentSn")).longValue();
        if (rescore && a.get("diagnosisSn") != null) {
            diagnoses.refreshScores(((Number) a.get("diagnosisSn")).longValue(), areaScores, level, round(total), round(max), rule, actor);
        } else {
            diagnoses.createFromAttempt(attemptSn, studentSn, areaScores, level, round(total), round(max), rule, actor);
        }
        log.info("attempt {} scored by {}: {}/{} ({}%) level {}", attemptSn, actor, round(total), round(max), round(pct), level);
        return attemptDetail(attemptSn);
    }

    /** 워커용: SUBMITTED 응시를 최대 limit 건 채점. 한 건 실패가 나머지를 막지 않는다. */
    public int scorePending(int limit) {
        List<Long> pending = jdbc.queryForList("SELECT sn FROM lms_test_attempt WHERE status = 'SUBMITTED' ORDER BY submitted_at LIMIT ?", Long.class, limit);
        int n = 0;
        for (Long sn : pending) {
            try {
                score(sn, "AUTO");
                n++;
            } catch (RuntimeException e) {
                log.warn("auto-score failed for attempt {}: {}", sn, e.getMessage());
            }
        }
        return n;
    }

    // ------------------------------------------------------------------ helpers

    private static String text(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static String plain(Object o) {
        String s = text(o).replaceAll("<[^>]+>", " ").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim();
        return s.length() > 200 ? s.substring(0, 200) + "…" : s;
    }

    private static double num(Object o) {
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }

    private static BigDecimal round(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    private String toJson(Object o) {
        try {
            return json.writeValueAsString(o);
        } catch (JacksonException e) {
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Object> fromJson(String s) {
        try {
            return json.readValue(s, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception e) {
            return null;
        }
    }
}
