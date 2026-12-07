package br.edu.sma.domain;

/** Recomendação de apoio à decisão. A decisão final é sempre do RH. */
public enum Recommendation {
    ALTA, MEDIA, BAIXA;

    public static Recommendation fromScore(int nota) {
        if (nota >= 70) {
            return ALTA;
        }
        return nota >= 40 ? MEDIA : BAIXA;
    }

    public static Recommendation parse(String value, int nota) {
        if (value != null) {
            String v = value.trim().toUpperCase().replace("É", "E");
            for (Recommendation r : values()) {
                if (r.name().equals(v)) {
                    return r;
                }
            }
        }
        return fromScore(nota);
    }
}
