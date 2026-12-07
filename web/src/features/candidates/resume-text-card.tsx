import { ChevronDownIcon, FileTextIcon } from 'lucide-react';
import { Card } from '@/components/ui/card';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';

/** Collapsible view of the text PDFBox extracted, the input of every score. */
export function ResumeTextCard({ text }: { text: string | null | undefined }) {
  const hasText = Boolean(text?.trim());
  return (
    <Card className="rounded-2xl py-0">
      <Collapsible>
        <CollapsibleTrigger
          disabled={!hasText}
          className="group flex w-full items-center gap-3 rounded-2xl p-4 text-left outline-none hover:bg-muted/40 focus-visible:ring-3 focus-visible:ring-ring/50 disabled:cursor-default disabled:hover:bg-transparent"
        >
          <FileTextIcon
            aria-hidden
            className="size-4 shrink-0 text-muted-foreground"
          />
          <span className="flex flex-1 flex-col">
            <span className="font-heading text-base font-medium">
              Texto extraído do currículo
            </span>
            <span className="text-xs text-muted-foreground">
              {hasText
                ? `${(text ?? '').length.toLocaleString('pt-BR')} caracteres lidos do PDF`
                : 'Nenhum texto extraído.'}
            </span>
          </span>
          {hasText && (
            <ChevronDownIcon
              aria-hidden
              className="size-4 text-muted-foreground transition-transform group-data-panel-open:rotate-180"
            />
          )}
        </CollapsibleTrigger>
        <CollapsibleContent className="px-4 pb-4">
          <pre className="max-h-[28rem] overflow-auto rounded-lg bg-muted/60 p-4 font-mono text-xs leading-relaxed whitespace-pre-wrap">
            {text}
          </pre>
        </CollapsibleContent>
      </Collapsible>
    </Card>
  );
}
