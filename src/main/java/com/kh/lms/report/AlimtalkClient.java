package com.kh.lms.report;

import java.util.Map;

/**
 * 알림톡 발송 어댑터 (요구사항 2-5). 업체·템플릿 검수가 확정되지 않아 인터페이스만 두고 Mock 으로 동작한다.
 * 실제 업체 연동 시 이 인터페이스 구현체를 @Component 로 추가하고 app.alimtalk.provider 로 선택한다.
 */
public interface AlimtalkClient {

    record SendResult(boolean ok, String providerMsgId, String error) {
        public static SendResult sent(String id) {
            return new SendResult(true, id, null);
        }

        public static SendResult failed(String error) {
            return new SendResult(false, null, error);
        }
    }

    String name();

    /** @param phone 숫자만, @param templateCode 카카오 검수 템플릿 코드(미정이면 내부 코드), @param payload 치환 변수 */
    SendResult send(String phone, String templateCode, Map<String, Object> payload);
}
