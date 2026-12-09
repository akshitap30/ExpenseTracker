package com.project1.ExpenseTracker.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {
    private String apiKey = "";
    private String provider = "openai-compatible";
    private String model = "gpt-4o-mini";
    private String baseUrl = "https://api.openai.com/v1";
    private int timeoutSeconds = 20;
    private Double inputCostPerMillion;
    private Double outputCostPerMillion;
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    public Double getInputCostPerMillion() { return inputCostPerMillion; }
    public void setInputCostPerMillion(Double inputCostPerMillion) { this.inputCostPerMillion = inputCostPerMillion; }
    public Double getOutputCostPerMillion() { return outputCostPerMillion; }
    public void setOutputCostPerMillion(Double outputCostPerMillion) { this.outputCostPerMillion = outputCostPerMillion; }
}
