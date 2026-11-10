package com.kh.lms.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * 발주처 파이프라인 HTTP 어댑터.
 * POST {url}  Authorization: Bearer {token}
 * 요청: {"jobId", "jobType", "studentId", "prompt": {...}, "input": {...}, "callbackUrl"}
 * 응답: {"status": "SUCCEEDED"|"ACCEPTED"|"FAILED", "result": {...}, "externalId", "error"}
 * 발주처 API 명세가 확정되면 이 클래스만 바꾼다.
 */
public class HttpAiPipelineClient implements AiPipelineClient {

    private final HttpClient http;
    private final ObjectMapper json;
    private final String url;
    private final String token;
    private final Duration timeout;

    public HttpAiPipelineClient(ObjectMapper json, String url, String token, int timeoutSeconds) {
        this.json = json;
        this.url = url;
        this.token = token;
        this.timeout = Duration.ofSeconds(Math.max(5, timeoutSeconds));
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public AiPipelineResponse submit(long jobSn, AiJobType type, Map<String, Object> payload) {
        try {
            String body = json.writeValueAsString(payload);
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
                    .timeout(timeout)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body));
            if (token != null && !token.isBlank()) {
                b.header("Authorization", "Bearer " + token);
            }
            HttpResponse<String> res = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 202) {
                Map<String, Object> m = parse(res.body());
                return AiPipelineResponse.accepted(str(m.get("externalId")));
            }
            if (res.statusCode() / 100 != 2) {
                throw new IllegalStateException("pipeline HTTP " + res.statusCode() + ": " + abbreviate(res.body()));
            }
            Map<String, Object> m = parse(res.body());
            String status = str(m.get("status"));
            if ("FAILED".equalsIgnoreCase(status)) {
                return AiPipelineResponse.failed(str(m.get("error")));
            }
            if ("ACCEPTED".equalsIgnoreCase(status)) {
                return AiPipelineResponse.accepted(str(m.get("externalId")));
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> result = m.get("result") instanceof Map<?, ?> r ? (Map<String, Object>) r : m;
            return new AiPipelineResponse("SUCCEEDED", result, str(m.get("externalId")), null);
        } catch (IOException e) {
            throw new IllegalStateException("pipeline I/O error: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("pipeline call interrupted", e);
        }
    }

    private Map<String, Object> parse(String body) throws IOException {
        if (body == null || body.isBlank()) {
            return new LinkedHashMap<>();
        }
        return json.readValue(body, new TypeReference<Map<String, Object>>() {
        });
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static String abbreviate(String s) {
        if (s == null) {
            return "";
        }
        return s.length() > 500 ? s.substring(0, 500) + "..." : s;
    }

    @Override
    public String name() {
        return "http:" + url;
    }
}
