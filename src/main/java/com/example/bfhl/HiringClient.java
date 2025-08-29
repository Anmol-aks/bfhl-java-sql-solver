package com.example.bfhl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class HiringClient {
    private static final Logger log = LoggerFactory.getLogger(HiringClient.class);
    private final WebClient webClient;
    private final EndpointsProperties endpoints;

    public HiringClient(EndpointsProperties endpoints) {
        this.endpoints = endpoints;
        this.webClient = WebClient.builder().build();
    }

    public Mono<GenerateWebhookResponse> generateWebhook(GenerateWebhookRequest req) {
        log.info("POST generateWebhook -> {}", endpoints.getGenerateWebhook());
        return webClient.post()
                .uri(endpoints.getGenerateWebhook())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class);
    }

    public Mono<String> submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        String url = (webhookUrl != null && !webhookUrl.isBlank()) ? webhookUrl : endpoints.getSubmitWebhook();
        log.info("POST finalQuery to webhook -> {}", url);
        return webClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", accessToken) // per spec: raw token, not 'Bearer '
                .body(BodyInserters.fromValue(new SubmitRequest(finalQuery)))
                .retrieve()
                .bodyToMono(String.class);
    }
}
