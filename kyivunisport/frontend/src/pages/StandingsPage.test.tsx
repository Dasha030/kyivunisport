import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import StandingsPage from './StandingsPage';

vi.mock('../api/tournaments', () => ({
  fetchTournaments: vi.fn().mockResolvedValue([
    { id: 1, name: 'Універсіада 2027', sport: 'Волейбол', startDate: '2027-03-01', endDate: '2027-03-31' },
  ]),
}));
vi.mock('../api/standings', () => ({
  fetchStandings: vi.fn().mockResolvedValue([
    { teamId: 1, teamName: 'Збірна КПІ', played: 1, wins: 1, losses: 0, setsWon: 3, setsLost: 1, points: 3 },
    { teamId: 2, teamName: 'Збірна КНУ', played: 1, wins: 0, losses: 1, setsWon: 1, setsLost: 3, points: 0 },
  ]),
}));

describe('StandingsPage', () => {
  it('показує команди, очки та посилання на PDF (FR-08, FR-10)', async () => {
    render(<StandingsPage />);
    expect(await screen.findByText('Збірна КПІ')).toBeInTheDocument();
    expect(screen.getByText('Збірна КНУ')).toBeInTheDocument();
    expect(screen.getByText('3:1')).toBeInTheDocument();
    const link = await screen.findByRole('link', { name: 'Завантажити PDF' });
    expect(link).toHaveAttribute('href', '/api/public/reports/standings/1');
  });
});
