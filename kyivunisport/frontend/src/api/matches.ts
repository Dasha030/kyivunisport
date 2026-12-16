import { api } from './client';
import type { Match, MatchFilters, NewMatch } from '../types';

/** FR-09: публічний розклад з фільтрами. Порожні фільтри не передаються. */
export async function fetchMatches(filters: MatchFilters): Promise<Match[]> {
  const params = Object.fromEntries(
    Object.entries(filters).filter(([, value]) => value !== undefined && value !== ''),
  );
  const { data } = await api.get<Match[]>('/public/matches', { params });
  return data;
}

/** FR-06: призначити матч (суддя або організатор). */
export async function createMatch(match: NewMatch): Promise<Match> {
  const { data } = await api.post<Match>('/matches', match);
  return data;
}

export async function addSet(matchId: number, homePoints: number, awayPoints: number): Promise<Match> {
  const { data } = await api.post<Match>(`/matches/${matchId}/sets`, { homePoints, awayPoints });
  return data;
}

export async function approveProtocol(matchId: number): Promise<Match> {
  const { data } = await api.post<Match>(`/matches/${matchId}/protocol/approve`);
  return data;
}
