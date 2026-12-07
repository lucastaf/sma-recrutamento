package br.edu.sma.service.analysis;

/** Extrai o texto de um arquivo de currículo. */
public interface ITextExtractor {

    /** Extensão (minúscula, sem ponto) atendida, ex.: "pdf". */
    String extensao();

    /** Confere se o conteúdo é de fato desse tipo (não confia só na extensão). */
    boolean conteudoValido(byte[] conteudo);

    String extrair(byte[] conteudo) throws ResumeAnalysisException;

    String contentType();
}
