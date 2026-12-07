package br.edu.sma.service.analysis;

import java.text.Normalizer;

public final class TextNormalizer {
    private TextNormalizer() {
    }

    /** Minúsculas, sem acentos e com espaços em branco colapsados. */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return decomposed.toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ").strip();
    }
}
