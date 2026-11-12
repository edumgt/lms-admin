package com.khsmart.surveypool;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Answer accuracy by the attributes of questions actually belonging to an exam.
 * A single-area paper still has meaningful type/difficulty axes.
 */
@Service
public class ExamRadarService {
    private final JdbcTemplate jdbc;

    public ExamRadarService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> analyze(String testcode, String userid) {
        if (testcode == null || testcode.isBlank() || userid == null || userid.isBlank()) {
            return List.of();
        }
        List<Map<String, Object>> answers = jdbc.queryForList("""
                SELECT e.usersessionid, e.jumsu, COALESCE(q.qsri, uc.codename) AS area,
                       COALESCE(q.qstype, wq.qtype) AS questionType,
                       q.qsdi AS difficulty, q.keywrd AS keyword
                  FROM edmsaveexam e
                  LEFT JOIN wiz_test t ON t.testcode = e.examno
                  LEFT JOIN khqstn q ON q.sn = CAST(COALESCE(NULLIF(e.qsn, ''), SUBSTRING_INDEX(e.edumgtsolutionanshidden, '||', 1)) AS UNSIGNED)
                       AND EXISTS (SELECT 1 FROM khtestqstn r WHERE r.tsn = t.sn AND r.qsn = q.sn)
                  LEFT JOIN wiz_question wq ON wq.idx = CAST(SUBSTRING_INDEX(e.edumgtsolutionanshidden, '||', 1) AS UNSIGNED)
                       AND COALESCE(t.testicon, '') <> 'DBT'
                  LEFT JOIN usercode uc ON uc.code = wq.qtype
                 WHERE e.examno = ?
                """, testcode);
        if (answers.isEmpty()) {
            return List.of();
        }

        Groups mine = new Groups();
        Groups population = new Groups();
        for (Map<String, Object> row : answers) {
            double credit = credit(row.get("jumsu"));
            population.add(row, credit);
            if (userid.equals(row.get("usersessionid"))) mine.add(row, credit);
        }
        if (mine.areas.isEmpty()) return List.of();

        List<Map<String, Object>> result = new ArrayList<>();
        append(result, mine.areas, population.areas, 5);
        if (result.size() < 3) append(result, mine.types, population.types, 2);
        if (result.size() < 3) append(result, mine.difficulties, population.difficulties, 3);
        if (result.size() < 3) append(result, mine.keywords, population.keywords, 3);
        return result;
    }

    private static double credit(Object value) {
        if (value == null) return 0;
        try {
            return Math.max(0, Math.min(1, Double.parseDouble(String.valueOf(value))));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String label(Object value, String fallback) {
        String text = value == null ? "" : String.valueOf(value).strip();
        return text.isEmpty() ? fallback : text;
    }

    private static void add(Map<String, Score> groups, String label, double credit) {
        Score score = groups.computeIfAbsent(label, key -> new Score());
        score.count++;
        score.correct += credit;
    }

    private static void append(List<Map<String, Object>> out, Map<String, Score> groups,
            Map<String, Score> population, int limit) {
        groups.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Score>>comparingInt(e -> e.getValue().count).reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(limit)
                .forEach(e -> {
                    if (out.stream().anyMatch(row -> e.getKey().equals(row.get("codename")))) return;
                    Score score = e.getValue();
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("codename", e.getKey());
                    row.put("sjpoint", BigDecimal.valueOf(score.correct * 100 / score.count)
                            .setScale(1, RoundingMode.HALF_UP));
                    Score all = population.get(e.getKey());
                    row.put("averagePoint", BigDecimal.valueOf(all.correct * 100 / all.count)
                            .setScale(1, RoundingMode.HALF_UP));
                    row.put("questionCount", score.count);
                    row.put("correctCount", BigDecimal.valueOf(score.correct).setScale(1, RoundingMode.HALF_UP));
                    out.add(row);
                });
    }

    private static class Score {
        int count;
        double correct;
    }

    private static class Groups {
        final Map<String, Score> areas = new LinkedHashMap<>();
        final Map<String, Score> types = new LinkedHashMap<>();
        final Map<String, Score> difficulties = new LinkedHashMap<>();
        final Map<String, Score> keywords = new LinkedHashMap<>();

        void add(Map<String, Object> row, double credit) {
            ExamRadarService.add(areas, "영역 " + label(row.get("area"), "기타"), credit);
            ExamRadarService.add(types, "유형 " + label(row.get("questionType"), "미분류"), credit);
            ExamRadarService.add(difficulties, "난도 " + label(row.get("difficulty"), "미분류"), credit);
            String keyword = label(row.get("keyword"), "기타");
            ExamRadarService.add(keywords, "주제 " + (keyword.length() > 14 ? keyword.substring(0, 14) + "…" : keyword), credit);
        }
    }
}
