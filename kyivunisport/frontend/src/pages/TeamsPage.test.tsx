import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import TeamsPage from './TeamsPage';
import {
  addPlayer, createApplication, createTeam, fetchPlayers, fetchTeamApplications, fetchTeams,
  submitApplication, uploadDocuments,
} from '../api/teams';

vi.mock('../api/teams', () => ({
  fetchTeams: vi.fn(), createTeam: vi.fn(), fetchPlayers: vi.fn(), addPlayer: vi.fn(), uploadDocuments: vi.fn(),
  fetchTeamApplications: vi.fn(), createApplication: vi.fn(), submitApplication: vi.fn(),
}));
vi.mock('../api/tournaments', () => ({
  fetchTournaments: vi.fn().mockResolvedValue([
    { id: 1, name: 'Студентська Універсіада Києва 2026', sport: 'Волейбол', startDate: '2026-12-01', endDate: '2026-12-31' },
  ]),
}));

const team = { id: 10, name: 'Авіатор', university: 'НАУ', coachName: 'Тренер' };
const draft = { id: 4, teamId: 10, teamName: 'Авіатор', tournamentId: 1, status: 'DRAFT' as const, moderatorComment: null };

describe('TeamsPage (кабінет тренера)', () => {
  beforeEach(() => {
    vi.mocked(fetchTeams).mockReset().mockResolvedValue([team]);
    vi.mocked(fetchPlayers).mockReset().mockResolvedValue([]);
    vi.mocked(fetchTeamApplications).mockReset().mockResolvedValue([draft]);
    vi.mocked(createTeam).mockReset();
    vi.mocked(addPlayer).mockReset();
    vi.mocked(uploadDocuments).mockReset();
    vi.mocked(createApplication).mockReset();
    vi.mocked(submitApplication).mockReset();
  });

  async function selectTeam() {
    render(<TeamsPage />);
    await screen.findByRole('option', { name: /Авіатор/ });
    fireEvent.change(screen.getByLabelText('Оберіть команду'), { target: { value: '10' } });
    await screen.findByText('Склад (0)');
  }

  it('створює команду (FR-03)', async () => {
    vi.mocked(createTeam).mockResolvedValue({ ...team, id: 11, name: 'Нова' });
    render(<TeamsPage />);
    await screen.findByRole('option', { name: /Авіатор/ });
    fireEvent.change(screen.getByLabelText('Назва збірної'), { target: { value: 'Нова' } });
    fireEvent.change(screen.getByLabelText('Університет'), { target: { value: 'НАУ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Створити команду' }));
    await waitFor(() => expect(createTeam).toHaveBeenCalledWith({ name: 'Нова', university: 'НАУ', coachName: '' }));
  });

  it('додає гравця до складу (FR-04)', async () => {
    vi.mocked(addPlayer).mockResolvedValue({} as never);
    await selectTeam();
    fireEvent.change(screen.getByLabelText('ПІБ'), { target: { value: 'Іваненко Іван' } });
    fireEvent.change(screen.getByLabelText('№ студентського'), { target: { value: 'КВ-1' } });
    fireEvent.change(screen.getByLabelText('Ігровий номер'), { target: { value: '7' } });
    fireEvent.click(screen.getByRole('button', { name: 'Додати гравця' }));
    await waitFor(() => expect(addPlayer).toHaveBeenCalledWith(10, {
      fullName: 'Іваненко Іван', studentCardNo: 'КВ-1', shirtNumber: 7, faculty: '', playingPosition: '',
    }));
    expect(await screen.findByText('Гравця додано до складу')).toBeInTheDocument();
  });

  it('подає чернетку заявки на розгляд', async () => {
    vi.mocked(submitApplication).mockResolvedValue({ ...draft, status: 'SUBMITTED' });
    await selectTeam();
    fireEvent.click(await screen.findByRole('button', { name: 'Подати на розгляд' }));
    await waitFor(() => expect(submitApplication).toHaveBeenCalledWith(4));
    expect(await screen.findByText(/подано на розгляд/)).toBeInTheDocument();
  });

  it('створює заявку на турнір', async () => {
    vi.mocked(createApplication).mockResolvedValue(draft);
    await selectTeam();
    fireEvent.change(screen.getByLabelText('Турнір для заявки'), { target: { value: '1' } });
    fireEvent.click(screen.getByRole('button', { name: 'Створити заявку' }));
    await waitFor(() => expect(createApplication).toHaveBeenCalledWith(10, 1));
  });
});
