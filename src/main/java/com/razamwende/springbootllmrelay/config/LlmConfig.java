package com.razamwende.springbootllmrelay.config;

import com.razamwende.springbootllmrelay.client.LlmClient;
import com.razamwende.springbootllmrelay.client.OllamaClient;
import com.razamwende.springbootllmrelay.client.OpenAiClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(LlmProperties.class)
public class LlmConfig {

    @Bean
    public LlmClient llmClient(LlmProperties props) {
        return switch (props.getProvider().toLowerCase()) {
            case "openai" -> new OpenAiClient(props);
            default -> new OllamaClient(props);
        };
    }
}
