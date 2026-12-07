import { motion } from 'motion/react';
import { clampScore, formatScore } from '@/lib/format';
import { cn } from '@/lib/utils';
import { EASE_OUT } from './motion';

type BarTone = 'primary' | 'success' | 'warning' | 'muted';

const FILL: Record<BarTone, string> = {
  primary: 'bg-primary',
  success: 'bg-success',
  warning: 'bg-warning',
  muted: 'bg-muted-foreground/50',
};

interface ScoreBarProps {
  /** 0–100. */
  value: number;
  label: string;
  tone?: BarTone;
  size?: 'sm' | 'lg';
  /** Draws the opening's minimum score as an amber line across the track. */
  threshold?: number;
  className?: string;
}

/**
 * A 0–100 score as a bar, optionally marking the minimum score that decides the interview.
 * The bar is decorative; screen readers get the same numbers as text.
 */
export function ScoreBar({
  value,
  label,
  tone = 'primary',
  size = 'sm',
  threshold,
  className,
}: ScoreBarProps) {
  const width = clampScore(value);
  const description =
    threshold === undefined
      ? `${label}: ${formatScore(value)} de 100`
      : `${label}: ${formatScore(value)} de 100, mínimo ${threshold}`;
  return (
    <div className={cn('relative w-full', className)}>
      <span className="sr-only">{description}</span>
      <div
        aria-hidden
        className={cn(
          'relative w-full overflow-hidden rounded-full bg-muted',
          size === 'lg' ? 'h-3' : 'h-2',
        )}
      >
        <motion.div
          className={cn('h-full rounded-full', FILL[tone])}
          initial={{ width: 0 }}
          animate={{ width: `${width}%` }}
          transition={{ duration: 0.7, ease: EASE_OUT }}
        />
      </div>
      {threshold !== undefined && (
        <span
          aria-hidden
          className="absolute -inset-y-1 w-0.5 -translate-x-1/2 rounded-full bg-signal"
          style={{ left: `${clampScore(threshold)}%` }}
        />
      )}
    </div>
  );
}
