import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { AxiosError, type AxiosResponse } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import ProtocolPage from './ProtocolPage';
import { addSet, approveProtocol, createMatch, fetchMatches } from '../api/matches';
import { recalculateStandings } from '../api/standings';
import type { Match } from '../types';

vi.mock('../api/matches', () => ({
  fetchMatches: vi.fn(),
  createMatch: vi.fn(),
  addSet: vi.fn(),
  approveProtocol: vi.fn(),
}));
vi.mock('../api/tournaments', () => ({
  fetchTournaments: vi.fn().mockResolvedValue([
    { id: 1, name: 'Студентська Універсіада Києва 2026', sport: 'Волейбол', startDate: '2026-12-01', endDate: '2026-12-31' },
  ]),
}));
vi.mock('../api/teams', () => ({
  fetchApprovedTeams: vi.fn().mockResolvedValue([
    { id: 10, name: 'Київський політехнік', university: 'КПІ', coachName: null },
    { id: 11, name: 'Авіатор', university: 'НАУ', coachName: null },
  ]),
}));
vi.mock('../api/venues', () => ({
  fetchVenues: vi.fn().mockResolvedValue([{ id: 5, name: 'Спорткомплекс КПІ', address: 'Київ' }]),
}));
vi.mock('../api/standings', () => ({
  recalculateStandings: vi.fn(),
}));

function match(overrides: Partial<Match> = {}): Match {
  return {
    id: 7, tournamentId: 1, stage: 'GROUP', homeTeam: 'Київський політехнік', awayTeam: 'Авіатор',
    venue: 'Спорткомплекс КПІ', startsAt: '2026-12-18T17:00:00', status: 'SCHEDULED', sets: [], ...overrides,
  };
}

describe('ProtocolPage (суддівський стіл)', () => {
  beforeEach(() => {
    vi.mocked(fetchMatches).mockReset().mockResolvedValue([match()]);
    vi.mocked(createMatch).mockReset();
    vi.mocked(addSet).mockReset();
    vi.mocked(approveProtocol).mockReset();
    vi.mocked(recalculateStandings).mockReset();
  });

  async function openMatch() {
    render(<ProtocolPage />);
    fireEvent.click(await screen.findByRole('button', { name: /Київський політехнік — Авіатор/ }));
  }

  it('створює матч у розкладі (FR-06)', async () => {
    vi.mocked(createMatch).mockResolvedValue(match({ id: 8 }));
    render(<ProtocolPage />);
    await screen.findByRole('button', { name: /Київський політехнік — Авіатор/ });

    fireEvent.change(screen.getByLabelText('Господарі'), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText('Гості'), { target: { value: '11' } });
    fireEvent.change(screen.getByLabelText('Зал'), { target: { value: '5' } });
    fireEvent.change(screen.getByLabelText('Початок'), { target: { value: '2026-12-20T18:00' } });
    fireEvent.click(screen.getByRole('button', { name: 'Додати матч у розклад' }));

    await waitFor(() => expect(createMatch).toHaveBeenCalledWith({
      tournamentId: 1, stage: 'GROUP', homeTeamId: 10, awayTeamId: 11, venueId: 5, startsAt: '2026-12-20T18:00',
    }));
    expect(await screen.findByText(/додано в розклад/)).toBeInTheDocument();
  });

  it('не дозволяє поставити команду проти самої себе', async () => {
    render(<ProtocolPage />);
    await screen.findByRole('button', { name: /Київський політехнік — Авіатор/ });
    fireEvent.change(screen.getByLabelText('Господарі'), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText('Гості'), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText('Зал'), { target: { value: '5' } });
    fireEvent.change(screen.getByLabelText('Початок'), { target: { value: '2026-12-20T18:00' } });
    expect(screen.getByRole('button', { name: 'Додати матч у розклад' })).toBeDisabled();
  });

  it('додає партію до вибраного матчу (FR-07)', async () => {
    vi.mocked(addSet).mockResolvedValue(match());
    await openMatch();
    fireEvent.change(document.querySelector('#p-home') as HTMLInputElement, { target: { value: '25' } });
    fireEvent.change(document.querySelector('#p-away') as HTMLInputElement, { target: { value: '20' } });
    fireEvent.click(screen.getByRole('button', { name: 'Додати партію' }));
    await waitFor(() => expect(addSet).toHaveBeenCalledWith(7, 25, 20));
    expect(await screen.findByText('Партію додано')).toBeInTheDocument();
  });

  it('затвердження доступне лише після трьох партій', async () => {
    vi.mocked(fetchMatches).mockResolvedValue([match({
      status: 'PROTOCOL_DRAFT',
      sets: [{ setNo: 1, homePoints: 25, awayPoints: 20 }, { setNo: 2, homePoints: 25, awayPoints: 22 }],
    })]);
    await openMatch();
    expect(screen.getByRole('button', { name: 'Затвердити протокол' })).toBeDisabled();
  });

  it('показує повідомлення сервера, якщо операцію відхилено (CON-03)', async () => {
    vi.mocked(fetchMatches).mockResolvedValue([match({
      status: 'PROTOCOL_DRAFT',
      sets: [1, 2, 3].map((n) => ({ setNo: n, homePoints: 25, awayPoints: 10 })),
    })]);
    vi.mocked(approveProtocol).mockRejectedValue(new AxiosError('conflict', 'ERR', undefined, undefined, {
      status: 409, data: { message: 'Протокол уже затверджено' },
    } as AxiosResponse));
    await openMatch();
    fireEvent.click(screen.getByRole('button', { name: 'Затвердити протокол' }));
    expect(await screen.findByText('Протокол уже затверджено')).toBeInTheDocument();
  });

  it('затверджений матч заблокований для змін', async () => {
    vi.mocked(fetchMatches).mockResolvedValue([match({
      status: 'LOCKED',
      sets: [1, 2, 3].map((n) => ({ setNo: n, homePoints: 25, awayPoints: 10 })),
    })]);
    await openMatch();
    expect(screen.queryByRole('button', { name: 'Додати партію' })).not.toBeInTheDocument();
    expect(screen.getByText(/заблоковано/)).toBeInTheDocument();
  });

  it('перераховує таблицю', async () => {
    vi.mocked(recalculateStandings).mockResolvedValue();
    render(<ProtocolPage />);
    await screen.findByRole('button', { name: /Київський політехнік — Авіатор/ });
    fireEvent.click(screen.getByRole('button', { name: 'Перерахувати таблицю' }));
    await waitFor(() => expect(recalculateStandings).toHaveBeenCalledWith(1));
    expect(await screen.findByText(/Таблицю перераховано/)).toBeInTheDocument();
  });
});
