package br.edu.sma.web;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.edu.sma.domain.ApplicationStatus;
import br.edu.sma.domain.JobApplication;
import br.edu.sma.jade.PortalGateway;
import br.edu.sma.service.ApplicationService;
import br.edu.sma.service.exception.ConflictException;
import br.edu.sma.service.exception.InvalidInputException;
import br.edu.sma.service.exception.NotFoundException;
import br.edu.sma.web.dto.CandidaturaDto;
import br.edu.sma.web.dto.UploadResultadoDto;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {
    private static final int MAX_ARQUIVOS = 20;

    private final ApplicationService applicationService;
    private final ConsultaService consultas;
    private final PortalGateway portal;

    public CurriculoController(ApplicationService applicationService, ConsultaService consultas, PortalGateway portal) {
        this.applicationService = applicationService;
        this.consultas = consultas;
        this.portal = portal;
    }

    /** Recebe os currículos, cria as candidaturas e avisa o SMA (o agente de análise faz o resto). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<UploadResultadoDto> enviar(@RequestParam("vagaId") long vagaId,
                                           @RequestParam("arquivos") List<MultipartFile> arquivos) {
        if (arquivos.isEmpty()) {
            throw new InvalidInputException("Selecione pelo menos um arquivo.");
        }
        if (arquivos.size() > MAX_ARQUIVOS) {
            throw new InvalidInputException("Envie no máximo " + MAX_ARQUIVOS + " arquivos por vez.");
        }
        List<UploadResultadoDto> resultados = new ArrayList<>();
        for (MultipartFile arquivo : arquivos) {
            String nome = arquivo.getOriginalFilename();
            try {
                JobApplication app = applicationService.registrarUpload(vagaId, arquivo);
                portal.send(new WebEvent.CurriculoEnviado(app.id()));
                resultados.add(new UploadResultadoDto(nome, true, app.id(), null));
            } catch (InvalidInputException e) {
                resultados.add(new UploadResultadoDto(nome, false, null, e.getMessage()));
            } catch (NotFoundException e) {
                throw e;
            }
        }
        return resultados;
    }

    @GetMapping
    public List<CandidaturaDto> listar(@RequestParam(value = "vagaId", required = false) Long vagaId) {
        return consultas.candidaturas(vagaId);
    }

    /** Devolve o arquivo original. O caminho interno nunca é exposto. */
    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> arquivo(@PathVariable long id) {
        JobApplication app = applicationService.buscar(id);
        Path path = applicationService.arquivo(app);
        if (!Files.isRegularFile(path)) {
            throw new NotFoundException("Arquivo do currículo não encontrado.");
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_TYPE, applicationService.contentType(app))
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                .filename(app.arquivoNome(), StandardCharsets.UTF_8).build().toString())
            .header("X-Content-Type-Options", "nosniff")
            .body(new FileSystemResource(path));
    }

    /** Decisão do RH: selecionar para entrevista. O agendamento é feito pelos agentes. */
    @PostMapping("/{id}/selecionar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void selecionar(@PathVariable long id) {
        exigirStatus(id, EnumSet.of(ApplicationStatus.ANALISADO, ApplicationStatus.SELECIONADO));
        portal.send(new WebEvent.CandidatoSelecionado(id));
    }

    @PostMapping("/{id}/rejeitar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void rejeitar(@PathVariable long id) {
        exigirStatus(id, EnumSet.of(ApplicationStatus.ANALISADO, ApplicationStatus.SELECIONADO));
        portal.send(new WebEvent.CandidatoRejeitado(id));
    }

    /** Gera uma nova proposta de horários (ex.: a anterior expirou sem resposta). */
    @PostMapping("/{id}/nova-proposta")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void novaProposta(@PathVariable long id) {
        exigirStatus(id, EnumSet.of(ApplicationStatus.AGUARDANDO_CANDIDATO));
        portal.send(new WebEvent.NovaProposta(id));
    }

    private void exigirStatus(long id, EnumSet<ApplicationStatus> permitidos) {
        JobApplication app = applicationService.buscar(id);
        if (!permitidos.contains(app.status())) {
            throw new ConflictException("Ação não permitida para uma candidatura em " + app.status() + ".");
        }
    }
}
