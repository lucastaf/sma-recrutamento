"""Gera currículos de exemplo em PDF (texto selecionável) para testar o fluxo.

Uso: python3 scripts/generate_resumes.py  ->  api/src/main/resources/seed/curriculos/*.pdf\nOs PDFs são usados pelo seed de demonstração e podem ser enviados manualmente pela tela da vaga.
Sem dependências externas: escreve o PDF à mão com a fonte Helvetica (WinAnsi).
"""

from pathlib import Path

RESUMES = {
    "ana-souza.pdf": [
        "Ana Souza",
        "Desenvolvedora Back-end Sênior | São Paulo, SP | ana.souza@example.com",
        "",
        "RESUMO",
        "Engenheira de software com 7 anos de experiência em Java e Spring Boot, construindo",
        "APIs REST e microsserviços de alta disponibilidade para o setor financeiro.",
        "",
        "EXPERIÊNCIA",
        "2021-2026  Banco Digital Aurora - Desenvolvedora Back-end Sênior",
        "  - APIs REST com Java 17, Spring Boot e Spring Data JPA (5 milhões de transações/dia)",
        "  - Modelagem e otimização de consultas em PostgreSQL; migrações com Flyway",
        "  - Mensageria com Kafka; deploy com Docker e Kubernetes na AWS",
        "  - Mentoria de 4 desenvolvedores e revisão de código",
        "2018-2021  Fintech Pagare - Desenvolvedora Java",
        "  - Testes automatizados com JUnit 5 e Testcontainers",
        "  - Integração contínua com GitHub Actions",
        "",
        "FORMAÇÃO",
        "Bacharelado em Ciência da Computação - Universidade de São Paulo (2017)",
        "",
        "COMPETÊNCIAS",
        "Java, Spring Boot, PostgreSQL, Docker, Kubernetes, Kafka, AWS, Git, Scrum",
        "Idiomas: Inglês avançado (fluente em reuniões técnicas), Espanhol intermediário",
    ],
    "diego-martins.pdf": [
        "Diego Martins",
        "Desenvolvedor Java Júnior | Florianópolis, SC | diego.martins@example.com",
        "",
        "RESUMO",
        "Desenvolvedor em início de carreira, com 1 ano e meio de experiência em Java.",
        "",
        "EXPERIÊNCIA",
        "2025-2026  Software House Litoral - Desenvolvedor Júnior",
        "  - Manutenção de sistemas em Java 11 e Spring MVC",
        "  - Consultas SQL em MySQL e correção de bugs",
        "2024-2025  Estágio em desenvolvimento - Prefeitura Municipal",
        "  - Relatórios em Java e planilhas",
        "",
        "FORMAÇÃO",
        "Sistemas de Informação - Universidade do Vale do Itajaí (cursando)",
        "",
        "COMPETÊNCIAS",
        "Java, Spring, MySQL, Git, HTML, CSS",
    ],
    "bruno-lima.pdf": [
        "Bruno Lima",
        "Desenvolvedor Front-end Pleno | Belo Horizonte, MG | bruno.lima@example.com",
        "",
        "RESUMO",
        "Desenvolvedor front-end com 4 anos de experiência em React e TypeScript,",
        "focado em acessibilidade (WCAG) e design systems.",
        "",
        "EXPERIÊNCIA",
        "2022-2026  Agência Pixel - Desenvolvedor Front-end",
        "  - Aplicações em React, TypeScript, Vite e Tailwind CSS",
        "  - Biblioteca de componentes acessíveis documentada no Storybook",
        "  - Testes com Vitest e Testing Library; cobertura acima de 80%",
        "2020-2022  Startup Rota - Estagiário de Front-end",
        "  - Landing pages com JavaScript e CSS",
        "",
        "COMPETÊNCIAS",
        "React, TypeScript, JavaScript, Tailwind CSS, Acessibilidade, Testes, Figma, Git",
        "Idiomas: Inglês intermediário",
    ],
    "fernanda-alves.pdf": [
        "Fernanda Alves",
        "Engenheira Front-end Sênior | Recife, PE | fernanda.alves@example.com",
        "",
        "RESUMO",
        "8 anos criando interfaces web performáticas; referência em React e acessibilidade.",
        "",
        "EXPERIÊNCIA",
        "2020-2026  Marketplace Nordeste - Engenheira Front-end Sênior",
        "  - Liderou a migração de JavaScript para TypeScript em 300 mil linhas de código",
        "  - Criou o design system da empresa com React, Tailwind CSS e Radix",
        "  - Auditorias de acessibilidade e testes end-to-end com Playwright",
        "2017-2020  Portal Notícias Já - Desenvolvedora Web",
        "  - Otimização de Core Web Vitals e renderização no servidor com Next.js",
        "",
        "COMPETÊNCIAS",
        "React, TypeScript, Next.js, Tailwind CSS, Acessibilidade, Testes, Playwright, GraphQL",
    ],
    "carla-mendes.pdf": [
        "Carla Mendes",
        "Analista de Dados Pleno | Curitiba, PR | carla.mendes@example.com",
        "",
        "RESUMO",
        "Analista de dados com 5 anos de experiência transformando dados em decisões.",
        "",
        "EXPERIÊNCIA",
        "2021-2026  Rede Varejo Sul - Analista de Dados",
        "  - Dashboards executivos em Power BI usados por 40 lojas",
        "  - Consultas SQL complexas em PostgreSQL e BigQuery",
        "  - Automação de relatórios com Python (pandas) e Airflow",
        "  - Testes A/B e análises de estatística descritiva e inferencial",
        "2019-2021  Consultoria Insight - Assistente de BI",
        "",
        "COMPETÊNCIAS",
        "SQL, Python, Power BI, Estatística, Excel, Comunicação com áreas de negócio",
    ],
    "eduardo-costa.pdf": [
        "Eduardo Costa",
        "Engenheiro DevOps / SRE | Porto Alegre, RS | eduardo.costa@example.com",
        "",
        "RESUMO",
        "6 anos automatizando infraestrutura em nuvem e pipelines de entrega.",
        "",
        "EXPERIÊNCIA",
        "2021-2026  Plataforma Saúde+ - Engenheiro SRE",
        "  - Clusters Kubernetes (EKS) com Terraform e Helm",
        "  - Pipelines de CI/CD com GitHub Actions e Argo CD",
        "  - Observabilidade com Prometheus e Grafana; SLOs e plantão",
        "2019-2021  Hospedagem Gaúcha - Analista de Infraestrutura",
        "  - Containers Docker, servidores Linux e scripts em Bash",
        "",
        "COMPETÊNCIAS",
        "Docker, Kubernetes, Terraform, AWS, CI/CD, Linux, Prometheus, Python",
        "Certificações: AWS Solutions Architect Associate, CKA",
    ],
    "gabriela-nunes.pdf": [
        "Gabriela Nunes",
        "Engenheira de Plataforma | Campinas, SP | gabriela.nunes@example.com",
        "",
        "RESUMO",
        "Engenheira de plataforma com 5 anos em infraestrutura como código e Kubernetes.",
        "",
        "EXPERIÊNCIA",
        "2022-2026  Logística Expressa - Engenheira de Plataforma",
        "  - Provisionamento em AWS com Terraform; módulos reutilizáveis",
        "  - Kubernetes com Docker, CI/CD em GitLab e segurança de containers",
        "2021-2022  Telecom Conecta - Analista DevOps",
        "",
        "COMPETÊNCIAS",
        "Terraform, AWS, Kubernetes, Docker, CI/CD, Linux, Go",
    ],
    "rafael-pereira.pdf": [
        "Rafael Pereira",
        "Designer Gráfico | Salvador, BA | rafael.pereira@example.com",
        "",
        "RESUMO",
        "Designer gráfico com foco em identidade visual e materiais impressos.",
        "",
        "EXPERIÊNCIA",
        "2019-2026  Estúdio Maré - Designer Gráfico",
        "  - Identidade visual, embalagens e campanhas para redes sociais",
        "  - Edição de imagens no Photoshop e diagramação no InDesign",
        "",
        "COMPETÊNCIAS",
        "Photoshop, Illustrator, InDesign, Tipografia, Fotografia",
    ],
}

