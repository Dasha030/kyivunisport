import { api } from './client';
import type { StandingRow } from '../types';

/** Публічний ендпоінт: гості бачать таблицю без реєстрації (FR-09). */
export async function fetchStandings(tournamentId: number): Promise<StandingRow[]> {
  const { data } = await api.get<StandingRow[]>(`/public/standings/${tournamentId}`);
  return data;
}
