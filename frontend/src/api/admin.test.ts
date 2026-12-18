import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  approveApplication, confirmMedical, correctProtocol, createTournament, createUser, createVenue,
  fetchApplications, fetchAudit, returnApplication,
} from './admin';
import { api } from './client';
import {
  addPlayer, createApplication, createTeam, fetchPlayers, fetchTeamApplications, fetchTeams,
  submitApplication, uploadDocuments,
} from './teams';

describe('api організатора й тренера', () => {
  beforeEach(() => { vi.restoreAllMocks(); });

  it('адміністративні запити йдуть на правильні шляхи', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [] });
    await createTournament({ name: 'К', sport: 'В', startDate: '2027-01-01', endDate: '2027-01-02' });
    await createVenue({ name: 'З', address: 'А' });
    await createUser({ email: 'a@b.c', password: 'password123', role: 'REFEREE' });
    await approveApplication(1);
    await returnApplication(1, 'коментар');
    await confirmMedical(5);
    await correctProtocol(7, 'причина', [{ homePoints: 1, awayPoints: 25 }]);
    await fetchApplications();
    await fetchAudit();
    expect(post).toHaveBeenCalledWith('/applications/1/return', { comment: 'коментар' });
    expect(post).toHaveBeenCalledWith('/players/5/medical-clearance');
    expect(post).toHaveBeenCalledWith('/matches/7/protocol/correct', { reason: 'причина', sets: [{ homePoints: 1, awayPoints: 25 }] });
    expect(get).toHaveBeenCalledWith('/audit');
    expect(get).toHaveBeenCalledWith('/applications');
  });

  it('запити тренера йдуть на правильні шляхи', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    const get = vi.spyOn(api, 'get').mockResolvedValue({ data: [] });
    await fetchTeams();
    await createTeam({ name: 'А', university: 'Н', coachName: 'Т' });
    await fetchPlayers(10);
    await addPlayer(10, { fullName: 'І', faculty: '', studentCardNo: '1', shirtNumber: 7, playingPosition: '' });
    await fetchTeamApplications(10);
    await createApplication(10, 1);
    await submitApplication(4);
    expect(get).toHaveBeenCalledWith('/applications/by-team/10');
    expect(post).toHaveBeenCalledWith('/applications', { teamId: 10, tournamentId: 1 });
    expect(post).toHaveBeenCalledWith('/applications/4/submit');
  });

  it('документи гравця надсилаються як multipart', async () => {
    const post = vi.spyOn(api, 'post').mockResolvedValue({ data: {} });
    const file = new File(['x'], 'dovidka.pdf', { type: 'application/pdf' });
    await uploadDocuments(5, null, file);
    const [path, body] = post.mock.calls[0];
    expect(path).toBe('/players/5/documents');
    expect(body).toBeInstanceOf(FormData);
    expect((body as FormData).get('medicalCertificate')).toBeInstanceOf(File);
    expect((body as FormData).get('studentCard')).toBeNull();
  });
});
