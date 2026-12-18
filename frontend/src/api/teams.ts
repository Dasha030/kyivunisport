import { api } from './client';
import type { Application, NewPlayer, Player, Team } from '../types';

/** Команди із схваленою заявкою: лише їх можна ставити в розклад турніру. */
export async function fetchApprovedTeams(tournamentId: number): Promise<Team[]> {
  const { data } = await api.get<Team[]>(`/public/tournaments/${tournamentId}/teams`);
  return data;
}

export async function fetchTeams(): Promise<Team[]> {
  const { data } = await api.get<Team[]>('/public/teams');
  return data;
}

export async function createTeam(team: { name: string; university: string; coachName: string }): Promise<Team> {
  const { data } = await api.post<Team>('/teams', team);
  return data;
}

export async function fetchPlayers(teamId: number): Promise<Player[]> {
  const { data } = await api.get<Player[]>(`/teams/${teamId}/players`);
  return data;
}

export async function addPlayer(teamId: number, player: NewPlayer): Promise<Player> {
  const { data } = await api.post<Player>(`/teams/${teamId}/players`, player);
  return data;
}

/** Скан студентського квитка й медична довідка (FR-04), формат PDF/JPG/PNG. */
export async function uploadDocuments(playerId: number, studentCard: File | null, medical: File | null): Promise<Player> {
  const form = new FormData();
  if (studentCard) form.append('studentCard', studentCard);
  if (medical) form.append('medicalCertificate', medical);
  const { data } = await api.post<Player>(`/players/${playerId}/documents`, form);
  return data;
}

export async function fetchTeamApplications(teamId: number): Promise<Application[]> {
  const { data } = await api.get<Application[]>(`/applications/by-team/${teamId}`);
  return data;
}

export async function createApplication(teamId: number, tournamentId: number): Promise<Application> {
  const { data } = await api.post<Application>('/applications', { teamId, tournamentId });
  return data;
}

export async function submitApplication(applicationId: number): Promise<Application> {
  const { data } = await api.post<Application>(`/applications/${applicationId}/submit`);
  return data;
}
