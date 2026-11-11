package com.kh.lms.report;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.kh.lms.LmsRows;

import tools.jackson.databind.ObjectMapper;

/** 알림톡·SMS 발송 이력(lms_notification) + 어댑터 호출. 보호자 수신 거부(alimtalk_optin='N')면 보내지 않는다. */
@Service
public class NotificationService {

    private final JdbcTemplate jdbc;
    private final AlimtalkClient client;
    private final ObjectMapper json;

    public NotificationService(JdbcTemplate jdbc, AlimtalkClient client, ObjectMapper json) {
        this.jdbc = jdbc;
        this.client = client;
        this.json = json;
    }

    public String provider() {
        return client.name();
    }

    /** @return lms_notification.sn */
    public long send(Long studentSn, Long reportSn, String phone, String templateCode, Map<String, Object> payload) {
        if (phone == null || !phone.matches("\\d{9,11}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수신 번호가 올바르지 않습니다.");
        }
        jdbc.update("INSERT INTO lms_notification (report_sn, student_sn, channel, recipient_phone, template_code, payload, status, provider, attempts) VALUES (?, ?, 'ALIMTALK', ?, ?, ?, 'QUEUED', ?, 0)",
                reportSn, studentSn, phone, templateCode, json.writeValueAsString(payload), client.name());
        long sn = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        AlimtalkClient.SendResult r;
        try {
            r = client.send(phone, templateCode, payload);
        } catch (RuntimeException e) {
            r = AlimtalkClient.SendResult.failed(e.getMessage());
        }
        if (r.ok()) {
            jdbc.update("UPDATE lms_notification SET status = 'SENT', provider_msg_id = ?, attempts = 1, sent_at = NOW() WHERE sn = ?", r.providerMsgId(), sn);
        } else {
            jdbc.update("UPDATE lms_notification SET status = 'FAILED', error = ?, attempts = 1 WHERE sn = ?", r.error() == null ? "unknown" : r.error(), sn);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "알림톡 발송 실패: " + r.error());
        }
        return sn;
    }

    public List<Map<String, Object>> forReport(long reportSn) {
        return LmsRows.normalize(jdbc.queryForList("SELECT sn, channel, recipient_phone AS recipientPhone, template_code AS templateCode, status, provider, provider_msg_id AS providerMsgId, error, attempts, sent_at AS sentAt, created_at AS createdAt "
                + "FROM lms_notification WHERE report_sn = ? ORDER BY sn DESC", reportSn));
    }
}
