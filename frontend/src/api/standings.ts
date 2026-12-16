import { api } from './client';
import type { StandingRow } from '../types';

/** Публічний ендпоінт: гості бачать таблицю без реєстрації (FR-08). */
export async function fetchStandings(tournamentId: number): Promise<StandingRow[]> {
  const { data } = await api.get<StandingRow[]>(`/public/standings/${tournamentId}`);
  return data;
}

/** Повний перерахунок таблиці з усіх затверджених матчів (суддя або організатор). */
export async function recalculateStandings(tournamentId: number): Promise<void> {
  await api.post(`/tournaments/${tournamentId}/standings/recalculate`);
}
