package com.example.hiring;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class HiringProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(HiringProjectApplication.class, args);
    }

    @Bean
    CommandLineRunner run() {
        return args -> {

            WebClient webClient = WebClient.create();

            // STEP 1: Generate Webhook
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "Priya kumari");
            requestBody.put("regNo", "21040440026");
            requestBody.put("email", "priya726kumari@gmail.com");

            Map response = webClient.post()
                    .uri("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String webhookUrl = response.get("webhook").toString();
            String accessToken = response.get("accessToken").toString();

            // STEP 2: SQL Query (EVEN - Question 2)
            String finalQuery =
                "WITH high_earners AS (" +
                " SELECT DISTINCT e.emp_id, e.first_name, e.last_name, e.dob, e.department" +
                " FROM employee e" +
                " JOIN payments p ON e.emp_id = p.emp_id" +
                " WHERE p.amount > 70000" +
                "), department_data AS (" +
                " SELECT d.department_id, d.department_name," +
                " ROUND(AVG(EXTRACT(YEAR FROM AGE(CURRENT_DATE, h.dob))), 2) AS average_age," +
                " STRING_AGG(CONCAT(h.first_name, ' ', h.last_name), ', ' ORDER BY h.first_name) AS employee_list" +
                " FROM high_earners h" +
                " JOIN department d ON h.department = d.department_id" +
                " GROUP BY d.department_id, d.department_name" +
                ")" +
                " SELECT department_name, average_age, employee_list" +
                " FROM department_data" +
                " ORDER BY department_id DESC;";

            Map<String, String> finalBody = new HashMap<>();
            finalBody.put("finalQuery", finalQuery);

            // STEP 3: Submit Final Query
            webClient.post()
                    .uri(webhookUrl)
                    .header("Authorization", "Bearer " + accessToken)
                    .bodyValue(finalBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            System.out.println("Submission Completed Successfully!");
        };
    }
}
