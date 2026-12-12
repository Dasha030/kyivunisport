export type Role = 'ADMIN' | 'COACH' | 'REFEREE' | 'PLAYER';

export interface LoginResponse {
  token: string;
  role: Role;
}

export interface StandingRow {
  teamId: number;
  played: number;
  wins: number;
  losses: number;
  setsWon: number;
  setsLost: number;
  points: number;
}
