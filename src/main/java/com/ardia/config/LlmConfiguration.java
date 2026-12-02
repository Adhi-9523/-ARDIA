
package com.ardia.config;

import com.ardia.agent.Reasoner;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmConfiguration {

    @Bean
    public Reasoner reasoner(
            @Value("${ardia.gemini.api-key:}") String key,
            @Value("${ardia.gemini.model:gemini-3.5-flash-lite}") String model) {

        if (key == null || key.isBlank()) {
            return new Reasoner() {
                public String ask(String system, String prompt) {
                    return "LLM_UNAVAILABLE: Configure GEMINI_AI_KEY.";
                }

                public boolean available() {
                    return false;
                }
            };
        }

        ChatModel llm = GoogleAiGeminiChatModel.builder()
                .apiKey(key)
                .modelName(model)
                .temperature(0.2)
                .build();

        return new Reasoner() {
            public String ask(String system, String prompt) {
                return llm.chat(
                        "SYSTEM: " + system + "\nUSER: " + prompt
                );
            }

            public boolean available() {
                return true;
            }
        };
    }
}
	