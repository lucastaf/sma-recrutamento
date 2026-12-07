package br.edu.sma.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.sma.service.analysis.ClaudeResumeAnalyzer;
import br.edu.sma.service.analysis.FallbackResumeAnalyzer;
import br.edu.sma.service.analysis.IResumeAnalyzer;
import br.edu.sma.service.analysis.KeywordResumeAnalyzer;

/** Escolhe a implementação de {@link IResumeAnalyzer} pela propriedade sma.analyzer. */
@Configuration
public class AnalyzerConfig {

    @Bean
    @ConditionalOnProperty(name = "sma.analyzer", havingValue = "claude", matchIfMissing = true)
    IResumeAnalyzer claudeComReserva(@Value("${ANTHROPIC_API_KEY:}") String apiKey) {
        // A chave vem da variável de ambiente (Docker) ou do arquivo .env (spring.config.import no application.yml).
        return new FallbackResumeAnalyzer(new ClaudeResumeAnalyzer(apiKey), new KeywordResumeAnalyzer());
    }

    @Bean
    @ConditionalOnProperty(name = "sma.analyzer", havingValue = "keyword")
    IResumeAnalyzer somentePalavrasChave() {
        return new KeywordResumeAnalyzer();
    }
}
