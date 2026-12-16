import { beforeEach, describe, expect, it, vi } from 'vitest';
import { api } from './client';
import { fetchStandings, recalculateStandings } from './standings';
import { fetchApprovedTeams } from './teams';
import { fetchVenues } from './venues';
import { fetchTournaments } from './tournaments';

describe('публічні запити для гостей', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('таблиця запитується з публічного ендпоінта (FR-08)', async () => {
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [{ teamId: 1 }] });
    const rows = await fetchStandings(3);
    expect(get).toHaveBeenCalledWith('/public/standings/3');
    expect(rows).toHaveLength(1);
  });

  it('список турнірів запитується з публічного ендпоінта (FR-02)', async () => {
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [] });
    await fetchTournaments();
    expect(get).toHaveBeenCalledWith('/public/tournaments');
  });

  it('команди турніру й зали запитуються з публічних ендпоінтів', async () => {
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [] });
    await fetchApprovedTeams(4);
    await fetchVenues();
    expect(get).toHaveBeenCalledWith('/public/tournaments/4/teams');
    expect(get).toHaveBeenCalledWith('/public/venues');
  });

  it('перерахунок таблиці викликає службовий ендпоінт', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: null });
    await recalculateStandings(4);
    expect(post).toHaveBeenCalledWith('/tournaments/4/standings/recalculate');
  });
});
