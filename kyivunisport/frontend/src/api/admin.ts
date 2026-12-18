import { api } from './client';
import type { Application, AuditEntry, Match, Player, Role, Tournament, UserAccount, Venue } from '../types';

export async function createTournament(body: {
  name: string; sport: string; startDate: string; endDate: string;
}): Promise<Tournament> {
  const { data } = await api.post<Tournament>('/tournaments', body);
  return data;
}

export async function createVenue(body: { name: string; address: string }): Promise<Venue> {
  const { data } = await api.post<Venue>('/venues', body);
  return data;
}

export async function createUser(body: { email: string; password: string; role: Role }): Promise<UserAccount> {
  const { data } = await api.post<UserAccount>('/users', body);
  return data;
}

export async function fetchApplications(): Promise<Application[]> {
  const { data } = await api.get<Application[]>('/applications');
  return data;
}

export async function approveApplication(id: number): Promise<Application> {
  const { data } = await api.post<Application>(`/applications/${id}/approve`);
  return data;
}

export async function returnApplication(id: number, comment: string): Promise<Application> {
  const { data } = await api.post<Application>(`/applications/${id}/return`, { comment });
  return data;
}

export async function confirmMedical(playerId: number): Promise<Player> {
  const { data } = await api.post<Player>(`/players/${playerId}/medical-clearance`);
  return data;
}

/** CON-03: виправлення затвердженого протоколу, лише організатор. */
export async function correctProtocol(
  matchId: number, reason: string, sets: { homePoints: number; awayPoints: number }[],
): Promise<Match> {
  const { data } = await api.post<Match>(`/matches/${matchId}/protocol/correct`, { reason, sets });
  return data;
}

export async function fetchAudit(): Promise<AuditEntry[]> {
  const { data } = await api.get<AuditEntry[]>('/audit');
  return data;
}
