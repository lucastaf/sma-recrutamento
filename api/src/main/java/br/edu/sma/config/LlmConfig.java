package br.edu.sma.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Modelos do LangChain4j. O provedor é o Ollama (local e gratuito); para trocar de provedor basta
 * substituir estes dois beans.
 */
@Configuration
public class LlmConfig {

    @Bean
    ChatModel chatModel(
            @Value("${sma.llm.base-url}") String baseUrl,
            @Value("${sma.llm.chat-model}") String modelName,
            @Value("${sma.llm.timeout-seconds}") long timeoutSeconds) {
        return OllamaChatModel.builder()
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.0)
                .responseFormat(ResponseFormat.JSON)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .build();
    }

    @Bean
    EmbeddingModel embeddingModel(
            @Value("${sma.llm.base-url}") String baseUrl,
            @Value("${sma.llm.embedding-model}") String modelName,
            @Value("${sma.llm.timeout-seconds}") long timeoutSeconds) {
        return OllamaEmbeddingModel.builder()
                .baseUrl(baseUrl)
                .modelName(modelName)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .build();
    }
}
