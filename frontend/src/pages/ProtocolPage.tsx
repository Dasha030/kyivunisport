import { useCallback, useEffect, useMemo, useState } from 'react';
import { addSet, approveProtocol, createMatch, fetchMatches } from '../api/matches';
import { fetchApprovedTeams } from '../api/teams';
import { fetchTournaments } from '../api/tournaments';
import { fetchVenues } from '../api/venues';
import { recalculateStandings } from '../api/standings';
import { errorMessage } from '../api/errors';
import Notice, { type NoticeState } from '../components/Notice';
import StatusBadge from '../components/StatusBadge';
import { STAGE_LABELS, formatDateTime, setsScore } from '../matchUtils';
import type { Match, Team, Tournament, Venue } from '../types';

/** Робоче місце судді-секретаря: розклад матчів (FR-06), електронний протокол (FR-07), перерахунок таблиці (FR-08). */
export default function ProtocolPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [tournamentId, setTournamentId] = useState<number | null>(null);
  const [teams, setTeams] = useState<Team[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [matches, setMatches] = useState<Match[]>([]);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const [stage, setStage] = useState('GROUP');
  const [homeTeamId, setHomeTeamId] = useState('');
  const [awayTeamId, setAwayTeamId] = useState('');
  const [venueId, setVenueId] = useState('');
  const [startsAt, setStartsAt] = useState('');

  const [homePoints, setHomePoints] = useState('');
  const [awayPoints, setAwayPoints] = useState('');

  const fail = (error: unknown) => setNotice({ kind: 'error', text: errorMessage(error) });

  useEffect(() => {
    fetchTournaments()
      .then((list) => {
        setTournaments(list);
        if (list.length > 0) setTournamentId(list[0].id);
      })
      .catch(fail);
    fetchVenues().then(setVenues).catch(fail);
  }, []);

  const reload = useCallback(async (id: number) => {
    const [matchList, teamList] = await Promise.all([fetchMatches({ tournamentId: id }), fetchApprovedTeams(id)]);
    setMatches(matchList.map((m) => ({ ...m, sets: m.sets ?? [] })));
    setTeams(teamList);
    return matchList;
  }, []);

  useEffect(() => {
    if (tournamentId === null) return;
    setSelectedId(null);
    reload(tournamentId).catch(fail);
  }, [tournamentId, reload]);

  const selected = useMemo(() => matches.find((m) => m.id === selectedId) ?? null, [matches, selectedId]);
  const canCreate = tournamentId !== null && homeTeamId !== '' && awayTeamId !== '' && venueId !== ''
    && startsAt !== '' && homeTeamId !== awayTeamId;

  async function handleCreate() {
    if (tournamentId === null) return;
    try {
      const created = await createMatch({
        tournamentId, stage, homeTeamId: Number(homeTeamId), awayTeamId: Number(awayTeamId),
        venueId: Number(venueId), startsAt,
      });
      await reload(tournamentId);
      setSelectedId(created.id);
      setNotice({ kind: 'success', text: `Матч «${created.homeTeam} — ${created.awayTeam}» додано в розклад` });
    } catch (error) {
      fail(error);
    }
  }

  async function handleAddSet() {
    if (selected === null || tournamentId === null) return;
    try {
      await addSet(selected.id, Number(homePoints), Number(awayPoints));
      await reload(tournamentId);
      setHomePoints('');
      setAwayPoints('');
      setNotice({ kind: 'success', text: 'Партію додано' });
    } catch (error) {
      fail(error);
    }
  }

  async function handleApprove() {
    if (selected === null || tournamentId === null) return;
    try {
      await approveProtocol(selected.id);
      await reload(tournamentId);
      setNotice({ kind: 'success', text: 'Протокол затверджено й заблоковано, таблицю оновлено' });
    } catch (error) {
      fail(error);
    }
  }

  async function handleRecalculate() {
    if (tournamentId === null) return;
    try {
      await recalculateStandings(tournamentId);
      setNotice({ kind: 'success', text: 'Таблицю перераховано з усіх затверджених матчів' });
    } catch (error) {
      fail(error);
    }
  }

  const score = selected ? setsScore(selected) : null;
  const locked = selected?.status === 'LOCKED';

  return (
    <div className="mx-auto max-w-6xl space-y-4 p-4 sm:p-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <h1 className="text-2xl font-semibold">Суддівський стіл</h1>
        <div className="flex flex-wrap items-center gap-2">
          <select className="input min-w-[16rem]" aria-label="Турнір" value={tournamentId ?? ''}
                  onChange={(e) => setTournamentId(Number(e.target.value))}>
            {tournaments.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
          <button className="btn-secondary" onClick={handleRecalculate}>Перерахувати таблицю</button>
        </div>
      </div>

      <Notice notice={notice} />

      <div className="grid gap-4 lg:grid-cols-2">
        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Новий матч</h2>
          {teams.length < 2 && (
            <p className="text-sm text-amber-700">
              У цьому турнірі менше двох команд зі схваленою заявкою: розклад поки неможливий.
            </p>
          )}
          <div>
            <label className="label" htmlFor="m-stage">Стадія</label>
            <select id="m-stage" className="input" value={stage} onChange={(e) => setStage(e.target.value)}>
              <option value="GROUP">Груповий етап</option>
              <option value="PLAYOFF">Плей-оф</option>
            </select>
          </div>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            <div>
              <label className="label" htmlFor="m-home">Господарі</label>
              <select id="m-home" className="input" value={homeTeamId} onChange={(e) => setHomeTeamId(e.target.value)}>
                <option value="">Оберіть команду</option>
                {teams.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
              </select>
            </div>
            <div>
              <label className="label" htmlFor="m-away">Гості</label>
              <select id="m-away" className="input" value={awayTeamId} onChange={(e) => setAwayTeamId(e.target.value)}>
                <option value="">Оберіть команду</option>
                {teams.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
              </select>
            </div>
          </div>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            <div>
              <label className="label" htmlFor="m-venue">Зал</label>
              <select id="m-venue" className="input" value={venueId} onChange={(e) => setVenueId(e.target.value)}>
                <option value="">Оберіть зал</option>
                {venues.map((v) => <option key={v.id} value={v.id}>{v.name}</option>)}
              </select>
            </div>
            <div>
              <label className="label" htmlFor="m-start">Початок</label>
              <input id="m-start" className="input" type="datetime-local" value={startsAt}
                     onChange={(e) => setStartsAt(e.target.value)} />
            </div>
          </div>
          <button className="btn-primary w-full" disabled={!canCreate} onClick={handleCreate}>Додати матч у розклад</button>
        </section>

        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Матчі турніру</h2>
          <ul className="max-h-[22rem] space-y-2 overflow-y-auto">
            {matches.map((m) => {
              const s = setsScore(m);
              return (
                <li key={m.id}>
                  <button
                    onClick={() => setSelectedId(m.id)}
                    className={`w-full rounded-lg border p-3 text-left transition hover:bg-slate-50 ${
                      m.id === selectedId ? 'border-blue-600 bg-blue-50' : 'border-slate-200'}`}>
                    <span className="flex items-center justify-between gap-2">
                      <span className="font-medium">{m.homeTeam} — {m.awayTeam}</span>
                      <StatusBadge status={m.status} />
                    </span>
                    <span className="block text-sm text-slate-500">
                      {formatDateTime(m.startsAt)} · {STAGE_LABELS[m.stage] ?? m.stage}
                      {m.sets.length > 0 && ` · ${s.home}:${s.away}`}
                    </span>
                  </button>
                </li>
              );
            })}
            {matches.length === 0 && <li className="text-sm text-slate-500">Матчів ще немає</li>}
          </ul>
        </section>
      </div>

      {selected && score && (
        <section className="card space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-lg font-semibold">Протокол: {selected.homeTeam} — {selected.awayTeam}</h2>
              <p className="text-sm text-slate-500">{formatDateTime(selected.startsAt)} · {selected.venue}</p>
            </div>
            <div className="flex items-center gap-3">
              <span className="text-3xl font-bold">{score.home}:{score.away}</span>
              <StatusBadge status={selected.status} />
            </div>
          </div>

          <table className="w-full max-w-md text-sm">
            <thead className="text-left text-xs uppercase text-slate-500">
              <tr><th className="py-1">Партія</th><th>{selected.homeTeam}</th><th>{selected.awayTeam}</th></tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {selected.sets.map((s) => (
                <tr key={s.setNo}><td className="py-1.5">{s.setNo}</td><td>{s.homePoints}</td><td>{s.awayPoints}</td></tr>
              ))}
              {selected.sets.length === 0 && (
                <tr><td colSpan={3} className="py-2 text-slate-500">Партій ще не внесено</td></tr>
              )}
            </tbody>
          </table>

          {locked ? (
            <p className="text-sm text-green-800">
              Протокол затверджено й заблоковано. Виправити його може лише організатор.
            </p>
          ) : (
            <div className="flex flex-wrap items-end gap-3">
              <div className="w-28">
                <label className="label" htmlFor="p-home">Господарі</label>
                <input id="p-home" className="input" inputMode="numeric" placeholder="Господарі" value={homePoints}
                       onChange={(e) => setHomePoints(e.target.value)} />
              </div>
              <div className="w-28">
                <label className="label" htmlFor="p-away">Гості</label>
                <input id="p-away" className="input" inputMode="numeric" placeholder="Гості" value={awayPoints}
                       onChange={(e) => setAwayPoints(e.target.value)} />
              </div>
              <button className="btn-primary" disabled={homePoints === '' || awayPoints === ''} onClick={handleAddSet}>
                Додати партію
              </button>
              <button className="btn-success" disabled={selected.sets.length < 3} onClick={handleApprove}>
                Затвердити протокол
              </button>
            </div>
          )}
        </section>
      )}
    </div>
  );
}
