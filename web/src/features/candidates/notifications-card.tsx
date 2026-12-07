import { ChevronDownIcon, MailIcon, TriangleAlertIcon } from 'lucide-react';
import { ToneBadge } from '@/components/tone-badge';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import type { Notification } from '@/lib/api-types';
import { formatDateTime } from '@/lib/format';
import { NOTIFICATION_TYPE_LABELS } from '@/lib/labels';

function NotificationItem({ notification }: { notification: Notification }) {
  const failed = Boolean(notification.error);
  return (
    <li>
      <Collapsible className="rounded-xl border">
        <CollapsibleTrigger className="group flex w-full items-start gap-3 rounded-xl p-3 text-left outline-none hover:bg-muted/50 focus-visible:ring-3 focus-visible:ring-ring/50">
          <span className="flex min-w-0 flex-1 flex-col gap-1.5">
            <span className="font-medium text-pretty">
              {notification.subject}
            </span>
            <span className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-muted-foreground">
              <ToneBadge tone={failed ? 'danger' : 'info'}>
                {failed
                  ? 'Falhou'
                  : NOTIFICATION_TYPE_LABELS[notification.type]}
              </ToneBadge>
              <span className="truncate">para {notification.recipient}</span>
              <span className="tabular-nums">
                {formatDateTime(notification.sentAt)}
              </span>
            </span>
          </span>
          <ChevronDownIcon
            aria-hidden
            className="mt-1 size-4 shrink-0 text-muted-foreground transition-transform group-data-panel-open:rotate-180"
          />
        </CollapsibleTrigger>
        <CollapsibleContent className="flex flex-col gap-3 px-3 pb-3">
          {failed && (
            <Alert variant="destructive" className="bg-destructive-soft">
              <TriangleAlertIcon />
              <AlertTitle>O envio falhou</AlertTitle>
              <AlertDescription className="font-mono text-xs break-all">
                {notification.error}
              </AlertDescription>
            </Alert>
          )}
          <p className="text-xs text-muted-foreground">
            Tipo: {NOTIFICATION_TYPE_LABELS[notification.type]}
          </p>
          <div className="max-h-72 overflow-auto rounded-lg bg-muted/60 p-3 text-sm whitespace-pre-wrap">
            {notification.content}
          </div>
        </CollapsibleContent>
      </Collapsible>
    </li>
  );
}

/** Emails the communication agent sent (or tried to) about this candidacy. */
export function NotificationsCard({
  notifications,
}: {
  notifications: Notification[];
}) {
  return (
    <Card className="rounded-2xl">
      <CardHeader>
        <CardTitle className="flex items-center gap-2 font-heading text-base">
          <MailIcon aria-hidden className="size-4 text-muted-foreground" />
          Emails enviados
        </CardTitle>
        <CardDescription>
          {notifications.length > 0
            ? 'Mensagens automáticas do agente de comunicação. Abra uma para ver o conteúdo.'
            : 'Nenhum email enviado até agora.'}
        </CardDescription>
      </CardHeader>
      {notifications.length > 0 && (
        <CardContent>
          <ul className="flex flex-col gap-2">
            {notifications.map((notification) => (
              <NotificationItem
                key={notification.id}
                notification={notification}
              />
            ))}
          </ul>
        </CardContent>
      )}
    </Card>
  );
}
