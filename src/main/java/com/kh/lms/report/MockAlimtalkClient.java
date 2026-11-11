package com.kh.lms.report;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 실제로 보내지 않고 로그와 lms_notification 이력만 남기는 Mock. app.alimtalk.provider=mock(기본). */
@Component
@ConditionalOnProperty(name = "app.alimtalk.provider", havingValue = "mock", matchIfMissing = true)
public class MockAlimtalkClient implements AlimtalkClient {

    private static final Logger log = LoggerFactory.getLogger(MockAlimtalkClient.class);

    @Override
    public String name() {
        return "MOCK";
    }

    @Override
    public SendResult send(String phone, String templateCode, Map<String, Object> payload) {
        String id = "MOCK-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("[alimtalk-mock] to={} template={} payload={} -> {}", mask(phone), templateCode, payload, id);
        return SendResult.sent(id);
    }

    private static String mask(String phone) {
        return phone == null || phone.length() < 7 ? "***" : phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
