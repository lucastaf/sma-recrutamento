import { motion, useReducedMotion } from 'motion/react';
import type { ReactNode } from 'react';
import { cn } from '@/lib/utils';
import type { AgentId, AgentState } from './agents';
import { AGENT_BY_ID } from './agents';

/*
 * Each agent is one solid shape with two white pill eyes, drawn on a 48-unit grid.
 * Lupa is round like a lens, Nota is a soft triangle in the amber of the decision,
 * Hora is a tilted tile like a calendar page and Eco is a cloud like a speech bubble.
 * The shape never changes; the eyes carry the state.
 */

type Expression = AgentState | 'idle';

interface Face {
  body: ReactNode;
  /** Eye centers. */
  eyes: [number, number][];
  /** Resting tilt of the eyes, in degrees. */
  tilt: number;
}

const FACES: Record<AgentId, Face> = {
  lupa: {
    body: <circle cx={24} cy={25} r={20} />,
    eyes: [
      [18.5, 22],
      [28, 22],
    ],
    tilt: -8,
  },
  nota: {
    body: (
      <path d="M24 4.5c2.9 0 4.9 2 6.8 5.1l12.4 21.1c3.4 5.8.2 12.3-8.8 13.2-3.4.4-7 .6-10.4.6s-7-.2-10.4-.6C4.6 43 1.4 36.5 4.8 30.7L17.2 9.6C19.1 6.5 21.1 4.5 24 4.5Z" />
    ),
    eyes: [
      [19.5, 30],
      [28.5, 30],
    ],
    tilt: 6,
  },
  hora: {
    body: (
      <rect
        x={6}
        y={7}
        width={36}
        height={36}
        rx={11}
        transform="rotate(-10 24 25)"
      />
    ),
    eyes: [
      [18.5, 24],
      [28.5, 22.4],
    ],
    tilt: -10,
  },
  eco: {
    body: (
      <g>
        <circle cx={15} cy={27} r={10.5} />
        <circle cx={25} cy={17.5} r={11.5} />
        <circle cx={34} cy={27.5} r={10} />
        <circle cx={24} cy={33} r={11} />
      </g>
    ),
    eyes: [
      [19.5, 25],
      [28.5, 25],
    ],
    tilt: 4,
  },
};

const LOOP = { repeat: Number.POSITIVE_INFINITY, ease: 'easeInOut' } as const;

function Eyes({ face, state }: { face: Face; state: Expression }) {
  const reduce = useReducedMotion();

  if (state === 'done') {
    // Happy: the pills curve into little arches.
    return (
      <g fill="none" stroke="white" strokeWidth={3.2} strokeLinecap="round">
        {face.eyes.map(([x, y]) => (
          <path key={x} d={`M${x - 3} ${y + 1.6}q3-4.4 6 0`} />
        ))}
      </g>
    );
  }

  if (state === 'waiting' || state === 'skipped') {
    // Asleep: closed eyes.
    return (
      <g fill="white">
        {face.eyes.map(([x, y]) => (
          <rect key={x} x={x - 3} y={y} width={6} height={2.8} rx={1.4} />
        ))}
      </g>
    );
  }

  if (state === 'failed') {
    // Sad: short pills drooping outward.
    return (
      <g fill="white">
        {face.eyes.map(([x, y], index) => (
          <rect
            key={x}
            x={x - 2.1}
            y={y - 2}
            width={4.2}
            height={5.6}
            rx={2.1}
            transform={`rotate(${index === 0 ? 35 : -35} ${x} ${y})`}
          />
        ))}
      </g>
    );
  }

  // Idle or working: tall pills; while working they look from side to side.
  const scanning = state === 'working' && !reduce;
  return (
    <motion.g
      fill="white"
      animate={scanning ? { x: [-1.6, 1.6, -1.6] } : { x: 0 }}
      transition={scanning ? { duration: 1.4, ...LOOP } : { duration: 0.2 }}
    >
      {face.eyes.map(([x, y]) => (
        <rect
          key={x}
          x={x - 2.2}
          y={y - 4.2}
          width={4.4}
          height={8.4}
          rx={2.2}
          transform={`rotate(${face.tilt} ${x} ${y})`}
        />
      ))}
    </motion.g>
  );
}

const SIZES = {
  xs: 'size-5',
  sm: 'size-7',
  md: 'size-10',
  lg: 'size-14',
  xl: 'size-24',
} as const;

/**
 * An agent's character. `state` changes the eyes: looking around while working, arches when
 * done, drooping on failure, closed while waiting or skipped.
 */
export function AgentAvatar({
  id,
  state = 'idle',
  size = 'md',
  className,
  title,
}: {
  id: AgentId;
  state?: Expression;
  size?: keyof typeof SIZES;
  className?: string;
  /** Accessible name; omit when the agent's name is already written next to it. */
  title?: string;
}) {
  const reduce = useReducedMotion();
  const face = FACES[id];
  const dim = state === 'waiting' || state === 'skipped';
  const bounce = state === 'working' && !reduce;

  return (
    <motion.svg
      viewBox="0 0 48 48"
      role={title ? 'img' : undefined}
      aria-label={title}
      aria-hidden={title ? undefined : true}
      focusable="false"
      className={cn(
        'shrink-0 overflow-visible transition-[opacity,filter] duration-300',
        SIZES[size],
        dim && 'opacity-35 grayscale',
        className,
      )}
      animate={bounce ? { y: [0, -2, 0], scaleY: [1, 0.96, 1] } : { y: 0 }}
      transition={bounce ? { duration: 0.9, ...LOOP } : { duration: 0.2 }}
    >
      <g fill={AGENT_BY_ID[id].color}>{face.body}</g>
      <Eyes face={face} state={state} />
    </motion.svg>
  );
}
