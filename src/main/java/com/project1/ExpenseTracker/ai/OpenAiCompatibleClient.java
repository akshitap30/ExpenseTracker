package com.project1.ExpenseTracker.ai;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

@Component
public class OpenAiCompatibleClient implements AiClient {
    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleClient.class);
    private final AiProperties properties;
    private final RestClient client;

    public OpenAiCompatibleClient(AiProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()));
        this.client = RestClient.builder().baseUrl(properties.getBaseUrl()).requestFactory(factory).build();
    }

    @Override
    public AiResult generateMonthlySummary(String compactInput) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank())
            throw new AiProviderException("AI provider is not configured");
        try {
            JsonNode body = client.post().uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(h -> h.setBearerAuth(properties.getApiKey()))
                    .body(Map.of("model", properties.getModel(), "response_format", Map.of("type", "json_object"),
                            "messages", new Object[]{
                                    Map.of("role", "system", "content", "Return only JSON matching this schema: {month:string,totalSpent:number,topCategory:string,insights:string[],suggestions:string[]}. Use only supplied aggregate facts. Do not invent comparisons or additional data."),
                                    Map.of("role", "user", "content", compactInput)}))
                    .retrieve().body(JsonNode.class);
            if (body == null || !body.path("choices").isArray() || body.path("choices").isEmpty())
                throw new AiProviderException("AI provider returned an empty response");
            String json = body.path("choices").get(0).path("message").path("content").asText(null);
            if (json == null) throw new AiProviderException("AI provider returned no summary content");
            JsonNode usage = body.path("usage");
            Long input = usage.has("prompt_tokens") ? usage.path("prompt_tokens").asLong() : null;
            Long output = usage.has("completion_tokens") ? usage.path("completion_tokens").asLong() : null;
            return new AiResult(json, input, output);
        } catch (AiProviderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("AI provider request failed ({})", ex.getClass().getSimpleName());
            throw new AiProviderException("AI provider request failed", ex);
        }
    }
}
