package br.edu.sma.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.sma.domain.Proposal;
import br.edu.sma.jade.PortalGateway;
import br.edu.sma.service.CandidateReplyService;
import br.edu.sma.service.CandidateReplyService.ReplyView;
import br.edu.sma.web.dto.RespostaInfoDto;
import br.edu.sma.web.dto.RespostaRequest;

/** Endpoints usados pelo candidato, a partir do link recebido por e-mail. */
@RestController
public class RespostaController {
    private final CandidateReplyService replyService;
    private final ConsultaService consultas;
    private final PortalGateway portal;

    public RespostaController(CandidateReplyService replyService, ConsultaService consultas, PortalGateway portal) {
        this.replyService = replyService;
        this.consultas = consultas;
        this.portal = portal;
    }

    @GetMapping("/api/respostas/{token}")
    public RespostaInfoDto consultar(@PathVariable String token) {
        ReplyView view = replyService.consultar(token);
        String primeiroNome = view.candidatura().nome() == null ? null : view.candidatura().nome().trim().split("\\s+")[0];
        return new RespostaInfoDto(primeiroNome, view.vaga().titulo(), view.proposta().expiraEm(),
            view.horarios().stream().map(consultas::horario).toList());
    }

    @PostMapping("/api/respostas/{token}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void responder(@PathVariable String token, @RequestBody RespostaRequest request) {
        Proposal proposta = replyService.responder(token, request.horarioId());
        portal.send(new WebEvent.RespostaCandidato(proposta.id()));
    }
}
