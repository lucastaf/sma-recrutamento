package br.edu.sma.seed;

import br.edu.sma.candidate.CandidateService;
import br.edu.sma.opening.OpeningDtos.OpeningDetail;
import br.edu.sma.opening.OpeningDtos.OpeningInput;
import br.edu.sma.opening.OpeningDtos.RequisiteInput;
import br.edu.sma.opening.OpeningRepository;
import br.edu.sma.opening.OpeningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Dados de demonstração para apresentações: com o banco vazio, cadastra vagas reais e envia currículos
 * de exemplo pelo mesmo caminho da API, então os agentes processam tudo de verdade (extração, análise
 * com LLM, agendamento e emails). Ligado por SEED_DEMO_DATA=true.
 */
@Component
@ConditionalOnProperty(name = "sma.seed.enabled", havingValue = "true")
public class DemoDataSeeder {
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final OpeningRepository openings;
    private final OpeningService openingService;
    private final CandidateService candidateService;

    public DemoDataSeeder(OpeningRepository openings, OpeningService openingService,
                          CandidateService candidateService) {
        this.openings = openings;
        this.openingService = openingService;
        this.candidateService = candidateService;
    }

    /** Roda depois do JADE subir (ordem maior), para que os agentes recebam as candidaturas. */
    @EventListener(ApplicationReadyEvent.class)
    @Order(100)
    public void seed() {
        if (openings.count() > 0) {
            log.info("Seed de demonstração ignorado: o banco já tem vagas.");
            return;
        }
        OpeningDetail backend = create("Desenvolvedor(a) Back-end Java Sênior", """
                Buscamos uma pessoa desenvolvedora back-end para o time de Pagamentos. Você vai projetar e \
                manter APIs REST e microsserviços em Java com Spring Boot, modelar dados em PostgreSQL, \
                trabalhar com containers e participar das decisões de arquitetura. Modelo híbrido em São Paulo.""",
                60, 3, true, List.of(
                        req("Java", 30), req("Spring Boot", 25), req("PostgreSQL", 15),
                        req("Docker", 10), req("Kubernetes", 10), req("Inglês", 10)));
        OpeningDetail frontend = create("Desenvolvedor(a) Front-end React", """
                Procuramos alguém para construir as interfaces do nosso produto SaaS com React e TypeScript, \
                cuidando de acessibilidade, testes e da evolução do design system junto ao time de design. \
                Trabalho remoto.""",
                65, 2, true, List.of(
                        req("React", 30), req("TypeScript", 25), req("Tailwind CSS", 15),
                        req("Acessibilidade", 15), req("Testes", 15)));
        OpeningDetail data = create("Analista de Dados Pleno", """
                Vaga para apoiar as áreas comerciais com análises, indicadores e dashboards. Você vai escrever \
                consultas SQL, automatizar relatórios em Python e apresentar resultados para gestores.""",
                55, 2, true, List.of(
                        req("SQL", 30), req("Python", 25), req("Power BI", 20),
                        req("Estatística", 15), req("Comunicação", 10)));
        OpeningDetail devops = create("Engenheiro(a) DevOps", """
                Time de Plataforma procura pessoa engenheira DevOps para automatizar infraestrutura na AWS com \
                Terraform, operar clusters Kubernetes e evoluir pipelines de CI/CD. Apenas uma entrevista \
                disponível nesta rodada.""",
                60, 1, true, List.of(
                        req("Docker", 20), req("Kubernetes", 25), req("Terraform", 20),
                        req("AWS", 20), req("CI/CD", 15)));
        create("Product Designer (UX/UI)", """
                Pessoa designer de produto para conduzir pesquisas com usuários, prototipar fluxos e manter o \
                design system. Processo encerrado: a vaga está fechada para novos currículos.""",
                70, 2, false, List.of(
                        req("Figma", 35), req("Pesquisa com usuários", 25), req("Design system", 20),
                        req("Prototipação", 20)));

        apply(backend, "Ana Souza", "ana.souza@example.com", "ana-souza.pdf");
        apply(backend, "Diego Martins", "diego.martins@example.com", "diego-martins.pdf");
        apply(backend, "Bruno Lima", "bruno.lima@example.com", "bruno-lima.pdf");
        apply(frontend, "Fernanda Alves", "fernanda.alves@example.com", "fernanda-alves.pdf");
        apply(frontend, "Bruno Lima", "bruno.lima@example.com", "bruno-lima.pdf");
        apply(data, "Carla Mendes", "carla.mendes@example.com", "carla-mendes.pdf");
        apply(data, "Helena Rocha", "helena.rocha@example.com", "helena-rocha-escaneado.pdf");
        apply(devops, "Eduardo Costa", "eduardo.costa@example.com", "eduardo-costa.pdf");
        apply(devops, "Gabriela Nunes", "gabriela.nunes@example.com", "gabriela-nunes.pdf");
        apply(devops, "Rafael Pereira", "rafael.pereira@example.com", "rafael-pereira.pdf");
        log.info("Seed de demonstração criado: 5 vagas e 10 candidaturas enviadas aos agentes.");
    }

    private OpeningDetail create(String title, String description, int minScore, int maxInterviews, boolean open,
                                 List<RequisiteInput> requisites) {
        return openingService.create(new OpeningInput(title, description, open, minScore, maxInterviews, requisites));
    }

    private void apply(OpeningDetail opening, String name, String email, String resumeFile) {
        candidateService.apply(opening.id(), name, email, read("seed/curriculos/" + resumeFile));
    }

    private static RequisiteInput req(String text, int weight) {
        return new RequisiteInput(text, weight);
    }

    private static byte[] read(String path) {
        try (var input = new ClassPathResource(path).getInputStream()) {
            return input.readAllBytes();
        } catch (IOException exception) {
            throw new UncheckedIOException("Currículo de exemplo não encontrado: " + path, exception);
        }
    }
}
