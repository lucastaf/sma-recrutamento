import type { ReactNode } from 'react';
import { ToggleGroup, ToggleGroupItem } from '@/components/ui/toggle-group';
import { cn } from '@/lib/utils';
import { ActivePill } from './motion';

interface SegmentedProps<T extends string> {
  value: T;
  onChange: (value: T) => void;
  options: readonly { value: T; label: ReactNode }[];
  /** Shared by the sliding pill; unique per control on the page. */
  layoutId: string;
  'aria-label': string;
  className?: string;
}

/** Single-choice control whose selection slides from item to item. */
export function Segmented<T extends string>({
  value,
  onChange,
  options,
  layoutId,
  className,
  ...props
}: SegmentedProps<T>) {
  return (
    <ToggleGroup
      size="sm"
      value={[value]}
      onValueChange={(next) => {
        const chosen = next[0];
        if (chosen) onChange(chosen as T);
      }}
      aria-label={props['aria-label']}
      className={cn('rounded-full bg-muted p-0.5', className)}
    >
      {options.map((option) => (
        <ToggleGroupItem
          key={option.value}
          value={option.value}
          className="relative isolate rounded-full px-3 text-muted-foreground transition-colors hover:bg-transparent hover:text-foreground aria-pressed:bg-transparent aria-pressed:text-foreground data-[state=on]:bg-transparent"
        >
          {value === option.value && <ActivePill layoutId={layoutId} />}
          {option.label}
        </ToggleGroupItem>
      ))}
    </ToggleGroup>
  );
}
