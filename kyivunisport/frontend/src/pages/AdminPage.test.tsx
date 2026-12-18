import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { AxiosError, type AxiosResponse } from 'axios';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import AdminPage from './AdminPage';
import {
  approveApplication, confirmMedical, correctProtocol, createTournament, createUser, createVenue,
  fetchApplications, fetchAudit, returnApplication,
} from '../api/admin';
import { fetchMatches } from '../api/matches';
import { fetchPlayers } from '../api/teams';

vi.mock('../api/admin', () => ({
  createTournament: vi.fn(), createVenue: vi.fn(), createUser: vi.fn(), fetchApplications: vi.fn(),
  approveApplication: vi.fn(), returnApplication: vi.fn(), confirmMedical: vi.fn(), correctProtocol: vi.fn(),
  fetchAudit: vi.fn(),
}));
vi.mock('../api/tournaments', () => ({
  fetchTournaments: vi.fn().mockResolvedValue([
    { id: 1, name: 'Студентська Універсіада Києва 2026', sport: 'Волейбол', startDate: '2026-12-01', endDate: '2026-12-31' },
  ]),
}));
vi.mock('../api/venues', () => ({
  fetchVenues: vi.fn().mockResolvedValue([{ id: 5, name: 'Спорткомплекс КПІ', address: 'Київ' }]),
}));
vi.mock('../api/matches', () => ({ fetchMatches: vi.fn() }));
vi.mock('../api/teams', () => ({ fetchPlayers: vi.fn() }));

const submittedApp = { id: 3, teamId: 10, teamName: 'Авіатор', tournamentId: 1, status: 'SUBMITTED' as const, moderatorComment: null };

