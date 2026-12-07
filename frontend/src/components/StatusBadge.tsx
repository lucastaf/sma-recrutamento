import type { StatusCandidatura, StatusProposta } from '../api/types'
import { STATUS_CANDIDATURA, STATUS_PROPOSTA } from '../lib/labels'
import { Badge } from './Badge'

export function StatusBadge({ status }: { status: StatusCandidatura }) {
  const { label, tone } = STATUS_CANDIDATURA[status]
  return <Badge tone={tone}>{label}</Badge>
}

export function PropostaBadge({ status }: { status: StatusProposta }) {
  const { label, tone } = STATUS_PROPOSTA[status]
  return <Badge tone={tone}>{label}</Badge>
}
