import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import SchedulePage from './SchedulePage';
import { fetchMatches } from '../api/matches';

vi.mock('../api/matches', () => ({
  fetchMatches: vi.fn(),
}));

const mocked = vi.mocked(fetchMatches);

describe('SchedulePage', () => {
  beforeEach(() => {
    mocked.mockReset();
    mocked.mockResolvedValue([
      { id: 1, tournamentId: 1, stage: 'GROUP', homeTeam: 'Збірна КПІ', awayTeam: 'Збірна КНУ',
        venue: 'Спорткомплекс КПІ', startsAt: '2027-03-10T10:00:00', status: 'LOCKED',
        sets: [
          { setNo: 1, homePoints: 25, awayPoints: 20 },
          { setNo: 2, homePoints: 25, awayPoints: 22 },
          { setNo: 3, homePoints: 18, awayPoints: 25 },
          { setNo: 4, homePoints: 25, awayPoints: 19 },
        ] },
    ]);
  });

  it('показує матч, підсумковий рахунок і статус', async () => {
    render(<SchedulePage />);
    expect(await screen.findByText('Збірна КПІ — Збірна КНУ')).toBeInTheDocument();
    expect(screen.getByText('3:1')).toBeInTheDocument();
    expect(screen.getByText('Затверджено')).toBeInTheDocument();
    expect(screen.getByText(/25:20, 25:22, 18:25, 25:19/)).toBeInTheDocument();
  });

  it('передає фільтр за університетом у запит (FR-09)', async () => {
    render(<SchedulePage />);
    fireEvent.change(screen.getByPlaceholderText('Університет'), { target: { value: 'КПІ' } });
    await waitFor(() => expect(mocked).toHaveBeenLastCalledWith({ university: 'КПІ' }));
  });

  it('повідомляє про помилку завантаження', async () => {
    mocked.mockReset();
    mocked.mockRejectedValue(new Error('network'));
    render(<SchedulePage />);
    expect(await screen.findByText('Не вдалося завантажити розклад')).toBeInTheDocument();
  });
});
