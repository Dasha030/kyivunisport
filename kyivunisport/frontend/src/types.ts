export type Role = 'ADMIN' | 'COACH' | 'REFEREE' | 'PLAYER';

export interface LoginResponse {
  token: string;
  role: Role;
}

export interface Tournament {
  id: number;
  name: string;
  sport: string;
  startDate: string;
  endDate: string;
}

export interface Team {
  id: number;
  name: string;
  university: string;
  coachName: string | null;
}

export interface Venue {
  id: number;
  name: string;
  address: string | null;
}

export interface StandingRow {
  teamId: number;
  teamName: string;
  played: number;
  wins: number;
  losses: number;
  setsWon: number;
  setsLost: number;
  points: number;
}

export type MatchStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'PROTOCOL_DRAFT' | 'LOCKED' | 'CORRECTED';

export interface SetScore {
  setNo: number;
  homePoints: number;
  awayPoints: number;
}

export interface Match {
  id: number;
  tournamentId: number;
  stage: string;
  homeTeam: string;
  awayTeam: string;
  venue: string;
  startsAt: string;
  status: MatchStatus;
  sets: SetScore[];
}

export interface MatchFilters {
  tournamentId?: number;
  stage?: string;
  university?: string;
  from?: string;
  to?: string;
}

export interface NewMatch {
  tournamentId: number;
  stage: string;
  homeTeamId: number;
  awayTeamId: number;
  venueId: number;
  startsAt: string;
}

export type ApplicationStatus = 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'RETURNED';

export interface Application {
  id: number;
  teamId: number;
  teamName: string;
  tournamentId: number;
  status: ApplicationStatus;
  moderatorComment: string | null;
}

export interface Player {
  id: number;
  fullName: string;
  faculty: string | null;
  studentCardNo: string;
  shirtNumber: number;
  playingPosition: string | null;
  hasStudentCardScan: boolean;
  hasMedicalCertificate: boolean;
  medicalCleared: boolean;
}

export interface NewPlayer {
  fullName: string;
  faculty: string;
  studentCardNo: string;
  shirtNumber: number;
  playingPosition: string;
}

export interface AuditEntry {
  id: number;
  actor: string;
  action: string;
  entityType: string | null;
  entityId: number | null;
  details: string | null;
  createdAt: string;
}

export interface UserAccount {
  id: number;
  email: string;
  role: Role;
}
