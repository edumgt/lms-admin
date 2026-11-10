package com.kh.lms.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * AI 호출 페이로드 비식별 처리 (요구사항 2-6 개인정보 처리).
 * 학생 이름·연락처·학교명·주소·이메일·생년월일·보호자 정보를 키 이름으로 제거하고,
 * 값 안의 전화번호·이메일 패턴도 마스킹한다. 학생은 studentId(lms_student.sn) 로만 식별한다.
 * 어떤 어댑터를 쓰든 AiJobService 가 항상 이 클래스를 먼저 거친다.
 */
public final class Deidentifier {

    private static final Set<String> BLOCKED_KEYS = Set.of(
            "name", "studentname", "username", "fullname", "nickname",
            "phone", "mobile", "tel", "hphone", "guardianphone", "parentphone", "recipientphone",
            "school", "studentschool", "schoolname",
            "email", "address", "addr", "zipcode", "birth", "birthday", "birthyyyymmdd",
            "guardian", "guardianname", "parent", "parentname", "userid");

    private static final Pattern PHONE = Pattern.compile("0\\d{1,2}[-\\s.]?\\d{3,4}[-\\s.]?\\d{4}");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private Deidentifier() {
    }

    public record Result(Map<String, Object> payload, int removedKeys, int maskedValues) {
    }

    @SuppressWarnings("unchecked")
    public static Result clean(Map<String, Object> input) {
        int[] counters = new int[2];
        Map<String, Object> out = (Map<String, Object>) walk(input, counters);
        return new Result(out, counters[0], counters[1]);
    }

    private static Object walk(Object node, int[] counters) {
        if (node instanceof Map<?, ?> m) {
            Map<String, Object> out = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : m.entrySet()) {
                String key = String.valueOf(e.getKey());
                if (isBlocked(key)) {
                    counters[0]++;
                    continue;
                }
                out.put(key, walk(e.getValue(), counters));
            }
            return out;
        }
        if (node instanceof List<?> l) {
            List<Object> out = new ArrayList<>(l.size());
            for (Object o : l) {
                out.add(walk(o, counters));
            }
            return out;
        }
        if (node instanceof String s) {
            String masked = EMAIL.matcher(PHONE.matcher(s).replaceAll("[전화번호]")).replaceAll("[이메일]");
            if (!masked.equals(s)) {
                counters[1]++;
            }
            return masked;
        }
        return node;
    }

    static boolean isBlocked(String key) {
        String k = key.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        if (BLOCKED_KEYS.contains(k)) {
            return true;
        }
        // studentName, guardianPhone, schoolName 같은 합성 키
        return k.endsWith("name") && !k.endsWith("areaname") && !k.endsWith("testname") && !k.endsWith("classname")
                || k.contains("phone") || k.contains("mobile") || k.contains("school") || k.contains("email")
                || k.contains("address") || k.contains("guardian") || k.contains("parent");
    }
}
