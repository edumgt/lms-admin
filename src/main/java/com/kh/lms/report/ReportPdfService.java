package com.kh.lms.report;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * 학부모 리포트 PDF (알림톡 첨부용 · 월간 요약). A4 한 장에 학습활동 방사형 차트를 중심으로 요약한다.
 * 수치는 모두 {@link ReportService#buildMetrics} 가 계산한 값을 그대로 그린다 — 여기서 다시 계산하지 않는다.
 *
 * 구성: 머리글 → 핵심 지표 4개 → [학습활동 방사형(이번 기간 vs 직전 기간) | 영역별 성취도 막대 · 오답 영역]
 *       → (월간) 주차별 흐름 → 선생님 코멘트 → 다음 학습.
 * 색: 계열은 파랑(이번 기간)·주황(직전 기간) 두 가지뿐이고 글자는 항상 잉크색(계열색을 글자에 쓰지 않는다).
 */
@Service
public class ReportPdfService {

    // 잉크·면
    private static final int INK = 0x0b0b0b;
    private static final int INK_2 = 0x52514e;
    private static final int INK_3 = 0x7a7974;
    private static final int GRID = 0xd9d8d2;
    private static final int TILE = 0xf5f4f0;
    private static final int TRACK = 0xeceae4;
    // 계열 (dataviz 기본 팔레트 1·2번, 흰 바탕 검증 통과)
    private static final int CURRENT = 0x2a78d6;
    private static final int PREVIOUS = 0xeb6834;

    private static final float W = PDRectangle.A4.getWidth();
    private static final float H = PDRectangle.A4.getHeight();
    private static final float M = 40;
    private static final float CW = W - 2 * M;

    /** 방사형 축: 라벨과 값을 꺼내는 경로. 모두 0~100 (%) 이라 한 축척을 쓴다. */
    private static final String[][] AXES = {
            { "출석률", "attendance", "rate" },
            { "정시 출석", "attendance", "onTime" },
            { "숙제 제출", "homework", "submitRate" },
            { "숙제 정답률", "homework", "scorePct" },
            { "테스트 성취도", "achievement", "overallPct" },
    };
    private static final String[] AREA_ORDER = { "GRAMMAR", "VOCAB", "READING", "LISTENING", "WRITING" };
    private static final String[] AREA_LABEL = { "문법", "어휘", "독해", "듣기", "쓰기" };

    private final String fontDir;

    public ReportPdfService(@Value("${app.report.pdf-font-dir:/usr/share/fonts/truetype/nanum}") String fontDir) {
        this.fontDir = fontDir;
    }

    /** 주차별 요약 한 줄 (월간 리포트). */
    public record Week(String label, Double attendance, Double homework, Double test) {
    }

    /**
     * @param report   ReportService.detail() (metrics, studentName, className, periodFrom/To, finalText/draftText …)
     * @param previous 직전 같은 길이 기간의 집계 (비교용, 없으면 null)
     * @param weeks    월간 요약일 때 주차별 집계, 아니면 빈 목록
     */
    @SuppressWarnings("unchecked")
    public byte[] render(Map<String, Object> report, Map<String, Object> previous, List<Week> weeks) {
        Map<String, Object> metrics = report.get("metrics") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
        boolean monthly = !weeks.isEmpty();
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDFont regular = load(doc, "NanumGothic.ttf");
            PDFont bold = load(doc, "NanumGothicBold.ttf");
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                Canvas c = new Canvas(cs, regular, bold);
                float y = H - M;

                // ── 머리글
                c.text(monthly ? "월간 학습 요약 리포트" : "학습 리포트", M, y - 16, 18, true, INK);
                String period = report.get("periodFrom") + " ~ " + report.get("periodTo");
                c.textRight(period, W - M, y - 10, 10, false, INK_2);
                c.textRight("발행 " + LocalDate.now(), W - M, y - 24, 8.5f, false, INK_3);
                String who = str(report.get("studentName")) + " 학생";
                String sub = join(" · ", str(report.get("className")), report.get("studentLevel") == null ? null : "레벨 " + report.get("studentLevel"), str(report.get("studentGrade")));
                c.text(who, M, y - 40, 12, true, INK);
                c.text(sub, M + c.width(who, 12, true) + 10, y - 40, 10, false, INK_2);
                y -= 52;
                c.line(M, y, W - M, y, 1f, INK);
                y -= 14;

                // ── 핵심 지표 4개 (숫자가 주인공: 차트 대신 타일)
                String[] kLabel = { "출석률", "숙제 제출률", "테스트 성취도", "숙제 정답률" };
                Double[] kNow = { val(metrics, "attendance", "rate"), val(metrics, "homework", "submitRate"), val(metrics, "achievement", "overallPct"), val(metrics, "homework", "scorePct") };
                Double[] kPrev = { val(previous, "attendance", "rate"), val(previous, "homework", "submitRate"), val(previous, "achievement", "overallPct"), val(previous, "homework", "scorePct") };
                String[] kNote = { attendanceNote(metrics), homeworkNote(metrics), testNote(metrics), "" };
                float gap = 10;
                float tw = (CW - 3 * gap) / 4;
                float th = 74;
                for (int i = 0; i < 4; i++) {
                    float x = M + i * (tw + gap);
                    c.roundRect(x, y - th, tw, th, 6, TILE);
                    c.text(kLabel[i], x + 10, y - 16, 8.5f, false, INK_2);
                    c.text(kNow[i] == null ? "기록 없음" : pct(kNow[i]), x + 10, y - 38, kNow[i] == null ? 12 : 19, true, kNow[i] == null ? INK_3 : INK);
                    // 근거(몇 회·몇 건)와 직전 대비 변화는 줄을 나눠 겹치지 않게
                    c.text(kNote[i], x + 10, y - 52, 7.5f, false, INK_2);
                    c.text(delta(kNow[i], kPrev[i]), x + 10, y - 64, 7.5f, false, INK_3);
                }
                y -= th + 18;

                // ── 방사형 (왼쪽) · 영역별 성취도 (오른쪽)
                float leftW = 268;
                float rightX = M + leftW + 18;
                float rightW = CW - leftW - 18;
                float blockH = 250;
                c.text("학습활동 한눈에 보기", M, y - 10, 11, true, INK);
                // 직전 기간은 이번 기간에 값이 있는 축을 모두 갖췄을 때만 겹쳐 그린다. 빈 축을 0 으로 그리면 "급락"처럼 보여 오해를 만든다.
                boolean prevAny = previous != null && java.util.Arrays.stream(AXES).anyMatch(a -> axis(previous, a) != null);
                boolean hasPrev = prevAny && java.util.Arrays.stream(AXES).allMatch(a -> axis(metrics, a) == null || axis(previous, a) != null);
                // 범례: 계열이 둘 이상일 때만
                if (hasPrev) {
                    float lx = M + leftW - 118;
                    c.swatch(lx, y - 9, CURRENT);
                    c.text("이번 기간", lx + 13, y - 10, 8, false, INK_2);
                    c.swatch(lx + 62, y - 9, PREVIOUS);
                    c.text("직전 기간", lx + 75, y - 10, 8, false, INK_2);
                }
                radar(c, M + leftW / 2, y - 22 - (blockH - 22) / 2 + 2, 78, metrics, hasPrev ? previous : null);
                if (prevAny && !hasPrev) {
                    c.text("직전 기간은 일부 항목의 기록이 없어 겹쳐 그리지 않았습니다.", M, y - blockH + 4, 7.5f, false, INK_3);
                }

                c.text("영역별 성취도 (데일리 테스트)", rightX, y - 10, 11, true, INK);
                float by = y - 30;
                Map<String, Object> byArea = metrics.get("achievement") instanceof Map<?, ?> a && a.get("byArea") instanceof Map<?, ?> b ? (Map<String, Object>) b : Map.of();
                for (int i = 0; i < AREA_ORDER.length; i++) {
                    Double p = byArea.get(AREA_ORDER[i]) instanceof Map<?, ?> row ? num(row.get("pct")) : null;
                    c.text(AREA_LABEL[i], rightX, by - 3, 9, false, INK_2);
                    float bx = rightX + 34;
                    float bw = rightW - 34 - 46;
                    c.roundRect(bx, by - 6, bw, 8, 4, TRACK);
                    if (p != null && p > 0) {
                        c.roundRect(bx, by - 6, Math.max(8, bw * (float) Math.min(100, p) / 100f), 8, 4, CURRENT);
                    }
                    c.textRight(p == null ? "기록 없음" : pct(p), rightX + rightW, by - 3, p == null ? 7.5f : 9, p != null, p == null ? INK_3 : INK);
                    by -= 20;
                }
                by -= 8;
                c.text("오답이 많은 영역 (숙제)", rightX, by, 11, true, INK);
                by -= 18;
                List<Map<String, Object>> mistakes = metrics.get("mistakes") instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
                int shown = 0;
                for (Map<String, Object> x : mistakes) {
                    Double wrong = num(x.get("wrong"));
                    if (wrong == null || wrong == 0 || shown == 3) {
                        continue;
                    }
                    c.text((shown + 1) + ". " + str(x.get("label")), rightX, by, 9, false, INK);
                    c.textRight(fmt(wrong) + "문항 오답 / 채점 " + fmt(num(x.get("graded"))) + "문항 (" + pct(num(x.get("wrongPct"))) + ")", rightX + rightW, by, 8.5f, false, INK_2);
                    by -= 15;
                    shown++;
                }
                if (shown == 0) {
                    c.text("이 기간에 채점된 숙제 오답이 없습니다.", rightX, by, 8.5f, false, INK_3);
                }
                y -= blockH + 6;

                // ── 월간: 주차별 흐름 (세 지표 모두 % — 같은 축척의 작은 막대)
                if (monthly) {
                    c.line(M, y, W - M, y, 0.5f, GRID);
                    y -= 16;
                    c.text("주차별 흐름", M, y, 11, true, INK);
                    y -= 16;
                    float[] colX = { M, M + 120, M + 120 + 132, M + 120 + 264 };
                    String[] head = { "주차", "출석률", "숙제 제출률", "테스트 성취도" };
                    for (int i = 0; i < head.length; i++) {
                        c.text(head[i], colX[i], y, 8.5f, false, INK_3);
                    }
                    y -= 5;
                    c.line(M, y, W - M, y, 0.5f, GRID);
                    for (Week w : weeks) {
                        y -= 15;
                        c.text(w.label(), colX[0], y, 8.5f, false, INK_2);
                        Double[] v = { w.attendance(), w.homework(), w.test() };
                        for (int i = 0; i < 3; i++) {
                            float bx = colX[i + 1];
                            c.roundRect(bx, y - 1, 70, 6, 3, TRACK);
                            if (v[i] != null && v[i] > 0) {
                                c.roundRect(bx, y - 1, Math.max(6, 70 * (float) Math.min(100, v[i]) / 100f), 6, 3, CURRENT);
                            }
                            c.text(v[i] == null ? "-" : pct(v[i]), bx + 76, y, 8.5f, v[i] != null, v[i] == null ? INK_3 : INK);
                        }
                    }
                    y -= 14;
                }

                // ── 선생님 코멘트
                c.line(M, y, W - M, y, 0.5f, GRID);
                y -= 16;
                c.text("선생님 코멘트", M, y, 11, true, INK);
                y -= 16;
                String comment = str(report.get("finalText"));
                if (comment.isBlank()) {
                    comment = str(report.get("draftText"));
                }
                if (comment.isBlank()) {
                    comment = "작성된 코멘트가 없습니다.";
                }
                int maxLines = monthly ? 5 : 8;
                List<String> lines = c.wrap(comment, 9.5f, CW);
                for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
                    String line = i == maxLines - 1 && lines.size() > maxLines ? lines.get(i) + " …" : lines.get(i);
                    c.text(line, M, y, 9.5f, false, INK);
                    y -= 14;
                }
                y -= 6;

                // ── 테스트 기록 (자리가 남을 때: 주간 리포트는 근거가 되는 시험을 그대로 보여 준다)
                List<Map<String, Object>> tests = metrics.get("achievement") instanceof Map<?, ?> a && a.get("tests") instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
                int testRows = Math.min(tests.size(), monthly ? 4 : 6);
                if (testRows > 0 && y - (48 + testRows * 14) > 190) {
                    c.line(M, y, W - M, y, 0.5f, GRID);
                    y -= 16;
                    c.text("테스트 기록", M, y, 11, true, INK);
                    if (tests.size() > testRows) {
                        c.textRight("최근 " + testRows + "건 / 전체 " + tests.size() + "건", W - M, y, 8, false, INK_3);
                    }
                    y -= 16;
                    c.text("날짜", M, y, 8.5f, false, INK_3);
                    c.text("테스트", M + 80, y, 8.5f, false, INK_3);
                    c.text("영역", M + 300, y, 8.5f, false, INK_3);
                    c.textRight("점수", W - M - 60, y, 8.5f, false, INK_3);
                    c.textRight("정답률", W - M, y, 8.5f, false, INK_3);
                    y -= 5;
                    c.line(M, y, W - M, y, 0.5f, GRID);
                    for (Map<String, Object> t : tests.subList(tests.size() - testRows, tests.size())) {
                        y -= 14;
                        Double sc = num(t.get("score"));
                        Double mx = num(t.get("maxScore"));
                        int ai = java.util.Arrays.asList(AREA_ORDER).indexOf(str(t.get("areaCode")));
                        c.text(str(t.get("takenAt")), M, y, 8.5f, false, INK_2);
                        c.text(c.fit(str(t.get("testName")), 9, 210), M + 80, y, 9, false, INK);
                        c.text(ai < 0 ? "기타" : AREA_LABEL[ai], M + 300, y, 8.5f, false, INK_2);
                        c.textRight(fmt(sc) + " / " + fmt(mx), W - M - 60, y, 9, false, INK);
                        c.textRight(sc == null || mx == null || mx == 0 ? "-" : pct(Math.round(sc * 1000.0 / mx) / 10.0), W - M, y, 9, true, INK);
                    }
                    y -= 12;
                }

                // ── 다음 학습
                Map<String, Object> next = metrics.get("nextTasks") instanceof Map<?, ?> n ? (Map<String, Object>) n : Map.of();
                List<Map<String, Object>> pending = next.get("pendingHomework") instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
                List<Map<String, Object>> upcoming = next.get("upcomingSessions") instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
                if (y > 120) {
                    c.line(M, y, W - M, y, 0.5f, GRID);
                    y -= 16;
                    float half = CW / 2 - 9;
                    c.text("아직 제출하지 않은 숙제", M, y, 11, true, INK);
                    c.text("다가오는 수업", M + half + 18, y, 11, true, INK);
                    float ly = y - 16;
                    float ry = y - 16;
                    if (pending.isEmpty()) {
                        c.text("모두 제출했습니다.", M, ly, 8.5f, false, INK_3);
                    }
                    for (int i = 0; i < Math.min(3, pending.size()) && ly > 62; i++) {
                        Map<String, Object> p = pending.get(i);
                        c.text(c.fit("· " + str(p.get("title")), 9, half - 78), M, ly, 9, false, INK);
                        c.textRight(p.get("dueAt") == null ? "마감 없음" : "마감 " + str(p.get("dueAt")).substring(0, Math.min(10, str(p.get("dueAt")).length())), M + half, ly, 8, false, INK_2);
                        ly -= 14;
                    }
                    if (upcoming.isEmpty()) {
                        c.text("예정된 수업이 없습니다.", M + half + 18, ry, 8.5f, false, INK_3);
                    }
                    for (int i = 0; i < Math.min(3, upcoming.size()) && ry > 62; i++) {
                        Map<String, Object> u = upcoming.get(i);
                        String topic = str(u.get("topic")).isBlank() ? "수업" : str(u.get("topic"));
                        c.text(str(u.get("sessionDate")), M + half + 18, ry, 8.5f, false, INK_2);
                        c.text(c.fit(topic, 9, half - 62), M + half + 18 + 60, ry, 9, false, INK);
                        ry -= 14;
                    }
                }

                // ── 바닥글
                c.line(M, 46, W - M, 46, 0.5f, GRID);
                c.text("수치는 학원 학습관리 시스템(LMS)의 출결·숙제·테스트·구매 기록을 집계한 값입니다. 상세 원장은 다음 쪽에 이어집니다.", M, 34, 7.5f, false, INK_3);
            }
            // 요약에 그치지 않고, 보호자가 판단에 필요한 원본 이력까지 PDF 안에서 확인할 수 있게 부록을 붙인다.
            appendDetailPages(doc, regular, bold, report, metrics);
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PDF 를 만들지 못했습니다: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void appendDetailPages(PDDocument doc, PDFont regular, PDFont bold, Map<String, Object> report, Map<String, Object> metrics) throws IOException {
        Map<String, Object> att = metrics.get("attendance") instanceof Map<?, ?> a ? (Map<String, Object>) a : Map.of();
        Map<String, Object> hw = metrics.get("homework") instanceof Map<?, ?> h ? (Map<String, Object>) h : Map.of();
        Map<String, Object> ach = metrics.get("achievement") instanceof Map<?, ?> a ? (Map<String, Object>) a : Map.of();
        Map<String, Object> purchases = metrics.get("purchases") instanceof Map<?, ?> p ? (Map<String, Object>) p : Map.of();
        List<Map<String, Object>> attendance = rows(att.get("records"));
        List<Map<String, Object>> homework = rows(hw.get("items"));
        List<Map<String, Object>> tests = rows(ach.get("tests"));
        List<Map<String, Object>> trend = rows(ach.get("trend"));
        List<Map<String, Object>> questions = rows(metrics.get("questionResults"));
        List<Map<String, Object>> paid = rows(purchases.get("items"));

        addTablePages(doc, regular, bold, report, "출결 상세", "기간 내 수업별 출결·기록 시각", attendance,
                new String[] { "날짜", "수업", "출결", "기록" }, new float[] { 86, 235, 65, 130 },
                r -> new String[] { str(r.get("sessionDate")), join(" ", str(r.get("startTime")), str(r.get("topic"))), attendanceStatus(r.get("status")), str(r.get("recordedAt")) });
        addAttendanceCalendarPages(doc, regular, bold, report, metrics, attendance);
        addTablePages(doc, regular, bold, report, "학습·숙제 상세", "배포·제출·채점 이력", homework,
                new String[] { "과제", "영역", "상태", "마감 / 제출", "점수" }, new float[] { 175, 55, 65, 130, 91 },
                r -> new String[] { str(r.get("title")), areaLabel(r.get("areaCode")), homeworkStatus(r.get("status")), join(" / ", str(r.get("dueAt")), str(r.get("submittedAt"))), score(r.get("score"), r.get("maxScore")) });
        addTablePages(doc, regular, bold, report, "문항별 정오답", "제출한 모든 숙제 문항의 문제·제출 답·정답", questions,
                new String[] { "번호", "결과", "문제", "제출 답", "정답", "과제" }, new float[] { 35, 45, 170, 75, 70, 120 },
                r -> new String[] { String.valueOf(r.get("no")), Boolean.TRUE.equals(r.get("correct")) ? "정답" : "오답", str(r.get("question")), str(r.get("answer")), str(r.get("correctAnswer")), str(r.get("homeworkTitle")) });
        addTablePages(doc, regular, bold, report, "학습 평가 상세", "데일리 테스트별 성취도", tests,
                new String[] { "날짜", "테스트", "영역", "점수", "정답률" }, new float[] { 85, 215, 70, 70, 76 },
                r -> { Double score = num(r.get("score")); Double max = num(r.get("maxScore")); return new String[] { str(r.get("takenAt")), str(r.get("testName")), areaLabel(r.get("areaCode")), score(score, max), score == null || max == null || max == 0 ? "-" : pct(score * 100 / max) }; });
        addTrendPage(doc, regular, bold, report, trend);
        String purchaseSub = "전체 구매 " + fmt(num(purchases.get("count"))) + "건 · 합계 " + money(purchases.get("totalAmount"));
        addTablePages(doc, regular, bold, report, "구매·수강 이력", purchaseSub, paid,
                new String[] { "구분", "구매일", "상품 / 강좌", "결제금액", "상태" }, new float[] { 55, 80, 240, 85, 56 },
                r -> new String[] { str(r.get("type")), str(r.get("date")), str(r.get("name")), money(r.get("price")), str(r.get("status")) });
    }

    private interface RowText { String[] values(Map<String, Object> row); }

    /** 출결을 표와 달력 두 방식으로 보여 준다. 날짜별 상태를 색으로 읽고 수업명·시간도 셀 안에서 바로 확인한다. */
    @SuppressWarnings("unchecked")
    private void addAttendanceCalendarPages(PDDocument doc, PDFont regular, PDFont bold, Map<String, Object> report, Map<String, Object> metrics, List<Map<String, Object>> attendance) throws IOException {
        if (!(metrics.get("period") instanceof Map<?, ?> period) || period.get("from") == null || period.get("to") == null) return;
        LocalDate cursor = LocalDate.parse(str(period.get("from"))).withDayOfMonth(1);
        LocalDate last = LocalDate.parse(str(period.get("to"))).withDayOfMonth(1);
        Map<String, Map<String, Object>> byDate = new LinkedHashMap<>();
        for (Map<String, Object> row : attendance) byDate.put(str(row.get("sessionDate")), row);
        while (!cursor.isAfter(last)) {
            PDPage page = new PDPage(PDRectangle.A4); doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                Canvas c = new Canvas(cs, regular, bold); float y = H - M;
                c.text("학부모 종합 리포트 · 출결 캘린더", M, y - 16, 16, true, INK);
                c.textRight(str(report.get("studentName")) + " 학생 · " + cursor.getYear() + "년 " + cursor.getMonthValue() + "월", W - M, y - 12, 9, false, INK_2);
                c.text("● 출석  ● 지각  ● 결석  ● 공결  · 각 셀에 수업 시간과 주제가 표시됩니다.", M, y - 34, 8.5f, false, INK_2);
                String[] days = { "월", "화", "수", "목", "금", "토", "일" }; float cw = CW / 7f; float top = y - 60; float ch = 94;
                for (int i = 0; i < 7; i++) c.text(days[i], M + i * cw + 7, top, 9, true, i >= 5 ? PREVIOUS : INK_2);
                LocalDate day = cursor; int offset = day.getDayOfWeek().getValue() - 1;
                for (int slot = 0; slot < offset + cursor.lengthOfMonth(); slot++) {
                    int col = slot % 7, row = slot / 7; float x = M + col * cw, cy = top - 10 - row * ch;
                    c.roundRect(x + 1, cy - ch + 5, cw - 3, ch - 4, 4, TILE);
                    if (slot < offset) continue;
                    LocalDate d = cursor.plusDays(slot - offset); Map<String, Object> record = byDate.get(d.toString());
                    int color = record == null ? INK_3 : switch (str(record.get("status"))) { case "PRESENT" -> 0x13795b; case "LATE" -> 0xc77700; case "ABSENT" -> 0xc2413b; default -> 0x4169a8; };
                    c.text(String.valueOf(d.getDayOfMonth()), x + 8, cy - 12, 10, true, record == null ? INK_2 : color);
                    if (record != null) {
                        c.text(attendanceStatus(record.get("status")) + " · " + str(record.get("startTime")), x + 8, cy - 29, 8.5f, true, color);
                        c.text(c.fit(str(record.get("topic")), 8, cw - 16), x + 8, cy - 44, 8, false, INK);
                        if (!str(record.get("note")).isBlank()) c.text(c.fit(str(record.get("note")), 7.5f, cw - 16), x + 8, cy - 58, 7.5f, false, INK_2);
                    }
                }
                c.line(M, 46, W - M, 46, .5f, GRID); c.text("출결 캘린더는 리포트 생성 시점의 기록입니다.", M, 34, 7.5f, false, INK_3);
            }
            cursor = cursor.plusMonths(1);
        }
    }

    /** 여러 강좌·반을 거친 학생도 평가별 점수 흐름을 한 선 그래프에서 비교한다. */
    private void addTrendPage(PDDocument doc, PDFont regular, PDFont bold, Map<String, Object> report, List<Map<String, Object>> trend) throws IOException {
        if (trend.isEmpty()) return;
        PDPage page = new PDPage(PDRectangle.A4); doc.addPage(page);
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            Canvas c = new Canvas(cs, regular, bold); float y = H - M;
            c.text("학부모 종합 리포트 · 성적 추이", M, y - 16, 16, true, INK);
            c.textRight(str(report.get("studentName")) + " 학생 · 최근 평가 " + trend.size() + "건", W - M, y - 12, 9, false, INK_2);
            c.text("여러 반·강좌의 데일리 테스트를 날짜 순으로 연결한 정답률입니다.", M, y - 34, 9, false, INK_2);
            float left = M + 42, right = W - M - 12, bottom = 210, top = H - 125;
            for (int p = 0; p <= 4; p++) { float yy = bottom + (top - bottom) * p / 4f; c.line(left, yy, right, yy, .5f, GRID); c.textRight((p * 25) + "%", left - 7, yy - 3, 7.5f, false, INK_3); }
            int begin = Math.max(0, trend.size() - 24); int count = trend.size() - begin; float px = count <= 1 ? 0 : (right - left) / (count - 1);
            Float prevX = null, prevY = null;
            for (int i = begin; i < trend.size(); i++) { Map<String, Object> r = trend.get(i); Double sc = num(r.get("score")), max = num(r.get("maxScore")); if (sc == null || max == null || max == 0) continue; float x = left + (i - begin) * px, py = bottom + (top - bottom) * (float) Math.max(0, Math.min(100, sc * 100 / max)) / 100f; if (prevX != null) c.line(prevX, prevY, x, py, 1.6f, CURRENT); c.dot(x, py, 2.3f, CURRENT); prevX = x; prevY = py; }
            for (int i = begin; i < trend.size(); i += Math.max(1, count / 6)) { Map<String, Object> r = trend.get(i); float x = left + (i - begin) * px; c.text(c.fit(str(r.get("takenAt")), 7.5f, 55), x - 12, bottom - 15, 7.5f, false, INK_3); }
            y = 175; c.text("평가 상세", M, y, 11, true, INK); y -= 18;
            for (int i = begin; i < trend.size() && y > 62; i++) { Map<String, Object> r = trend.get(i); Double sc = num(r.get("score")), max = num(r.get("maxScore")); c.text(str(r.get("takenAt")), M, y, 8.5f, false, INK_2); c.text(c.fit(str(r.get("className")), 8.5f, 120), M + 80, y, 8.5f, false, INK_2); c.text(c.fit(str(r.get("testName")), 8.5f, 185), M + 205, y, 8.5f, false, INK); c.textRight(sc == null || max == null || max == 0 ? "-" : pct(sc * 100 / max), W - M, y, 8.5f, true, INK); y -= 12; }
            c.line(M, 46, W - M, 46, .5f, GRID); c.text("선은 평가 시점의 정답률이며, 강좌가 바뀌어도 동일 축(0~100%)으로 비교합니다.", M, 34, 7.5f, false, INK_3);
        }
    }

    /** 긴 이력은 동일한 머리글을 반복해 페이지를 나눠, 어떤 길이의 이력도 누락·겹침 없이 출력한다. */
    private void addTablePages(PDDocument doc, PDFont regular, PDFont bold, Map<String, Object> report, String title, String subtitle,
            List<Map<String, Object>> source, String[] heads, float[] widths, RowText text) throws IOException {
        int chunk = 31;
        int pageCount = Math.max(1, (source.size() + chunk - 1) / chunk);
        for (int pageNo = 0; pageNo < pageCount; pageNo++) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                Canvas c = new Canvas(cs, regular, bold);
                float y = H - M;
                c.text("학부모 종합 리포트 · " + title, M, y - 16, 16, true, INK);
                c.textRight(str(report.get("studentName")) + " 학생 · " + str(report.get("periodFrom")) + " ~ " + str(report.get("periodTo")), W - M, y - 12, 8.5f, false, INK_2);
                c.text(subtitle + (pageCount > 1 ? "  (" + (pageNo + 1) + "/" + pageCount + ")" : ""), M, y - 32, 9, false, INK_2);
                y -= 48;
                float x = M;
                for (int i = 0; i < heads.length; i++) { c.text(heads[i], x + 4, y, 8, true, INK_2); x += widths[i]; }
                y -= 6; c.line(M, y, W - M, y, 0.6f, GRID);
                int from = pageNo * chunk, to = Math.min(source.size(), from + chunk);
                if (source.isEmpty()) {
                    c.text("기록이 없습니다.", M, y - 18, 9, false, INK_3);
                }
                for (int row = from; row < to; row++) {
                    y -= 17; x = M; String[] values = text.values(source.get(row));
                    for (int col = 0; col < values.length; col++) { c.text(c.fit(values[col], 8.2f, widths[col] - 8), x + 4, y, 8.2f, false, col == 2 ? INK : INK_2); x += widths[col]; }
                    c.line(M, y - 5, W - M, y - 5, 0.35f, TRACK);
                }
                c.line(M, 46, W - M, 46, 0.5f, GRID);
                c.text("A I LMS · 학습·출결·과제·평가·구매 이력", M, 34, 7.5f, false, INK_3);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(Object value) {
        return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
    }

    private static String attendanceStatus(Object value) {
        return switch (str(value)) { case "PRESENT" -> "출석"; case "LATE" -> "지각"; case "ABSENT" -> "결석"; case "EXCUSED" -> "공결"; default -> str(value); };
    }
    private static String homeworkStatus(Object value) {
        return switch (str(value)) { case "ASSIGNED" -> "미제출"; case "SUBMITTED" -> "제출"; case "REVIEWED" -> "검토"; case "COMPLETED" -> "완료"; default -> str(value); };
    }
    private static String areaLabel(Object value) {
        String area = str(value); int at = java.util.Arrays.asList(AREA_ORDER).indexOf(area); return at < 0 ? (area.isBlank() ? "기타" : area) : AREA_LABEL[at];
    }
    private static String score(Object score, Object max) { return fmt(num(score)) + " / " + fmt(num(max)); }
    private static String money(Object value) { Double n = num(value); return n == null ? "-" : String.format("%,.0f원", n); }

    /** 5축 방사형. 격자·축은 뒤로 물러나고, 직전 기간(얇게) 위에 이번 기간(굵게)을 그린다. 값은 축 라벨에 글자로 함께 쓴다. */
    private void radar(Canvas c, float cx, float cy, float r, Map<String, Object> now, Map<String, Object> prev) throws IOException {
        int n = AXES.length;
        for (int ring = 1; ring <= 4; ring++) {
            c.polygon(points(cx, cy, r * ring / 4f, n, null), ring == 4 ? 0.8f : 0.5f, GRID, null, 0);
        }
        float[][] outer = points(cx, cy, r, n, null);
        for (float[] p : outer) {
            c.line(cx, cy, p[0], p[1], 0.5f, GRID);
        }
        c.text("50", cx + 3, cy + r / 2 - 3, 6.5f, false, INK_3);
        c.text("100", cx + 3, cy + r - 3, 6.5f, false, INK_3);
        Double[] cur = new Double[n];
        Double[] old = new Double[n];
        for (int i = 0; i < n; i++) {
            cur[i] = axis(now, AXES[i]);
            old[i] = prev == null ? null : axis(prev, AXES[i]);
        }
        if (prev != null) {
            float[][] pp = points(cx, cy, r, n, old);
            c.polygon(pp, 1.5f, PREVIOUS, PREVIOUS, 0.10f);
            for (float[] p : pp) {
                c.dot(p[0], p[1], 2.2f, PREVIOUS);
            }
        }
        float[][] cp = points(cx, cy, r, n, cur);
        c.polygon(cp, 2f, CURRENT, CURRENT, 0.18f);
        for (int i = 0; i < n; i++) {
            if (cur[i] != null) {          // 기록 없는 축에는 점을 찍지 않는다 (라벨에 '기록 없음')
                c.dot(cp[i][0], cp[i][1], 3f, CURRENT);
            }
        }
        // 축 라벨 + 이번 기간 값 (글자는 잉크색)
        float[][] lp = points(cx, cy, r + 14, n, null);
        for (int i = 0; i < n; i++) {
            String value = cur[i] == null ? "기록 없음" : pct(cur[i]);
            float lw = Math.max(c.width(AXES[i][0], 8.5f, false), c.width(value, 8.5f, true));
            float x = lp[i][0];
            float y = lp[i][1];
            float left = Math.abs(x - cx) < 4 ? x - lw / 2 : (x > cx ? x : x - lw);
            float top = y >= cy ? y + 8 : y - 2;
            c.text(AXES[i][0], left, top, 8.5f, false, INK_2);
            c.text(value, left, top - 11, cur[i] == null ? 7.5f : 8.5f, cur[i] != null, cur[i] == null ? INK_3 : INK);
        }
    }

    /** 꼭짓점 좌표. values 가 null 이면 반지름 전체, 아니면 값(0~100) 비율. 12시 방향에서 시계 방향. */
    private static float[][] points(float cx, float cy, float r, int n, Double[] values) {
        float[][] out = new float[n][2];
        for (int i = 0; i < n; i++) {
            double angle = Math.PI / 2 - 2 * Math.PI * i / n;
            double v = values == null ? 1 : (values[i] == null ? 0 : Math.max(0, Math.min(100, values[i])) / 100.0);
            out[i][0] = (float) (cx + r * v * Math.cos(angle));
            out[i][1] = (float) (cy + r * v * Math.sin(angle));
        }
        return out;
    }

    /** 방사형 축 값. 정시 출석(onTime)은 집계의 PRESENT / sessions 로 읽는다 (새 계산이 아니라 같은 집계의 다른 비율). */
    private static Double axis(Map<String, Object> metrics, String[] axis) {
        if ("onTime".equals(axis[2])) {
            Double sessions = val(metrics, "attendance", "sessions");
            Double present = val(metrics, "attendance", "PRESENT");
            return sessions == null || sessions == 0 || present == null ? null : Math.round(present * 1000.0 / sessions) / 10.0;
        }
        return val(metrics, axis[1], axis[2]);
    }

    private static Double val(Map<String, Object> metrics, String group, String key) {
        return metrics != null && metrics.get(group) instanceof Map<?, ?> g ? num(g.get(key)) : null;
    }

    private static Double num(Object o) {
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return o == null ? null : Double.valueOf(String.valueOf(o));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String pct(Double v) {
        return v == null ? "-" : fmt(v) + "%";
    }

    private static String fmt(Double v) {
        return v == null ? "-" : (v == Math.rint(v) ? String.valueOf(v.longValue()) : String.format("%.1f", v));
    }

    private static String delta(Double now, Double prev) {
        if (now == null || prev == null) {
            return "";
        }
        double d = Math.round((now - prev) * 10) / 10.0;
        return d == 0 ? "직전 기간과 같음" : "직전 대비 " + (d > 0 ? "+" : "−") + fmt(Math.abs(d)) + "p";
    }

    private static String attendanceNote(Map<String, Object> m) {
        Double s = val(m, "attendance", "sessions");
        if (s == null || s == 0) {
            return "";
        }
        Double absent = val(m, "attendance", "ABSENT");
        Double late = val(m, "attendance", "LATE");
        return "수업 " + fmt(s) + "회" + (absent != null && absent > 0 ? " · 결석 " + fmt(absent) : "") + (late != null && late > 0 ? " · 지각 " + fmt(late) : "");
    }

    private static String homeworkNote(Map<String, Object> m) {
        Double a = val(m, "homework", "assigned");
        return a == null || a == 0 ? "" : fmt(val(m, "homework", "submitted")) + " / " + fmt(a) + "건";
    }

    @SuppressWarnings("unchecked")
    private static String testNote(Map<String, Object> m) {
        int n = m.get("achievement") instanceof Map<?, ?> a && a.get("tests") instanceof List<?> l ? ((List<Object>) l).size() : 0;
        return n == 0 ? "" : "테스트 " + n + "회";
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static String join(String sep, String... parts) {
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            if (p != null && !p.isBlank()) {
                out.add(p);
            }
        }
        return String.join(sep, out);
    }

    private PDFont load(PDDocument doc, String file) throws IOException {
        File f = new File(fontDir, file);
        if (!f.isFile()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PDF 글꼴이 없습니다: " + f + " (fonts-nanum 설치 또는 app.report.pdf-font-dir 설정)");
        }
        return PDType0Font.load(doc, f);
    }

    /** PDFBox 그리기 도우미: 글꼴에 없는 글자는 공백으로 바꿔 예외 없이 그린다. */
    private static final class Canvas {
        private final PDPageContentStream cs;
        private final PDFont regular;
        private final PDFont bold;
        private final Map<Integer, Boolean> glyphOk = new LinkedHashMap<>();

        Canvas(PDPageContentStream cs, PDFont regular, PDFont bold) {
            this.cs = cs;
            this.regular = regular;
            this.bold = bold;
        }

        private void fill(int rgb) throws IOException {
            cs.setNonStrokingColor(((rgb >> 16) & 0xff) / 255f, ((rgb >> 8) & 0xff) / 255f, (rgb & 0xff) / 255f);
        }

        private void stroke(int rgb) throws IOException {
            cs.setStrokingColor(((rgb >> 16) & 0xff) / 255f, ((rgb >> 8) & 0xff) / 255f, (rgb & 0xff) / 255f);
        }

        String clean(String s) {
            StringBuilder sb = new StringBuilder();
            s.codePoints().forEach(cp -> {
                if (cp == '\n' || cp == '\r' || cp == '\t') {
                    sb.append(' ');
                    return;
                }
                boolean ok = glyphOk.computeIfAbsent(cp, k -> {
                    try {
                        regular.encode(new String(Character.toChars(k)));
                        bold.encode(new String(Character.toChars(k)));
                        return true;
                    } catch (IOException | IllegalArgumentException e) {
                        return false;
                    }
                });
                sb.appendCodePoint(ok ? cp : ' ');
            });
            return sb.toString();
        }

        float width(String s, float size, boolean isBold) throws IOException {
            return (isBold ? bold : regular).getStringWidth(clean(s)) / 1000f * size;
        }

        void text(String s, float x, float y, float size, boolean isBold, int rgb) throws IOException {
            if (s == null || s.isEmpty()) {
                return;
            }
            fill(rgb);
            cs.beginText();
            cs.setFont(isBold ? bold : regular, size);
            cs.newLineAtOffset(x, y);
            cs.showText(clean(s));
            cs.endText();
        }

        void textRight(String s, float right, float y, float size, boolean isBold, int rgb) throws IOException {
            text(s, right - width(s, size, isBold), y, size, isBold, rgb);
        }

        /** 폭에 맞게 자르고 말줄임표. */
        String fit(String s, float size, float max) throws IOException {
            if (width(s, size, false) <= max) {
                return s;
            }
            String t = s;
            while (t.length() > 1 && width(t + "…", size, false) > max) {
                t = t.substring(0, t.length() - 1);
            }
            return t + "…";
        }

        /** 줄바꿈: 원문의 개행을 지키고, 폭을 넘으면 글자 단위로 넘긴다 (한글은 어절 중간에서 끊어도 읽힌다). */
        List<String> wrap(String s, float size, float max) throws IOException {
            List<String> out = new ArrayList<>();
            for (String para : s.split("\\R")) {
                String rest = para.strip();
                if (rest.isEmpty()) {
                    continue;
                }
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < rest.length(); i++) {
                    line.append(rest.charAt(i));
                    if (width(line.toString(), size, false) > max) {
                        int cut = line.lastIndexOf(" ");
                        if (cut > line.length() * 0.6) {
                            out.add(line.substring(0, cut));
                            line = new StringBuilder(line.substring(cut + 1));
                        } else {
                            out.add(line.substring(0, line.length() - 1));
                            line = new StringBuilder(line.substring(line.length() - 1));
                        }
                    }
                }
                if (line.length() > 0) {
                    out.add(line.toString());
                }
            }
            return out;
        }

        void line(float x1, float y1, float x2, float y2, float width, int rgb) throws IOException {
            stroke(rgb);
            cs.setLineWidth(width);
            cs.moveTo(x1, y1);
            cs.lineTo(x2, y2);
            cs.stroke();
        }

        void roundRect(float x, float y, float w, float h, float r, int rgb) throws IOException {
            float rr = Math.min(r, Math.min(w, h) / 2);
            float k = 0.5523f * rr;
            fill(rgb);
            cs.moveTo(x + rr, y);
            cs.lineTo(x + w - rr, y);
            cs.curveTo(x + w - rr + k, y, x + w, y + rr - k, x + w, y + rr);
            cs.lineTo(x + w, y + h - rr);
            cs.curveTo(x + w, y + h - rr + k, x + w - rr + k, y + h, x + w - rr, y + h);
            cs.lineTo(x + rr, y + h);
            cs.curveTo(x + rr - k, y + h, x, y + h - rr + k, x, y + h - rr);
            cs.lineTo(x, y + rr);
            cs.curveTo(x, y + rr - k, x + rr - k, y, x + rr, y);
            cs.fill();
        }

        void swatch(float x, float y, int rgb) throws IOException {
            roundRect(x, y - 1, 9, 9, 2, rgb);
        }

        /** 점: 흰 고리(겹칠 때 구분) + 계열색. */
        void dot(float x, float y, float r, int rgb) throws IOException {
            circle(x, y, r + 1.2f, 0xffffff);
            circle(x, y, r, rgb);
        }

        private void circle(float x, float y, float r, int rgb) throws IOException {
            float k = 0.5523f * r;
            fill(rgb);
            cs.moveTo(x + r, y);
            cs.curveTo(x + r, y + k, x + k, y + r, x, y + r);
            cs.curveTo(x - k, y + r, x - r, y + k, x - r, y);
            cs.curveTo(x - r, y - k, x - k, y - r, x, y - r);
            cs.curveTo(x + k, y - r, x + r, y - k, x + r, y);
            cs.fill();
        }

        /** 다각형 외곽선 (+ 반투명 채움). fillRgb 가 null 이면 선만. */
        void polygon(float[][] pts, float width, int strokeRgb, Integer fillRgb, float alpha) throws IOException {
            if (fillRgb != null) {
                cs.saveGraphicsState();
                PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
                gs.setNonStrokingAlphaConstant(alpha);
                cs.setGraphicsStateParameters(gs);
                fill(fillRgb);
                path(pts);
                cs.fill();
                cs.restoreGraphicsState();
            }
            stroke(strokeRgb);
            cs.setLineWidth(width);
            cs.setLineJoinStyle(1);
            path(pts);
            cs.stroke();
        }

        private void path(float[][] pts) throws IOException {
            cs.moveTo(pts[0][0], pts[0][1]);
            for (int i = 1; i < pts.length; i++) {
                cs.lineTo(pts[i][0], pts[i][1]);
            }
            cs.closePath();
        }
    }
}
