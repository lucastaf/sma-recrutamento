package br.edu.sma.service.analysis;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;

@Component
public class PlainTextExtractor implements ITextExtractor {

    @Override
    public String extensao() {
        return "txt";
    }

    @Override
    public boolean conteudoValido(byte[] conteudo) {
        try {
            decode(conteudo);
            return true;
        } catch (CharacterCodingException e) {
            return false;
        }
    }

    @Override
    public String extrair(byte[] conteudo) throws ResumeAnalysisException {
        try {
            return decode(conteudo).strip();
        } catch (CharacterCodingException e) {
            throw new ResumeAnalysisException("o arquivo de texto não está em UTF-8", e);
        }
    }

    @Override
    public String contentType() {
        return "text/plain; charset=UTF-8";
    }

    private static String decode(byte[] conteudo) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(conteudo))
            .toString();
    }
}
