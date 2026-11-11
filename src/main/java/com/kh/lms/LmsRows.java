package com.kh.lms;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** JdbcTemplate 행 후처리: DATETIME 을 DB 에 적힌 KST 벽시계 문자열로 (Jackson 기본 UTC ISO 직렬화 방지). */
public final class LmsRows {

    private static final DateTimeFormatter WALL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LmsRows() {
    }

    public static Map<String, Object> normalize(Map<String, Object> row) {
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getValue() instanceof Timestamp ts) {
                e.setValue(ts.toLocalDateTime().format(WALL));
            } else if (e.getValue() instanceof LocalDateTime ldt) {
                e.setValue(ldt.format(WALL));
            } else if (e.getValue() instanceof java.sql.Date d) {
                e.setValue(d.toLocalDate().toString());
            }
        }
        return row;
    }

    public static List<Map<String, Object>> normalize(List<Map<String, Object>> rows) {
        rows.forEach(LmsRows::normalize);
        return rows;
    }

    /** 레거시 qsri(한글 영역명) → 채점 규칙(LEVEL_TEST_SCORING.areas) 영역 코드. lms-student 의 매핑과 같아야 한다. */
    public static String areaCode(String qsri) {
        if (qsri == null) {
            return "OTHER";
        }
        return switch (qsri.trim()) {
            case "문법", "어법", "GRAMMAR" -> "GRAMMAR";
            case "어휘", "VOCAB" -> "VOCAB";
            case "독해", "READING" -> "READING";
            case "듣기", "리스닝", "LISTENING" -> "LISTENING";
            case "작문", "쓰기", "WRITING" -> "WRITING";
            default -> "OTHER";
        };
    }

    public static String areaLabel(String code) {
        return switch (code == null ? "" : code) {
            case "GRAMMAR" -> "문법";
            case "VOCAB" -> "어휘";
            case "READING" -> "독해";
            case "LISTENING" -> "듣기";
            case "WRITING" -> "쓰기";
            default -> "기타";
        };
    }
}
