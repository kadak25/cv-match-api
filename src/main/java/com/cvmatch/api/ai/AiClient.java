package com.cvmatch.api.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class AiClient {

    private final RestClient rest;
    private final String embedUrl;
    private final String suggestUrl;

    public AiClient(
            RestClient.Builder builder,
            @Value("${app.ai.embedUrl}") String embedUrl,
            @Value("${app.ai.suggestUrl}") String suggestUrl
    ) {
        this.rest = builder.build();
        this.embedUrl = embedUrl;
        this.suggestUrl = suggestUrl;
    }

    public List<Double> embed(String text) {
        EmbedResponse res = rest.post()
                .uri(embedUrl)
                .body(new EmbedRequest(text))
                .retrieve()
                .body(EmbedResponse.class);

        if (res == null || res.embedding() == null) {
            throw new IllegalStateException("AI embed failed");
        }
        return res.embedding();
    }

    public List<String> suggest(String cvText, String jobText, List<String> missingSkills) {
        Map<String, Object> body = Map.of(
                "cvText", cvText,
                "jobText", jobText,
                "missingSkills", missingSkills
        );

        SuggestResponse res = rest.post()
                .uri(suggestUrl)
                .body(body)
                .retrieve()
                .body(SuggestResponse.class);

        return (res == null || res.suggestions() == null) ? List.of() : res.suggestions();
    }

    public record EmbedRequest(String text) {}
    public record EmbedResponse(List<Double> embedding) {}

    public record SuggestResponse(List<String> suggestions) {}
}
