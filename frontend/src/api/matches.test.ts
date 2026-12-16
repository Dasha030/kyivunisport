import { beforeEach, describe, expect, it, vi } from 'vitest';
import { api } from './client';
import { addSet, approveProtocol, createMatch, fetchMatches } from './matches';

describe('matches api', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('не передає порожні фільтри в запит (FR-09)', async () => {
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [] });
    await fetchMatches({ university: 'КПІ', stage: '', from: undefined });
    expect(get).toHaveBeenCalledWith('/public/matches', { params: { university: 'КПІ' } });
  });

  it('надсилає партію на правильний ендпоінт (FR-07)', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    await addSet(7, 25, 20);
    expect(post).toHaveBeenCalledWith('/matches/7/sets', { homePoints: 25, awayPoints: 20 });
  });

  it('затверджує протокол', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    await approveProtocol(7);
    expect(post).toHaveBeenCalledWith('/matches/7/protocol/approve');
  });

  it('створює матч у розкладі (FR-06)', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    const payload = { tournamentId: 1, stage: 'GROUP', homeTeamId: 2, awayTeamId: 3, venueId: 4, startsAt: '2026-12-20T18:00' };
    await createMatch(payload);
    expect(post).toHaveBeenCalledWith('/matches', payload);
  });
});
