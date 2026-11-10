package com.kh.lms.ai;

/** QUEUED → RUNNING → SUCCEEDED | FAILED(재시도 대기, 다시 QUEUED) | DEAD(재시도 소진, 사람이 retry) */
public enum AiJobStatus {
    QUEUED, RUNNING, SUCCEEDED, FAILED, DEAD
}
