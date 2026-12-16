import { beforeEach, describe, expect, it, vi } from 'vitest';
import { api } from './client';
import { currentRole, login, logout } from './auth';

describe('auth api', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('зберігає токен і роль після входу', async () => {
    vi.spyOn(api, 'post').mockResolvedValue({ data: { token: 'tok', role: 'COACH' } });
    const result = await login('coach@test.local', 'password123');
    expect(result.role).toBe('COACH');
    expect(localStorage.getItem('token')).toBe('tok');
    expect(currentRole()).toBe('COACH');
  });

  it('очищає сховище під час виходу', () => {
    localStorage.setItem('token', 'tok');
    localStorage.setItem('role', 'ADMIN');
    logout();
    expect(localStorage.getItem('token')).toBeNull();
    expect(currentRole()).toBeNull();
  });
});
