package com.cea.agent.config;

import com.cea.agent.llm.BedrockLlmClient;
import com.cea.agent.llm.LlmClient;
import com.cea.agent.llm.MockLlmClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmClientConfig {

    @Bean
    public LlmClient llmClient(
            @Value("${agent.llm.provider}") String provider,
            @Value("${agent.llm.model}") String model) {
        return switch (provider.toLowerCase()) {
            case "bedrock" -> new BedrockLlmClient(model);
            default -> new MockLlmClient();
        };
    }
}
