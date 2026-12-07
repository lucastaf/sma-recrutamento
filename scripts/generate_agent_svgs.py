"""Gera os SVGs dos agentes (Lupa, Nota, Hora, Eco) para slides e documentação.

A geometria espelha web/src/features/agents/agent-avatar.tsx: se mudar uma forma lá,
mude aqui também e rode de novo:

    python3 scripts/generate_agent_svgs.py

Saída em docs/brand/agentes/: um SVG por agente (olhos abertos), um por agente e estado,
a fila dos quatro com nomes (agentes.svg) e a tabela de estados (estados.svg).
"""

from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "docs" / "brand" / "agentes"

AGENTS = [
    {
        "id": "lupa", "name": "Lupa", "role": "Extração", "color": "#2b8fe0",
        "body": '<circle cx="24" cy="25" r="20"/>',
        "eyes": [(18.5, 22), (28, 22)], "tilt": -8,
    },
    {
        "id": "nota", "name": "Nota", "role": "Análise", "color": "#f29f05",
        "body": '<path d="M24 4.5c2.9 0 4.9 2 6.8 5.1l12.4 21.1c3.4 5.8.2 12.3-8.8 13.2'
                '-3.4.4-7 .6-10.4.6s-7-.2-10.4-.6C4.6 43 1.4 36.5 4.8 30.7L17.2 9.6'
                'C19.1 6.5 21.1 4.5 24 4.5Z"/>',
        "eyes": [(19.5, 30), (28.5, 30)], "tilt": 6,
    },
    {
        "id": "hora", "name": "Hora", "role": "Agendamento", "color": "#10ad97",
        "body": '<rect x="6" y="7" width="36" height="36" rx="11" transform="rotate(-10 24 25)"/>',
        "eyes": [(18.5, 24), (28.5, 22.4)], "tilt": -10,
    },
    {
        "id": "eco", "name": "Eco", "role": "Comunicação", "color": "#8b5cf6",
        "body": '<circle cx="15" cy="27" r="10.5"/><circle cx="25" cy="17.5" r="11.5"/>'
                '<circle cx="34" cy="27.5" r="10"/><circle cx="24" cy="33" r="11"/>',
        "eyes": [(19.5, 25), (28.5, 25)], "tilt": 4,
    },
]

STATES = [
    ("aberto", "Atento / trabalhando"),
    ("feliz", "Concluiu"),
    ("triste", "Falhou"),
    ("dormindo", "Aguardando"),
]


def eyes(agent, state):
    parts = []
    for index, (x, y) in enumerate(agent["eyes"]):
        if state == "feliz":
            parts.append(f'<path d="M{x - 3} {y + 1.6}q3-4.4 6 0" fill="none" stroke="#fff" '
                         'stroke-width="3.2" stroke-linecap="round"/>')
        elif state == "dormindo":
            parts.append(f'<rect x="{x - 3}" y="{y}" width="6" height="2.8" rx="1.4" fill="#fff"/>')
        elif state == "triste":
            angle = 35 if index == 0 else -35
            parts.append(f'<rect x="{x - 2.1}" y="{y - 2}" width="4.2" height="5.6" rx="2.1" '
                         f'fill="#fff" transform="rotate({angle} {x} {y})"/>')
        else:
            parts.append(f'<rect x="{x - 2.2}" y="{y - 4.2}" width="4.4" height="8.4" rx="2.2" '
                         f'fill="#fff" transform="rotate({agent["tilt"]} {x} {y})"/>')
    return "".join(parts)


def character(agent, state="aberto"):
    """Corpo e olhos no grid de 48 unidades, sem o elemento <svg>."""
    color = "#b8c4ca" if state == "dormindo" else agent["color"]
    return f'<g fill="{color}">{agent["body"]}</g>{eyes(agent, state)}'


def standalone(agent, state="aberto"):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" width="480" height="480">'
            f'<title>{agent["name"]}, agente de {agent["role"].lower()}</title>'
            f'{character(agent, state)}</svg>\n')


FONT = "font-family=\"'Space Grotesk', 'IBM Plex Sans', system-ui, sans-serif\""


def lineup():
    cell, width = 260, 260 * len(AGENTS)
    items = []
    for index, agent in enumerate(AGENTS):
        x = index * cell + (cell - 144) / 2
        items.append(f'<g transform="translate({x} 24) scale(3)">{character(agent)}</g>')
        center = index * cell + cell / 2
        items.append(f'<text x="{center}" y="206" text-anchor="middle" font-size="30" '
                     f'font-weight="600" fill="#0e1f2a" {FONT}>{agent["name"]}</text>')
        items.append(f'<text x="{center}" y="238" text-anchor="middle" font-size="20" '
                     f'fill="#4f6370" {FONT}>{agent["role"]}</text>')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} 260" '
            f'width="{width}" height="260"><title>Os quatro agentes</title>{"".join(items)}</svg>\n')


def states_table():
    cell, label_w, head_h = 150, 150, 70
    width = label_w + cell * len(STATES)
    height = head_h + cell * len(AGENTS)
    items = [f'<rect width="{width}" height="{height}" rx="24" fill="#ffffff"/>']
    for column, (_, label) in enumerate(STATES):
        center = label_w + column * cell + cell / 2
        items.append(f'<text x="{center}" y="46" text-anchor="middle" font-size="17" '
                     f'fill="#4f6370" {FONT}>{label}</text>')
    for row, agent in enumerate(AGENTS):
        top = head_h + row * cell
        items.append(f'<text x="28" y="{top + cell / 2 + 8}" font-size="24" font-weight="600" '
                     f'fill="#0e1f2a" {FONT}>{agent["name"]}</text>')
        for column, (state, _) in enumerate(STATES):
            x = label_w + column * cell + (cell - 96) / 2
            items.append(f'<g transform="translate({x} {top + (cell - 96) / 2}) scale(2)">'
                         f'{character(agent, state)}</g>')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} {height}" '
            f'width="{width}" height="{height}"><title>Estados dos agentes</title>'
            f'{"".join(items)}</svg>\n')


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for agent in AGENTS:
        (OUT / f'{agent["id"]}.svg').write_text(standalone(agent), encoding="utf-8")
        for state, _ in STATES[1:]:
            (OUT / f'{agent["id"]}-{state}.svg').write_text(standalone(agent, state), encoding="utf-8")
    (OUT / "agentes.svg").write_text(lineup(), encoding="utf-8")
    (OUT / "estados.svg").write_text(states_table(), encoding="utf-8")
    print(f"SVGs gerados em {OUT}")


if __name__ == "__main__":
    main()
