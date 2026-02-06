package com.cvmatch.api.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class HuggingFaceClient {

    private final WebClient hfWebClient;
    private final HfProperties props;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Double> embed(String text) {
        try {
            String url = "/pipeline/feature-extraction/" + props.model();

            WebClient.RequestBodySpec req = hfWebClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON);

            if (StringUtils.hasText(props.apiKey())) {
                req = req.header(HttpHeaders.AUTHORIZATION, "Bearer " + props.apiKey());
            }

            String response = req
                    .bodyValue(new InputsRequest(text))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response == null || response.isBlank()) {
                throw new RuntimeException("HF response is empty");
            }

            JsonNode root = objectMapper.readTree(response);

            // HF bazen [[...]] döner, bazen [...] döner
            if (root.isArray() && root.size() > 0 && root.get(0).isArray()) {
                // 2D -> ortalama pooling
                return meanPool2D(root);
            } else if (root.isArray()) {
                // 1D vector
                return toVector(root);
            }

            throw new RuntimeException("Unexpected HF embedding response format: " + root.getNodeType());
        } catch (Exception e) {
            throw new RuntimeException("HF embedding failed: " + e.getMessage(), e);
        }
    }

    private List<Double> meanPool2D(JsonNode twoD) {
        int rows = twoD.size();
        int dim = twoD.get(0).size();
        double[] acc = new double[dim];

        for (int r = 0; r < rows; r++) {
            JsonNode row = twoD.get(r);
            for (int i = 0; i < dim; i++) {
                acc[i] += row.get(i).asDouble();
            }
        }

        List<Double> out = new ArrayList<>(dim);
        for (int i = 0; i < dim; i++) {
            out.add(acc[i] / rows);
        }
        return out;
    }

    private List<Double> toVector(JsonNode arr) {
        List<Double> out = new ArrayList<>(arr.size());
        for (JsonNode n : arr) out.add(n.asDouble());
        return out;
    }

    public record InputsRequest(String inputs) {}
}
