import { api } from './client';
import type { LoginResponse, Role } from '../types';

export async function login(email: string, password: string): Promise<LoginResponse> {
  const { data } = await api.post<LoginResponse>('/auth/login', { email, password });
  localStorage.setItem('token', data.token);
  localStorage.setItem('role', data.role);
  return data;
}

export function logout(): void {
  localStorage.removeItem('token');
  localStorage.removeItem('role');
}

export function currentRole(): Role | null {
  return localStorage.getItem('role') as Role | null;
}
