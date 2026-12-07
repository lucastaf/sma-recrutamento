package br.edu.sma.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.sma.domain.Interview;
import br.edu.sma.domain.InterviewStatus;
import br.edu.sma.jade.PortalGateway;
import br.edu.sma.service.SchedulingService;
import br.edu.sma.service.exception.ConflictException;
import br.edu.sma.web.dto.AgendamentosDto;

@RestController
public class AgendamentoController {
    private final ConsultaService consultas;
    private final SchedulingService schedulingService;
    private final PortalGateway portal;

    public AgendamentoController(ConsultaService consultas, SchedulingService schedulingService, PortalGateway portal) {
        this.consultas = consultas;
        this.schedulingService = schedulingService;
        this.portal = portal;
    }

    @GetMapping("/api/agendamentos")
    public AgendamentosDto listar() {
        return consultas.agendamentos();
    }

    @PostMapping("/api/entrevistas/{id}/reagendar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void reagendar(@PathVariable long id) {
        exigirConfirmada(id);
        portal.send(new WebEvent.ReagendarEntrevista(id));
    }

    @PostMapping("/api/entrevistas/{id}/cancelar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void cancelar(@PathVariable long id) {
        exigirConfirmada(id);
        portal.send(new WebEvent.CancelarEntrevista(id));
    }

    private void exigirConfirmada(long id) {
        Interview entrevista = schedulingService.buscarEntrevista(id);
        if (entrevista.status() != InterviewStatus.CONFIRMADA) {
            throw new ConflictException("A entrevista não está confirmada.");
        }
    }
}
