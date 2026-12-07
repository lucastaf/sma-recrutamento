package br.edu.sma.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.sma.web.dto.MensagemDto;

@RestController
public class ComunicacaoController {
    private final ConsultaService consultas;

    public ComunicacaoController(ConsultaService consultas) {
        this.consultas = consultas;
    }

    @GetMapping("/api/comunicacoes")
    public List<MensagemDto> listar(@RequestParam(value = "candidaturaId", required = false) Long candidaturaId) {
        return consultas.mensagens(candidaturaId);
    }
}