describe('AdminPage', () => {
  beforeEach(() => {
    vi.mocked(fetchApplications).mockReset().mockResolvedValue([submittedApp]);
    vi.mocked(fetchPlayers).mockReset().mockResolvedValue([
      { id: 1, fullName: 'Іваненко Іван', faculty: 'ФІОТ', studentCardNo: 'КВ-1', shirtNumber: 7, playingPosition: null,
        hasStudentCardScan: true, hasMedicalCertificate: true, medicalCleared: false },
    ]);
  });

  it('показує заявки й дозволяє підтвердити допуск та схвалити заявку (FR-05)', async () => {
    vi.mocked(confirmMedical).mockResolvedValue({
      id: 1, fullName: 'Іваненко Іван', faculty: 'ФІОТ', studentCardNo: 'КВ-1', shirtNumber: 7, playingPosition: null,
      hasStudentCardScan: true, hasMedicalCertificate: true, medicalCleared: true,
    });
    vi.mocked(approveApplication).mockResolvedValue({ ...submittedApp, status: 'APPROVED' });
    render(<AdminPage />);
    fireEvent.click(await screen.findByRole('button', { name: /Авіатор/ }));
    fireEvent.click(await screen.findByRole('button', { name: 'Підтвердити' }));
    await waitFor(() => expect(confirmMedical).toHaveBeenCalledWith(1));
    fireEvent.click(screen.getByRole('button', { name: 'Схвалити заявку' }));
    expect(await screen.findByText(/команду допущено до турніру/)).toBeInTheDocument();
    expect(approveApplication).toHaveBeenCalledWith(3);
  });

  it('повертає заявку лише з коментарем', async () => {
    vi.mocked(returnApplication).mockResolvedValue({ ...submittedApp, status: 'RETURNED', moderatorComment: 'Немає довідок' });
    render(<AdminPage />);
    fireEvent.click(await screen.findByRole('button', { name: /Авіатор/ }));
    const returnButton = await screen.findByRole('button', { name: 'Повернути' });
    expect(returnButton).toBeDisabled();
    fireEvent.change(screen.getByPlaceholderText('Коментар для доопрацювання'), { target: { value: 'Немає довідок' } });
    fireEvent.click(returnButton);
    await waitFor(() => expect(returnApplication).toHaveBeenCalledWith(3, 'Немає довідок'));
  });

  it('створює турнір', async () => {
    vi.mocked(createTournament).mockResolvedValue({ id: 2, name: 'Кубок', sport: 'Волейбол', startDate: '2027-01-01', endDate: '2027-01-31' });
    render(<AdminPage />);
    fireEvent.click(screen.getByRole('tab', { name: 'Турніри' }));
    fireEvent.change(await screen.findByLabelText('Назва'), { target: { value: 'Кубок' } });
    fireEvent.change(screen.getByLabelText('Початок'), { target: { value: '2027-01-01' } });
    fireEvent.change(screen.getByLabelText('Завершення'), { target: { value: '2027-01-31' } });
    fireEvent.click(screen.getByRole('button', { name: 'Створити турнір' }));
    await waitFor(() => expect(createTournament).toHaveBeenCalledWith({
      name: 'Кубок', sport: 'Волейбол', startDate: '2027-01-01', endDate: '2027-01-31',
    }));
    expect(await screen.findByText(/Турнір «Кубок» створено/)).toBeInTheDocument();
  });

  it('показує повідомлення сервера при помилці створення турніру', async () => {
    vi.mocked(createTournament).mockRejectedValue(new AxiosError('x', 'ERR', undefined, undefined, {
      status: 422, data: { message: 'Дата завершення раніше за дату початку' },
    } as AxiosResponse));
    render(<AdminPage />);
    fireEvent.click(screen.getByRole('tab', { name: 'Турніри' }));
    fireEvent.change(await screen.findByLabelText('Назва'), { target: { value: 'Кубок' } });
    fireEvent.change(screen.getByLabelText('Початок'), { target: { value: '2027-02-01' } });
    fireEvent.change(screen.getByLabelText('Завершення'), { target: { value: '2027-01-01' } });
    fireEvent.click(screen.getByRole('button', { name: 'Створити турнір' }));
    expect(await screen.findByText('Дата завершення раніше за дату початку')).toBeInTheDocument();
  });

  it('додає зал і створює користувача', async () => {
    vi.mocked(createVenue).mockResolvedValue({ id: 6, name: 'Зал НАУ', address: 'Київ' });
    vi.mocked(createUser).mockResolvedValue({ id: 9, email: 'ref@test.local', role: 'REFEREE' });
    render(<AdminPage />);
    fireEvent.click(screen.getByRole('tab', { name: 'Зали' }));
    fireEvent.change(await screen.findByLabelText('Назва'), { target: { value: 'Зал НАУ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Додати зал' }));
    await waitFor(() => expect(createVenue).toHaveBeenCalledWith({ name: 'Зал НАУ', address: '' }));

    fireEvent.click(screen.getByRole('tab', { name: 'Користувачі' }));
    fireEvent.change(await screen.findByLabelText('Електронна пошта'), { target: { value: 'ref@test.local' } });
    fireEvent.change(screen.getByLabelText('Пароль'), { target: { value: 'password123' } });
    fireEvent.click(screen.getByRole('button', { name: 'Створити користувача' }));
    await waitFor(() => expect(createUser).toHaveBeenCalledWith({ email: 'ref@test.local', password: 'password123', role: 'REFEREE' }));
  });

  it('виправляє затверджений протокол із причиною (CON-03)', async () => {
    vi.mocked(fetchMatches).mockResolvedValue([{
      id: 7, tournamentId: 1, stage: 'GROUP', homeTeam: 'Київський політехнік', awayTeam: 'КНУ-Волей',
      venue: 'Спорткомплекс КПІ', startsAt: '2026-12-14T15:00:00', status: 'LOCKED',
      sets: [{ setNo: 1, homePoints: 25, awayPoints: 20 }],
    }]);
    vi.mocked(correctProtocol).mockResolvedValue({} as never);
    render(<AdminPage />);
    fireEvent.click(screen.getByRole('tab', { name: 'Виправлення' }));
    fireEvent.click(await screen.findByRole('button', { name: /Київський політехнік — КНУ-Волей/ }));
    for (let i = 1; i <= 3; i += 1) {
      fireEvent.change(screen.getByLabelText(`Господарі, партія ${i}`), { target: { value: '10' } });
      fireEvent.change(screen.getByLabelText(`Гості, партія ${i}`), { target: { value: '25' } });
    }
    fireEvent.change(screen.getByPlaceholderText(/Причина виправлення/), { target: { value: 'Помилка секретаря' } });
    fireEvent.click(screen.getByRole('button', { name: 'Виправити протокол' }));
    await waitFor(() => expect(correctProtocol).toHaveBeenCalledWith(7, 'Помилка секретаря', [
      { homePoints: 10, awayPoints: 25 }, { homePoints: 10, awayPoints: 25 }, { homePoints: 10, awayPoints: 25 },
    ]));
    expect(await screen.findByText(/запис додано в журнал аудиту/)).toBeInTheDocument();
  });

  it('показує журнал аудиту', async () => {
    vi.mocked(fetchAudit).mockResolvedValue([{
      id: 1, actor: 'admin@kyivunisport.local', action: 'PROTOCOL_CORRECTED', entityType: 'Match', entityId: 7,
      details: 'Помилка секретаря | було: 25:20 | стало: 20:25', createdAt: '2026-12-16T20:00:00Z',
    }]);
    render(<AdminPage />);
    fireEvent.click(screen.getByRole('tab', { name: 'Журнал аудиту' }));
    expect(await screen.findByText('PROTOCOL_CORRECTED')).toBeInTheDocument();
    expect(screen.getByText(/Помилка секретаря/)).toBeInTheDocument();
  });
});
