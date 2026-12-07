package br.edu.sma.service.analysis;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Component;

/** Escolhe o {@link ITextExtractor} pela extensão do arquivo. */
@Component
public class TextExtractorRegistry {
    private final List<ITextExtractor> extractors;

    public TextExtractorRegistry(List<ITextExtractor> extractors) {
        this.extractors = extractors;
    }

    public Optional<ITextExtractor> forFileName(String fileName) {
        String ext = extension(fileName);
        return extractors.stream().filter(e -> e.extensao().equals(ext)).findFirst();
    }

    public List<String> extensoesAceitas() {
        return extractors.stream().map(ITextExtractor::extensao).sorted().toList();
    }

    public static String extension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
