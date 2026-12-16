import type { Match, MatchStatus } from './types';

export const STATUS_LABELS: Record<MatchStatus, string> = {
  SCHEDULED: 'Заплановано',
  IN_PROGRESS: 'Триває',
  PROTOCOL_DRAFT: 'Протокол заповнюється',
  LOCKED: 'Затверджено',
  CORRECTED: 'Виправлено',
};

export const STAGE_LABELS: Record<string, string> = {
  GROUP: 'Груповий етап',
  PLAYOFF: 'Плей-оф',
};

export const STATUS_STYLES: Record<MatchStatus, string> = {
  SCHEDULED: 'bg-slate-100 text-slate-700',
  IN_PROGRESS: 'bg-amber-100 text-amber-800',
  PROTOCOL_DRAFT: 'bg-amber-100 text-amber-800',
  LOCKED: 'bg-green-100 text-green-800',
  CORRECTED: 'bg-blue-100 text-blue-800',
};

/** Рахунок матчу за виграними партіями, наприклад «3:1». */
export function setsScore(match: Pick<Match, 'sets'>): { home: number; away: number } {
  let home = 0;
  let away = 0;
  for (const s of match.sets) {
    if (s.homePoints > s.awayPoints) home += 1;
    else if (s.awayPoints > s.homePoints) away += 1;
  }
  return { home, away };
}

export function formatDateTime(iso: string): string {
  return new Date(iso).toLocaleString('uk-UA', { dateStyle: 'medium', timeStyle: 'short' });
}
