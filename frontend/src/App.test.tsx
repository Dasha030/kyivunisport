import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import App from './App';

vi.mock('./api/tournaments', () => ({ fetchTournaments: vi.fn().mockResolvedValue([]) }));
vi.mock('./api/standings', () => ({ fetchStandings: vi.fn().mockResolvedValue([]), recalculateStandings: vi.fn() }));
vi.mock('./api/teams', () => ({ fetchApprovedTeams: vi.fn().mockResolvedValue([]) }));
vi.mock('./api/venues', () => ({ fetchVenues: vi.fn().mockResolvedValue([]) }));
vi.mock('./api/matches', () => ({
  fetchMatches: vi.fn().mockResolvedValue([]),
  createMatch: vi.fn(),
  addSet: vi.fn(),
  approveProtocol: vi.fn(),
}));

describe('App', () => {
  it('гість бачить вхід і не бачить вкладку протоколу', () => {
    render(<App />);
    expect(screen.getByRole('button', { name: 'Вхід' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Протокол' })).not.toBeInTheDocument();
  });

  it('суддя бачить вкладку протоколу та кнопку виходу', () => {
    localStorage.setItem('role', 'REFEREE');
    render(<App />);
    expect(screen.getByRole('button', { name: 'Протокол' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Вийти/ })).toBeInTheDocument();
  });

  it('тренер не бачить вкладку протоколу (розмежування ролей)', () => {
    localStorage.setItem('role', 'COACH');
    render(<App />);
    expect(screen.queryByRole('button', { name: 'Протокол' })).not.toBeInTheDocument();
  });
});
