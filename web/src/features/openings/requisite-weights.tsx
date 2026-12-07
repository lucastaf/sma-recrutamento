import type { Requisite } from '@/lib/api-types';

/** Requisites ordered by weight, each with its share of the total as a bar. */
export function RequisiteWeights({ requisites }: { requisites: Requisite[] }) {
  const total = requisites.reduce((acc, r) => acc + r.weight, 0);
  const sorted = [...requisites].sort((a, b) => b.weight - a.weight);
  return (
    <ul className="flex flex-col gap-3.5">
      {sorted.map((requisite) => {
        const share = total > 0 ? (requisite.weight / total) * 100 : 0;
        return (
          <li key={requisite.id} className="flex flex-col gap-1.5">
            <div className="flex items-baseline justify-between gap-4">
              <span className="min-w-0 text-sm font-medium break-words">
                {requisite.text}
              </span>
              <span className="shrink-0 text-xs text-muted-foreground tabular-nums">
                peso {requisite.weight}
                <span className="ml-2 inline-block w-9 text-right font-medium text-foreground">
                  {Math.round(share)}%
                </span>
                <span className="sr-only"> do score textual</span>
              </span>
            </div>
            <div
              aria-hidden
              className="h-1.5 overflow-hidden rounded-full bg-muted"
            >
              <div
                className="h-full rounded-full bg-primary/80"
                style={{ width: `${share}%` }}
              />
            </div>
          </li>
        );
      })}
      <li className="flex justify-between border-t pt-3 text-xs text-muted-foreground">
        <span>Soma dos pesos</span>
        <span className="tabular-nums">{total}</span>
      </li>
    </ul>
  );
}
