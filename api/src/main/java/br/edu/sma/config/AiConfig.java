package br.edu.sma.config;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Modelos usados pela análise. O LLM é a API da Anthropic (exige ANTHROPIC_API_KEY);
 * os embeddings rodam dentro da JVM com o all-MiniLM-L6-v2, sem serviço externo.
 */
@Configuration
public class AiConfig {

    @Bean
    @ConditionalOnExpression("!'${sma.llm.api-key:}'.isBlank()")
    ChatModel chatModel(SmaProperties properties) {
        SmaProperties.Llm llm = properties.llm();
        return AnthropicChatModel.builder()
                .apiKey(llm.apiKey())
                .modelName(llm.model())
                .maxTokens(16_000)
                .timeout(llm.timeout())
                .maxRetries(2)
                .build();
    }

    /** Modelo ONNX local (~25 MB), carregado na inicialização. */
    @Bean
    EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }
}
