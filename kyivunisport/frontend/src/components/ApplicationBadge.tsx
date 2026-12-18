import type { ApplicationStatus } from '../types';

const LABELS: Record<ApplicationStatus, string> = {
  DRAFT: 'Чернетка', SUBMITTED: 'На розгляді', APPROVED: 'Схвалено', RETURNED: 'Повернено',
};
const STYLES: Record<ApplicationStatus, string> = {
  DRAFT: 'bg-slate-100 text-slate-700', SUBMITTED: 'bg-amber-100 text-amber-800',
  APPROVED: 'bg-green-100 text-green-800', RETURNED: 'bg-red-100 text-red-800',
};

export default function ApplicationBadge({ status }: { status: ApplicationStatus }) {
  return <span className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-medium ${STYLES[status]}`}>{LABELS[status]}</span>;
}
