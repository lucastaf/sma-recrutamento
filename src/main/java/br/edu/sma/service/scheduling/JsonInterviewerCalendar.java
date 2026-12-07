package br.edu.sma.service.scheduling;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.sma.domain.Interviewer;

/** Lê os entrevistadores e suas janelas semanais de entrevistadores.json. */
@Component
public class JsonInterviewerCalendar implements IInterviewerCalendar {
    private final List<Interviewer> entrevistadores;

    public JsonInterviewerCalendar(ObjectMapper mapper) throws IOException {
        try (InputStream in = new ClassPathResource("entrevistadores.json").getInputStream()) {
            this.entrevistadores = List.copyOf(mapper.readValue(in, new TypeReference<List<Interviewer>>() { }));
        }
    }

    @Override
    public List<Interviewer> entrevistadores() {
        return entrevistadores;
    }
}