def escape(text: str) -> bytes:
    raw = text.encode("cp1252")
    return raw.replace(b"\\", b"\\\\").replace(b"(", b"\\(").replace(b")", b"\\)")


def build_pdf(lines: list[str]) -> bytes:
    stream = b"BT /F1 11 Tf 14 TL 56 790 Td\n"
    for index, line in enumerate(lines):
        if index == 0:
            stream += b"/F1 18 Tf (" + escape(line) + b") Tj T* /F1 11 Tf\n"
        else:
            stream += b"(" + escape(line) + b") Tj T*\n"
    stream += b"ET"

    objects = [
        b"<< /Type /Catalog /Pages 2 0 R >>",
        b"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
        b"/Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>",
        b"<< /Length " + str(len(stream)).encode() + b" >>\nstream\n" + stream + b"\nendstream",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
    ]
    pdf = b"%PDF-1.4\n"
    offsets = []
    for number, body in enumerate(objects, start=1):
        offsets.append(len(pdf))
        pdf += f"{number} 0 obj\n".encode() + body + b"\nendobj\n"
    xref = len(pdf)
    pdf += f"xref\n0 {len(objects) + 1}\n0000000000 65535 f \n".encode()
    pdf += b"".join(f"{offset:010d} 00000 n \n".encode() for offset in offsets)
    pdf += f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\nstartxref\n{xref}\n%%EOF\n".encode()
    return pdf


def main() -> None:
    target = Path(__file__).resolve().parent.parent / "api/src/main/resources/seed/curriculos"
    target.mkdir(parents=True, exist_ok=True)
    for name, lines in RESUMES.items():
        (target / name).write_bytes(build_pdf(lines))
        print(f"gerado {target / name}")
    # PDF sem texto extraível (somente desenho), para testar a falha de extração.
    (target / "helena-rocha-escaneado.pdf").write_bytes(build_pdf([]).replace(b"BT /F1 11 Tf 14 TL 56 790 Td\nET",
                                                                 b"0 0 m 100 100 l S"))
    print(f"gerado {target / 'helena-rocha-escaneado.pdf'}")


if __name__ == "__main__":
    main()
