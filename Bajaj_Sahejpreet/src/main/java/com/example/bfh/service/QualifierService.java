package com.example.bfh.service;

import com.example.bfh.dto.GenerateWebhookRequest;
import com.example.bfh.dto.GenerateWebhookResponse;
import com.example.bfh.persistence.SubmissionLog;
import com.example.bfh.persistence.SubmissionLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class QualifierService {

    private final WebClient webClient;
    private final SubmissionLogRepository repo;

    public QualifierService(WebClient webClient, SubmissionLogRepository repo) {
        this.webClient = webClient;
        this.repo = repo;
    }

    @Value("${bfh.generate-url}")
    private String generateUrl;

    @Value("${bfh.fallback-submit-url}")
    private String fallbackSubmitUrl;

    @Value("${bfh.candidate.name}")
    private String name;

    @Value("${bfh.candidate.regNo}")
    private String regNo;

    @Value("${bfh.candidate.email}")
    private String email;

    @Value("${bfh.sql.q1-path}")
    private String q1Path;

    @Value("${bfh.sql.q2-path}")
    private String q2Path;

    public void runFlow() {
        // 1) Generate webhook
        GenerateWebhookRequest request = new GenerateWebhookRequest(name, regNo, email);

        GenerateWebhookResponse response = webClient.post()
                .uri(generateUrl)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();

        if (response == null) {
            throw new IllegalStateException("GenerateWebhook returned null response");
        }

        String webhook = (response.webhook() != null && !response.webhook().isBlank())
                ? response.webhook()
                : fallbackSubmitUrl;
        String token = response.accessToken();

        // 2) Choose SQL based on regNo last two digits
        String finalQuery = pickSqlForRegNo(regNo);
        String question = isOdd(lastTwoDigits(regNo)) ? "Q1" : "Q2";

        // 3) Submit the final SQL query to the webhook with JWT in Authorization header
        Mono<String> submitMono = webClient.post()
                .uri(webhook)
                .header("Authorization", token) // token used as-is
                .header("Content-Type", "application/json")
                .bodyValue("{\"finalQuery\":\"" + escapeJson(finalQuery) + "\"}")
                .retrieve()
                .bodyToMono(String.class);

        String submitResult;
        String status = "FAILED";
        try {
            submitResult = submitMono.block();
            status = "SUCCESS";
        } catch (Exception e) {
            submitResult = e.getMessage();
        }

        // 4) Save log in DB
        repo.save(new SubmissionLog(regNo, question, finalQuery, webhook, status));

        System.out.println("Submission status: " + status);
        System.out.println("Server response: " + submitResult);
    }

    private String pickSqlForRegNo(String regNo) {
        int lastTwo = lastTwoDigits(regNo);
        String path = isOdd(lastTwo) ? q1Path : q2Path;
        return readClasspathFile(path);
    }

    private int lastTwoDigits(String regNo) {
        String digits = regNo.replaceAll("[^0-9]", "");
        if (digits.length() < 2) {
            throw new IllegalArgumentException("regNo must contain at least two digits: " + regNo);
        }
        return Integer.parseInt(digits.substring(digits.length() - 2));
    }

    private boolean isOdd(int n) {
        return (n % 2) != 0;
    }

    private String readClasspathFile(String cpPath) {
        try {
            ClassPathResource res = new ClassPathResource(cpPath);
            InputStreamReader reader = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8);
            return FileCopyUtils.copyToString(reader).trim();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read SQL file: " + cpPath, e);
        }
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
