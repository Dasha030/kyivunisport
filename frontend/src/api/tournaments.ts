import { api } from './client';
import type { Tournament } from '../types';

export async function fetchTournaments(): Promise<Tournament[]> {
  const { data } = await api.get<Tournament[]>('/public/tournaments');
  return data;
}
