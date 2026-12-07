package br.edu.sma.storage;

import br.edu.sma.shared.TextNormalizer;

/** Armazenamento dos PDFs originais dos currículos. */
public interface ResumeStorage {
    void store(String objectKey, byte[] pdf);

    byte[] load(String objectKey);

    /** Nome do objeto definido pelas regras: {@code {id_candidato}_{nome_candidato}}. */
    static String objectKeyFor(Integer candidateId, String candidateName) {
        return candidateId + "_" + TextNormalizer.slug(candidateName);
    }
}
