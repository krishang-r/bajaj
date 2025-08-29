package com.example.bajaj;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
public class StartupRunner {
    // Using RestTemplate for HTTP calls
    private final RestTemplate restTemplate = new RestTemplate();

    @EventListener(ApplicationReadyEvent.class)
    public void onAppStart() {
        System.out.println("[INFO] Application started. Beginning webhook registration...");

        // Step 1: Prepare registration details
        String webhookRegistrationUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> registrationPayload = new HashMap<>();
        registrationPayload.put("name", "Amit Sharma");
        registrationPayload.put("regNo", "REG12985");
        registrationPayload.put("email", "amit.sharma@example.com");

        HttpHeaders registrationHeaders = new HttpHeaders();
        registrationHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> registrationRequest = new HttpEntity<>(registrationPayload, registrationHeaders);

        ResponseEntity<Map> registrationResponse = null;
        try {
            registrationResponse = restTemplate.postForEntity(webhookRegistrationUrl, registrationRequest, Map.class);
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to register webhook: " + e.getMessage());
            return;
        }

        if (registrationResponse == null || registrationResponse.getStatusCode() != HttpStatus.OK) {
            System.out.println("[ERROR] Registration failed. Status: " + (registrationResponse != null ? registrationResponse.getStatusCode() : "null"));
            return;
        }

        Map responseMap = registrationResponse.getBody();
        if (responseMap == null) {
            System.out.println("[ERROR] Registration response body is empty.");
            return;
        }

        String webhookUrl = (String) responseMap.get("webhook");
        String jwtAccessToken = (String) responseMap.get("accessToken");
        System.out.println("[DEBUG] Webhook URL received: " + webhookUrl);
        System.out.println("[DEBUG] JWT token received: " + jwtAccessToken);

        // Step 2: Figure out which SQL question to answer
        // For regNo ending in 85 (odd), it's Question 1
        String sqlQueryToSubmit = getSqlForQuestion1();
        System.out.println("[INFO] Prepared SQL query for submission:");
        System.out.println(sqlQueryToSubmit);

        // Step 3: Submit the SQL query to the webhook
        Map<String, String> answerPayload = new HashMap<>();
        answerPayload.put("finalQuery", sqlQueryToSubmit);
        HttpHeaders answerHeaders = new HttpHeaders();
        answerHeaders.setContentType(MediaType.APPLICATION_JSON);
        answerHeaders.set("Authorization", jwtAccessToken);
        System.out.println("[DEBUG] Authorization header: " + answerHeaders.getFirst("Authorization"));
        HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerPayload, answerHeaders);

        ResponseEntity<String> answerResponse = null;
        try {
            answerResponse = restTemplate.postForEntity(webhookUrl, answerRequest, String.class);
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to submit SQL answer: " + e.getMessage());
            return;
        }

        if (answerResponse != null) {
            System.out.println("[INFO] Submission status: " + answerResponse.getStatusCode());
            System.out.println("[INFO] Server reply: " + answerResponse.getBody());
        } else {
            System.out.println("[ERROR] No response received from webhook submission.");
        }
    }

    // This method returns the SQL for Question 1
    private String getSqlForQuestion1() {
        // TODO: Replace with your actual SQL answer for Question 1
        // Example: List departments with more than 10 employees
        return "SELECT department, COUNT(*) AS total FROM employee GROUP BY department HAVING COUNT(*) > 10;";
    }
}
