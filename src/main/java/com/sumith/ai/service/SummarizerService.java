package com.sumith.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Service
public class SummarizerService {

    @Value("${ollama.api.url}")
    private String ollamaApiUrl; // Should be http://localhost:11434/api/generate

    private final WebClient webClient = WebClient.create();

    public String callOllama(String text) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("model", "llama3");
    payload.put("prompt", "Summarize the following text in 5 concise points:\n" + text);
    payload.put("stream", false); // Always use non-stream for easier parsing

    String rawResponse = webClient.post()
            .uri(ollamaApiUrl)
            .bodyValue(payload)
            .retrieve()
            .bodyToMono(String.class)
            .block();

    ObjectMapper mapper = new ObjectMapper();
    try {
        JsonNode root = mapper.readTree(rawResponse);
        String responseField = root.path("response").asText();
        // Try to parse the response as JSON if it looks like JSON
        if (responseField.trim().startsWith("{")) {
            JsonNode inner = mapper.readTree(responseField);
            if (inner.has("summary")) {
                return inner.get("summary").asText();
            }
        }
        // If not JSON, just return the string
        return responseField;
    } catch (Exception e) {
        return "Failed to parse Ollama response.";
    }
}

}
