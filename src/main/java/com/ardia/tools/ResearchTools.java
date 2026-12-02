
package com.ardia.tools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;

@Component
public class ResearchTools {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public String search(String query) throws Exception {

        String apiKey = System.getenv("TAVILY_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "TAVILY_API_KEY environment variable is missing."
            );
        }

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty."
            );
        }

        query = query.trim();

        if (query.length() > 400) {
            query = query.substring(0, 400);
        }

        Map<String, Object> requestBody = Map.of(
                "query", query,
                "topic", "general",
                "search_depth", "basic",
                "max_results", 5,
                "include_answer", false,
                "include_raw_content", false
        );

        String json = mapper.writeValueAsString(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.tavily.com/search"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int status = response.statusCode();

        if (status == 401 || status == 403) {
            throw new IOException(
                    "Tavily authentication failed. Check the API key."
            );
        }

        if (status == 429) {
            throw new IOException(
                    "Tavily rate limit reached. Please wait before retrying."
            );
        }

        if (status != 200) {
            throw new IOException(
                    "Tavily returned HTTP status: " + status
            );
        }

        JsonNode root = mapper.readTree(response.body());
        JsonNode results = root.path("results");

        StringBuilder output = new StringBuilder();

        output.append("Provider: Tavily Search API\n");
        output.append("Query: ").append(query).append("\n\n");

        if (!results.isArray() || results.isEmpty()) {
            output.append("No search results were found.");
            return output.toString();
        }

        int count = 1;

        for (JsonNode result : results) {

            String title = result.path("title").asText("Untitled");
            String content = result.path("content").asText("");
            String url = result.path("url").asText("");

            if (content.isBlank() || url.isBlank()) {
                continue;
            }

            output.append("SOURCE ").append(count++).append("\n");
            output.append("Title: ").append(title).append("\n");
            output.append("Content: ").append(content).append("\n");
            output.append("URL: ").append(url).append("\n\n");
        }

        if (count == 1) {
            output.append("No usable search results were returned.");
        }

        return output.toString();
    }

    public String calculate(String expression) {

        try {
            String s = expression.replaceAll(
                    "[^0-9+*/().%\\- ]", ""
            ).trim();

            if (s.isBlank()) {
                return "No safe numeric expression found.";
            }

            return "Calculator accepts basic arithmetic only. "
                    + "Expression received: " + s
                    + ". Use the LLM to explain; "
                    + "no arbitrary code is evaluated.";

        } catch (Exception e) {
            return "Calculation unavailable: " + e.getMessage();
        }
    }
}
