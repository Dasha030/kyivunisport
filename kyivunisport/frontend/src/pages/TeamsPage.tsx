import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/errors';
import {
  addPlayer, createApplication, createTeam, fetchPlayers, fetchTeamApplications, fetchTeams,
  submitApplication, uploadDocuments,
} from '../api/teams';
import { fetchTournaments } from '../api/tournaments';
import ApplicationBadge from '../components/ApplicationBadge';
import Field from '../components/Field';
import Notice, { type NoticeState } from '../components/Notice';
import type { Application, Player, Team, Tournament } from '../types';

const mark = (value: boolean) => (value ? '✓' : '—');

/** Кабінет тренера (і організатора «замість тренера»): команда, гравці, документи, заявка на турнір (FR-03, FR-04). */
export default function TeamsPage() {
  const [teams, setTeams] = useState<Team[]>([]);
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [teamId, setTeamId] = useState<number | null>(null);
  const [players, setPlayers] = useState<Player[]>([]);
  const [applications, setApplications] = useState<Application[]>([]);
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const [teamName, setTeamName] = useState('');
  const [university, setUniversity] = useState('');
  const [coach, setCoach] = useState('');

  const [fullName, setFullName] = useState('');
  const [cardNo, setCardNo] = useState('');
  const [shirt, setShirt] = useState('');
  const [faculty, setFaculty] = useState('');
  const [position, setPosition] = useState('');

  const [docPlayerId, setDocPlayerId] = useState('');
  const [studentCard, setStudentCard] = useState<File | null>(null);
  const [medical, setMedical] = useState<File | null>(null);
  const [applyTournament, setApplyTournament] = useState('');

  const fail = (e: unknown) => setNotice({ kind: 'error', text: errorMessage(e) });
  const ok = (text: string) => setNotice({ kind: 'success', text });

  const loadTeams = useCallback(() => fetchTeams().then(setTeams).catch(fail), []);
  const loadTeam = useCallback(async (id: number) => {
    const [p, a] = await Promise.all([fetchPlayers(id), fetchTeamApplications(id)]);
    setPlayers(p);
    setApplications(a);
  }, []);

  useEffect(() => {
    loadTeams();
    fetchTournaments().then(setTournaments).catch(fail);
  }, [loadTeams]);

  useEffect(() => {
    if (teamId !== null) loadTeam(teamId).catch(fail);
  }, [teamId, loadTeam]);

  async function handleCreateTeam() {
    try {
      const team = await createTeam({ name: teamName, university, coachName: coach });
      await loadTeams();
      setTeamId(team.id);
      setTeamName(''); setUniversity(''); setCoach('');
      ok(`Команду «${team.name}» створено`);
    } catch (e) { fail(e); }
  }

  async function handleAddPlayer() {
    if (teamId === null) return;
    try {
      await addPlayer(teamId, { fullName, studentCardNo: cardNo, shirtNumber: Number(shirt), faculty, playingPosition: position });
      await loadTeam(teamId);
      setFullName(''); setCardNo(''); setShirt(''); setFaculty(''); setPosition('');
      ok('Гравця додано до складу');
    } catch (e) { fail(e); }
  }

  async function handleUpload() {
    if (teamId === null || docPlayerId === '') return;
    try {
      await uploadDocuments(Number(docPlayerId), studentCard, medical);
      await loadTeam(teamId);
      setStudentCard(null); setMedical(null);
      ok('Документи завантажено');
    } catch (e) { fail(e); }
  }

  async function handleApply() {
    if (teamId === null || applyTournament === '') return;
    try {
      await createApplication(teamId, Number(applyTournament));
      await loadTeam(teamId);
      ok('Заявку створено. Тепер подайте її на розгляд.');
    } catch (e) { fail(e); }
  }

  async function handleSubmit(app: Application) {
    if (teamId === null) return;
    try {
      await submitApplication(app.id);
      await loadTeam(teamId);
      ok('Заявку подано на розгляд мандатної комісії');
    } catch (e) { fail(e); }
  }

  const tournamentName = (id: number) => tournaments.find((t) => t.id === id)?.name ?? `Турнір № ${id}`;

  return (
    <div className="mx-auto max-w-6xl space-y-4 p-4 sm:p-6">
      <h1 className="text-2xl font-semibold">Команди й заявки</h1>
      <Notice notice={notice} />

      <div className="grid gap-4 lg:grid-cols-2">
        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Команда</h2>
          <Field label="Оберіть команду" htmlFor="team-select">
            <select id="team-select" className="input" value={teamId ?? ''} onChange={(e) => setTeamId(e.target.value ? Number(e.target.value) : null)}>
              <option value="">— оберіть —</option>
              {teams.map((t) => <option key={t.id} value={t.id}>{t.name} ({t.university})</option>)}
            </select>
          </Field>
          <details className="rounded-lg border border-slate-200 p-3">
            <summary className="cursor-pointer text-sm font-medium">Створити нову команду</summary>
            <div className="mt-3 space-y-3">
              <Field label="Назва збірної" htmlFor="nt-name"><input id="nt-name" className="input" value={teamName} onChange={(e) => setTeamName(e.target.value)} /></Field>
              <Field label="Університет" htmlFor="nt-univ"><input id="nt-univ" className="input" value={university} onChange={(e) => setUniversity(e.target.value)} /></Field>
              <Field label="ПІБ тренера" htmlFor="nt-coach"><input id="nt-coach" className="input" value={coach} onChange={(e) => setCoach(e.target.value)} /></Field>
              <button className="btn-primary w-full" disabled={!teamName || !university} onClick={handleCreateTeam}>Створити команду</button>
            </div>
          </details>
        </section>

        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Заявки на турніри</h2>
          {teamId === null ? <p className="text-sm text-slate-500">Спершу оберіть команду.</p> : (
            <>
              <ul className="space-y-2">
                {applications.map((a) => (
                  <li key={a.id} className="rounded-lg border border-slate-200 p-3">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-medium">{tournamentName(a.tournamentId)}</span>
                      <ApplicationBadge status={a.status} />
                    </div>
                    {a.moderatorComment && <p className="mt-1 text-sm text-red-700">Коментар комісії: {a.moderatorComment}</p>}
                    {(a.status === 'DRAFT' || a.status === 'RETURNED') && (
                      <button className="btn-primary mt-2" onClick={() => handleSubmit(a)}>Подати на розгляд</button>
                    )}
                  </li>
                ))}
                {applications.length === 0 && <li className="text-sm text-slate-500">Заявок ще немає</li>}
              </ul>
              <div className="flex gap-2">
                <select className="input" aria-label="Турнір для заявки" value={applyTournament} onChange={(e) => setApplyTournament(e.target.value)}>
                  <option value="">— турнір —</option>
                  {tournaments.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
                </select>
                <button className="btn-secondary whitespace-nowrap" disabled={applyTournament === ''} onClick={handleApply}>Створити заявку</button>
              </div>
              <p className="text-xs text-slate-500">До подання потрібно від 8 до 16 гравців.</p>
            </>
          )}
        </section>
      </div>

      {teamId !== null && (
        <div className="grid gap-4 lg:grid-cols-5">
          <section className="card lg:col-span-3">
            <h2 className="mb-3 text-lg font-semibold">Склад ({players.length})</h2>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead className="text-left text-xs uppercase text-slate-500">
                  <tr><th className="py-1">№</th><th>ПІБ</th><th>Амплуа</th><th title="Скан квитка">Квиток</th><th>Довідка</th><th>Допуск</th></tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {players.map((p) => (
                    <tr key={p.id}>
                      <td className="py-1.5">{p.shirtNumber}</td><td>{p.fullName}</td><td>{p.playingPosition ?? '—'}</td>
                      <td>{mark(p.hasStudentCardScan)}</td><td>{mark(p.hasMedicalCertificate)}</td><td>{mark(p.medicalCleared)}</td>
                    </tr>
                  ))}
                  {players.length === 0 && <tr><td colSpan={6} className="py-3 text-slate-500">Гравців ще немає</td></tr>}
                </tbody>
              </table>
            </div>
          </section>

          <div className="space-y-4 lg:col-span-2">
            <section className="card space-y-3">
              <h2 className="text-lg font-semibold">Новий гравець</h2>
              <Field label="ПІБ" htmlFor="p-name"><input id="p-name" className="input" value={fullName} onChange={(e) => setFullName(e.target.value)} /></Field>
              <div className="grid grid-cols-2 gap-3">
                <Field label="№ студентського" htmlFor="p-card"><input id="p-card" className="input" value={cardNo} onChange={(e) => setCardNo(e.target.value)} /></Field>
                <Field label="Ігровий номер" htmlFor="p-shirt"><input id="p-shirt" className="input" inputMode="numeric" value={shirt} onChange={(e) => setShirt(e.target.value)} /></Field>
                <Field label="Факультет" htmlFor="p-fac"><input id="p-fac" className="input" value={faculty} onChange={(e) => setFaculty(e.target.value)} /></Field>
                <Field label="Амплуа" htmlFor="p-pos"><input id="p-pos" className="input" value={position} onChange={(e) => setPosition(e.target.value)} /></Field>
              </div>
              <button className="btn-primary w-full" disabled={!fullName || !cardNo || !shirt} onClick={handleAddPlayer}>Додати гравця</button>
            </section>

            <section className="card space-y-3">
              <h2 className="text-lg font-semibold">Документи гравця</h2>
              <Field label="Гравець" htmlFor="d-player">
                <select id="d-player" className="input" value={docPlayerId} onChange={(e) => setDocPlayerId(e.target.value)}>
                  <option value="">— оберіть —</option>
                  {players.map((p) => <option key={p.id} value={p.id}>{p.shirtNumber}. {p.fullName}</option>)}
                </select>
              </Field>
              <Field label="Скан студентського квитка" htmlFor="d-card"><input id="d-card" type="file" accept=".pdf,.jpg,.jpeg,.png" className="input" onChange={(e) => setStudentCard(e.target.files?.[0] ?? null)} /></Field>
              <Field label="Медична довідка" htmlFor="d-med"><input id="d-med" type="file" accept=".pdf,.jpg,.jpeg,.png" className="input" onChange={(e) => setMedical(e.target.files?.[0] ?? null)} /></Field>
              <button className="btn-secondary w-full" disabled={docPlayerId === '' || (!studentCard && !medical)} onClick={handleUpload}>Завантажити</button>
            </section>
          </div>
        </div>
      )}
    </div>
  );
}
