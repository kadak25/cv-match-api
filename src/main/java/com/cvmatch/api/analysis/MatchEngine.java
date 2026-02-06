package com.cvmatch.api.analysis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class MatchEngine {

    private static final Pattern NON_WORD = Pattern.compile("[^a-z0-9+/#\\s\\-]");

    private final RestClient restClient;
    private final String embedUrl;

    public MatchEngine(
            @Value("${app.ai.embedUrl:http://localhost:8001/embed}") String embedUrl
    ) {
        this.restClient = RestClient.create();
        this.embedUrl = embedUrl;
    }

    public MatchResult match(String cvText, String jobText, List<String> dictionary) {
        String cv = normalize(cvText);
        String job = normalize(jobText);

        // 1) AI SCORE (Embedding cosine similarity)
        double aiScore = embeddingCosine(cv, job); // 0..1 (normalized)

        // 2) Missing skills (dictionary-based)
        List<String> missing = new ArrayList<>();
        int requiredSkills = 0;
        int matchedSkills = 0;

        for (String skill : dictionary) {
            String s = normalize(skill);
            boolean inJob = containsPhrase(job, s);
            if (inJob) {
                requiredSkills++;
                boolean inCv = containsPhrase(cv, s);
                if (inCv) matchedSkills++;
                else missing.add(skill);
            }
        }

        double skillRatio = requiredSkills == 0 ? 0.5 : (double) matchedSkills / (double) requiredSkills;

        // 3) Final weighted score
        // %70 embedding + %30 skillRatio
        double score = (0.7 * aiScore) + (0.3 * skillRatio);
        score = clamp(score, 0.0, 1.0);

        List<String> suggestions = buildSuggestions(missing);

        return new MatchResult(score, missing, suggestions);
    }

    private double embeddingCosine(String cv, String job) {
        if (cv.isBlank() || job.isBlank()) return 0.0;

        float[] e1 = embed(cv);
        float[] e2 = embed(job);

        if (e1 == null || e2 == null || e1.length == 0 || e2.length == 0) return 0.0;

        double cos = cosine(e1, e2); // -1..1
        // normalize to 0..1
        double normalized = (cos + 1.0) / 2.0;
        return clamp(normalized, 0.0, 1.0);
    }

    private float[] embed(String text) {
        try {
            EmbedRequest req = new EmbedRequest(text);
            EmbedResponse res = restClient.post()
                    .uri(embedUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(req)
                    .retrieve()
                    .body(EmbedResponse.class);

            return (res == null) ? null : res.embedding;
        } catch (Exception e) {
            // AI servisi kapalıysa sistem çökmeyecek, skor 0 döner
            return null;
        }
    }

    private double cosine(float[] a, float[] b) {
        int n = Math.min(a.length, b.length);
        double dot = 0.0;
        double na = 0.0;
        double nb = 0.0;

        for (int i = 0; i < n; i++) {
            dot += (double) a[i] * (double) b[i];
            na += (double) a[i] * (double) a[i];
            nb += (double) b[i] * (double) b[i];
        }

        if (na == 0.0 || nb == 0.0) return 0.0;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    private String normalize(String s) {
        if (s == null) return "";
        String lower = s.toLowerCase(Locale.ROOT);
        lower = NON_WORD.matcher(lower).replaceAll(" ");
        return lower.replaceAll("\\s+", " ").trim();
    }

    private boolean containsPhrase(String text, String phrase) {
        if (phrase.isBlank()) return false;
        return (" " + text + " ").contains(" " + phrase + " ");
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private List<String> buildSuggestions(List<String> missing) {
        List<String> suggestions = new ArrayList<>();
        if (missing.isEmpty()) {
            suggestions.add("CV’in job ile oldukça uyumlu. Proje çıktıları ve metriklerle güçlendir.");
            suggestions.add("Son projelerde kullanılan teknolojileri (Spring Security, JWT, PostgreSQL vb.) net maddeleyerek yaz.");
            return suggestions;
        }
        suggestions.add("Eksik skill’ler için CV’ye 1-2 proje maddesi ekle (kullandığın teknoloji + sonuç/etki).");
        suggestions.add("Eksik skill’lerin her biri için kısa öğrenme planı oluştur (3-5 gün mini uygulama).");
        if (missing.size() <= 5) {
            suggestions.add("Öncelik sırası: " + String.join(", ", missing) + " (job’da geçtiği için).");
        } else {
            suggestions.add("Öncelik sırası: job’da en sık geçen 5 skill’i hedefle ve CV’de somut örneklerle göster.");
        }
        return suggestions;
    }

    // --- DTOs for embed service ---
    public record EmbedRequest(String text) {}

    public static class EmbedResponse {
        public float[] embedding;

        public EmbedResponse() {}
        public EmbedResponse(float[] embedding) { this.embedding = embedding; }
    }

    public record MatchResult(double score, List<String> missingSkills, List<String> suggestions) {}
}
