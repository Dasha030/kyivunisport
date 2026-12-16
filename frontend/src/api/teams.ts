import { api } from './client';
import type { Team } from '../types';

/** Команди із схваленою заявкою: лише їх можна ставити в розклад турніру. */
export async function fetchApprovedTeams(tournamentId: number): Promise<Team[]> {
  const { data } = await api.get<Team[]>(`/public/tournaments/${tournamentId}/teams`);
  return data;
}
