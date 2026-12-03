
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

            if (expression == null || expression.isBlank()) {
                return "CALCULATION_ERROR: Expression cannot be empty.";
            }

            if (expression.length() > 200) {
                return "CALCULATION_ERROR: Expression is too long.";
            }

            ArithmeticParser parser = new ArithmeticParser(expression);

            double result = parser.parse();

            if (!Double.isFinite(result)) {
                return "CALCULATION_ERROR: Result is not a finite number.";
            }

            String formattedResult = java.math.BigDecimal
                    .valueOf(result)
                    .stripTrailingZeros()
                    .toPlainString();

            return "RESULT: " + expression + " = " + formattedResult;

        } catch (Exception e) {

            return "CALCULATION_ERROR: " + e.getMessage();
        }
    }
    private static class ArithmeticParser {

        private final String input;
        private int position = 0;

        ArithmeticParser(String input) {
            this.input = input;
        }

        public double parse() {

            double result = parseExpression();

            skipSpaces();

            if (position != input.length()) {
                throw new IllegalArgumentException(
                        "Unexpected character at position " + position
                );
            }

            return result;
        }

        // Addition and subtraction
        private double parseExpression() {

            double value = parseTerm();

            while (true) {

                skipSpaces();

                if (match('+')) {
                    value += parseTerm();

                } else if (match('-')) {
                    value -= parseTerm();

                } else {
                    return value;
                }
            }
        }

        // Multiplication, division and remainder
        private double parseTerm() {

            double value = parseFactor();

            while (true) {

                skipSpaces();

                if (match('*')) {
                    value *= parseFactor();

                } else if (match('/')) {

                    double divisor = parseFactor();

                    if (divisor == 0) {
                        throw new ArithmeticException(
                                "Division by zero is not allowed."
                        );
                    }

                    value /= divisor;

                } else if (match('%')) {

                    double divisor = parseFactor();

                    if (divisor == 0) {
                        throw new ArithmeticException(
                                "Remainder by zero is not allowed."
                        );
                    }

                    value %= divisor;

                } else {
                    return value;
                }
            }
        }

        // Numbers, parentheses and unary signs
        private double parseFactor() {

            skipSpaces();

            if (match('+')) {
                return parseFactor();
            }

            if (match('-')) {
                return -parseFactor();
            }

            if (match('(')) {

                double value = parseExpression();

                skipSpaces();

                if (!match(')')) {
                    throw new IllegalArgumentException(
                            "Missing closing parenthesis."
                    );
                }

                return value;
            }

            return parseNumber();
        }

        private double parseNumber() {

            skipSpaces();

            int start = position;
            boolean decimalFound = false;

            while (position < input.length()) {

                char c = input.charAt(position);

                if (Character.isDigit(c)) {
                    position++;

                } else if (c == '.' && !decimalFound) {
                    decimalFound = true;
                    position++;

                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException(
                        "Expected a number at position " + position
                );
            }

            String number = input.substring(start, position);

            try {
                return Double.parseDouble(number);

            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number.");
            }
        }

        private boolean match(char expected) {

            if (position < input.length()
                    && input.charAt(position) == expected) {

                position++;
                return true;
            }

            return false;
        }

        private void skipSpaces() {

            while (position < input.length()
                    && Character.isWhitespace(input.charAt(position))) {

                position++;
            }
        }
    }
}
