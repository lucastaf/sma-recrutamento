# Identidade visual — Recruta SMA

Guia para manter a apresentação coerente com a aplicação. Todos os valores vêm de
[`web/src/styles.css`](../web/src/styles.css) e do componente [`logo.tsx`](../web/src/components/logo.tsx).

## Nome

**Recruta** + selo **SMA** (Sistema Multiagente). Na escrita corrida use "Recruta SMA". O selo
"SMA" aparece sempre em caixa alta, menor e dentro de uma pílula.

## Símbolo

Quatro nós ligados dentro de um quadrado arredondado, um para cada agente do pipeline:

```
extração ●────● análise
                │   ← traço âmbar: a decisão (score final > mínimo)
comunicação ●────● agendamento
```

A leitura segue o sentido horário: extração → análise → agendamento → comunicação. O único traço em
âmbar é o passo de decisão, da análise para o agendamento. A mesma cor âmbar marca a linha de score
mínimo nos gráficos de score da aplicação.

Arquivos prontos para slides (vetoriais, sem perda de qualidade):

| Arquivo | Uso |
| --- | --- |
| [`brand/logo-claro.svg`](brand/logo-claro.svg) | Logo completo sobre fundo claro |
| [`brand/logo-escuro.svg`](brand/logo-escuro.svg) | Logo completo sobre fundo escuro |
| [`brand/simbolo.svg`](brand/simbolo.svg) | Só o símbolo (capa, rodapé, ícone) |
| [`brand/simbolo-escuro.svg`](brand/simbolo-escuro.svg) | Símbolo para fundos escuros |

Deixe ao redor do símbolo uma margem livre de pelo menos metade da sua largura. Não gire, não
aplique sombra e não troque as cores dos nós.

## Cores

### Principais

| Papel | Claro | Escuro | Uso |
| --- | --- | --- | --- |
| Primária (azul-petróleo) | `#0B6A86` | `#3FB6D3` | Botões, destaques, títulos de seção, o quadrado do símbolo |
| Primária escura | `#08516A` | `#BFE6F0` | Texto sobre fundo secundário |
| Secundária (petróleo suave) | `#DCEDF2` | `#143542` | Pílulas, fundos de destaque, selo "SMA" |
| Sinal (âmbar) | `#D48C00` | `#F4B63F` | Use pouco: limiares, a decisão e um único número de destaque por slide |
| Tinta (texto) | `#0E1F2A` | `#E6EFF2` | Texto principal |
| Texto secundário | `#4F6370` | `#93A9B4` | Legendas, notas |
| Fundo | `#F1F5F7` | `#0A171E` | Fundo do slide |
| Cartão | `#FFFFFF` | `#0F212B` | Caixas, tabelas, diagramas |
| Borda | `#D8E2E7` | `#1C3642` | Divisórias, contornos |

### Tons de status

Cada tom tem uma cor de texto forte e um preenchimento suave da mesma família, usados juntos.

| Tom | Texto (claro) | Fundo (claro) | Na aplicação |
| --- | --- | --- | --- |
| Sucesso | `#17754A` | `#DCF2E6` | Entrevista marcada, entrevista realizada |
| Atenção | `#8A5700` | `#FCEFCA` | Não avançou |
| Informação | `#1D5AA6` | `#E0EBF9` | Em andamento / em processamento |
| Erro | `#B42318` | `#FBE4E1` | Falha na leitura do PDF ou na análise |
| Violeta | `#6A3FC8` | `#ECE5FB` | Limite de entrevistas atingido |
| Verde-água | `#0B7466` | `#D9F1EC` | Requisitos encontrados no currículo |
| Neutro | `#4C5D68` | `#E6ECEF` | Concluído, entrevista não realizada |

### Gráficos

Em ordem de uso: `#0B6A86`, `#D48C00`, `#5AA9BF`, `#0B7466`, `#9FB2BC`.

Nos diagramas, use as cores dos personagens (seção abaixo) para os quatro agentes e o âmbar `#D48C00`
nas setas de decisão.

## Agentes

Cada agente tem um personagem: uma forma de cor sólida com dois olhos brancos em pílula. Sem contorno,
sombra ou boca. A forma é fixa e os olhos mostram o estado.

![Os quatro agentes](brand/agentes/agentes.png)

