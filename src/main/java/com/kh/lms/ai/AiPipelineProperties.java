package com.kh.lms.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** app.ai.* 설정. url 이 비어 있으면 Mock 어댑터를 쓴다. */
@ConfigurationProperties(prefix = "app.ai")
public class AiPipelineProperties {

    private String pipelineUrl = "";
    private String pipelineToken = "";
    private String callbackToken = "";
    private int timeoutSeconds = 60;
    private int runningTimeoutMinutes = 30;
    private int workerBatch = 5;
    private boolean workerEnabled = true;

    public String getPipelineUrl() { return pipelineUrl; }
    public void setPipelineUrl(String pipelineUrl) { this.pipelineUrl = pipelineUrl; }
    public String getPipelineToken() { return pipelineToken; }
    public void setPipelineToken(String pipelineToken) { this.pipelineToken = pipelineToken; }
    public String getCallbackToken() { return callbackToken; }
    public void setCallbackToken(String callbackToken) { this.callbackToken = callbackToken; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    public int getRunningTimeoutMinutes() { return runningTimeoutMinutes; }
    public void setRunningTimeoutMinutes(int runningTimeoutMinutes) { this.runningTimeoutMinutes = runningTimeoutMinutes; }
    public int getWorkerBatch() { return workerBatch; }
    public void setWorkerBatch(int workerBatch) { this.workerBatch = workerBatch; }
    public boolean isWorkerEnabled() { return workerEnabled; }
    public void setWorkerEnabled(boolean workerEnabled) { this.workerEnabled = workerEnabled; }
}