| Personagem | Agente | Cor | Forma |
| --- | --- | --- | --- |
| **Lupa** | Extração (`extraction`) | `#2B8FE0` | Círculo, como uma lente que lê o PDF |
| **Nota** | Análise (`analysis`) | `#F29F05` | Triângulo suave, no âmbar da decisão |
| **Hora** | Agendamento (`scheduling`) | `#10AD97` | Quadrado arredondado inclinado, como uma folha de calendário |
| **Eco** | Comunicação (`communication`) | `#8B5CF6` | Nuvem, como um balão de fala |

As cores são as mesmas nos temas claro e escuro. Os personagens aparecem na lista de candidaturas (quem
está trabalhando agora) e no detalhe de cada candidatura (o que cada um fez).

### Estados

![Estados dos agentes](brand/agentes/estados.png)

| Estado | Olhos | Na aplicação |
| --- | --- | --- |
| Atento ou trabalhando | Pílulas em pé; ao trabalhar, olham de um lado para o outro e o corpo quica de leve | O agente está com a candidatura |
| Concluiu | Arcos, olhos sorrindo | Fez a sua parte |
| Falhou | Pílulas curtas, caídas para fora | Falha na leitura do PDF ou na análise |
| Aguardando | Fechados, corpo em cinza | Ainda não chegou a vez dele, ou não foi acionado |

### Arquivos

Todos em [`brand/agentes/`](brand/agentes/), vetoriais:

- `lupa.svg`, `nota.svg`, `hora.svg`, `eco.svg`: cada personagem atento.
- `<nome>-feliz.svg`, `<nome>-triste.svg`, `<nome>-dormindo.svg`: os outros estados.
- `agentes.svg` / `agentes.png`: os quatro em fila, com nome e papel (capa, slide de arquitetura).
- `estados.svg` / `estados.png`: a tabela de estados.

Os arquivos são gerados por `python3 scripts/generate_agent_svgs.py`, a partir da mesma geometria do
componente [`agent-avatar.tsx`](../web/src/features/agents/agent-avatar.tsx). Nomes, papéis e cores
ficam em um só lugar no código: [`agents.ts`](../web/src/features/agents/agents.ts).

Regras: não troque as cores entre personagens, não adicione rostos ou acessórios e mantenha os olhos
brancos. Para um agente fora de ação, use a versão "dormindo" em vez de apagar o personagem.

## Tipografia

| Uso | Fonte | Peso | Observações |
| --- | --- | --- | --- |
| Títulos e números grandes | **Space Grotesk** | 600 (semibold) | Espaçamento entre letras levemente negativo (−0,02 a −0,03 em) |
| Texto, tabelas, legendas | **IBM Plex Sans** | 400 / 500 | Números tabulares nas tabelas de score |
| Código e nomes técnicos | IBM Plex Mono (ou a mono do sistema) | 400 | `conversationId`, performativas ACL, nomes de classes |

Ambas são gratuitas no Google Fonts. Escala sugerida para slides 16:9: título 44–56 pt,
subtítulo 24–28 pt, corpo 18–20 pt e legenda 14 pt.

## Formas e estilo

- **Cantos arredondados:** raio base de 12 px. Cartões grandes usam ~17 px e pílulas são totalmente
  arredondadas.
- **Sombras:** quase nenhuma. Prefira borda de 1 px na cor de borda. Quando precisar de elevação,
  use uma sombra longa e suave (`0 12px 32px -16px` com ~18% de opacidade da tinta).
- **Badges de status:** pílula com o texto no tom forte sobre o preenchimento suave.
- **Barras de score:** trilho em `#E6EDF0`, preenchimento na primária e um traço âmbar vertical no
  score mínimo. A regra "aprovado se final > mínimo" fica visível só pela posição do traço.
- **Ícones:** [Lucide](https://lucide.dev), traço de 2 px e cantos arredondados. São os mesmos da
  aplicação, como `briefcase-business`, `calendar-days`, `file-text`, `file-up` e `mail`.
- **Tom de voz:** português direto e cordial, frases curtas, sem jargão para o recrutador. Os termos
  técnicos (ACL, O2A, PEAS) ficam para os slides de arquitetura.

## Modelo de slide sugerido

- **Capa:** fundo escuro `#0A171E`, `logo-escuro.svg` grande, título em Space Grotesk e um único
  detalhe âmbar (por exemplo, um sublinhado).
- **Conteúdo:** fundo claro `#F1F5F7`, cartões brancos com borda `#D8E2E7`, título em primária
  `#0B6A86` e marcador âmbar só no ponto principal.
- **Diagramas de agentes:** os personagens e as cores deles, com as mensagens ACL rotuladas em mono.
- **Demonstração:** capturas da aplicação no tema claro e moldura de cartão com raio de 12 px.
