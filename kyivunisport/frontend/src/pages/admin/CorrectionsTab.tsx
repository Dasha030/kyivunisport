import { useEffect, useMemo, useState } from 'react';
import { correctProtocol } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import { fetchMatches } from '../../api/matches';
import { fetchTournaments } from '../../api/tournaments';
import Notice, { type NoticeState } from '../../components/Notice';
import { formatDateTime } from '../../matchUtils';
import type { Match, Tournament } from '../../types';

interface Row { home: string; away: string }
const emptyRows = (): Row[] => [{ home: '', away: '' }, { home: '', away: '' }, { home: '', away: '' }];

/** CON-03: єдиний спосіб змінити затверджений протокол; причина записується в журнал аудиту. */
export default function CorrectionsTab() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [tournamentId, setTournamentId] = useState<number | null>(null);
  const [matches, setMatches] = useState<Match[]>([]);
  const [matchId, setMatchId] = useState<number | null>(null);
  const [rows, setRows] = useState<Row[]>(emptyRows());
  const [reason, setReason] = useState('');
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const fail = (e: unknown) => setNotice({ kind: 'error', text: errorMessage(e) });

  useEffect(() => {
    fetchTournaments().then((list) => { setTournaments(list); if (list.length) setTournamentId(list[0].id); }).catch(fail);
  }, []);

  const load = (id: number) => fetchMatches({ tournamentId: id }).then((list) => setMatches(list.filter((m) => m.status === 'LOCKED'))).catch(fail);
  useEffect(() => { if (tournamentId !== null) load(tournamentId); }, [tournamentId]);

  const selected = useMemo(() => matches.find((m) => m.id === matchId) ?? null, [matches, matchId]);
  const complete = rows.every((r) => r.home !== '' && r.away !== '');

  async function handleCorrect() {
    if (!selected || tournamentId === null) return;
    try {
      await correctProtocol(selected.id, reason, rows.map((r) => ({ homePoints: Number(r.home), awayPoints: Number(r.away) })));
      setNotice({ kind: 'success', text: 'Протокол виправлено, таблицю перераховано, запис додано в журнал аудиту' });
      setReason('');
      setRows(emptyRows());
      setMatchId(null);
      await load(tournamentId);
    } catch (e) {
      fail(e);
    }
  }

  const setRow = (i: number, patch: Partial<Row>) => setRows((list) => list.map((r, idx) => (idx === i ? { ...r, ...patch } : r)));

  return (
    <div className="space-y-4">
      <Notice notice={notice} />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Затверджені матчі</h2>
          <select className="input" aria-label="Турнір" value={tournamentId ?? ''} onChange={(e) => setTournamentId(Number(e.target.value))}>
            {tournaments.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
          <ul className="space-y-2">
            {matches.map((m) => (
              <li key={m.id}>
                <button onClick={() => setMatchId(m.id)}
                        className={`w-full rounded-lg border p-3 text-left hover:bg-slate-50 ${m.id === matchId ? 'border-blue-600 bg-blue-50' : 'border-slate-200'}`}>
                  <span className="block font-medium">{m.homeTeam} — {m.awayTeam}</span>
                  <span className="text-sm text-slate-500">{formatDateTime(m.startsAt)} · {m.sets.map((s) => `${s.homePoints}:${s.awayPoints}`).join(', ')}</span>
                </button>
              </li>
            ))}
            {matches.length === 0 && <li className="text-sm text-slate-500">Затверджених матчів немає</li>}
          </ul>
        </section>

        <section className="card space-y-3">
          <h2 className="text-lg font-semibold">Виправлення рахунку</h2>
          {!selected ? <p className="text-sm text-slate-500">Оберіть матч зі списку.</p> : (
            <>
              <p className="text-sm">{selected.homeTeam} — {selected.awayTeam}. Введіть правильний рахунок по партіях.</p>
              {rows.map((r, i) => (
                <div key={i} className="flex items-center gap-2">
                  <span className="w-16 text-sm text-slate-500">Партія {i + 1}</span>
                  <input className="input" aria-label={`Господарі, партія ${i + 1}`} inputMode="numeric" value={r.home} onChange={(e) => setRow(i, { home: e.target.value })} />
                  <input className="input" aria-label={`Гості, партія ${i + 1}`} inputMode="numeric" value={r.away} onChange={(e) => setRow(i, { away: e.target.value })} />
                </div>
              ))}
              <div className="flex gap-2">
                {rows.length < 5 && <button className="btn-secondary" onClick={() => setRows((l) => [...l, { home: '', away: '' }])}>Додати партію</button>}
                {rows.length > 3 && <button className="btn-secondary" onClick={() => setRows((l) => l.slice(0, -1))}>Прибрати партію</button>}
              </div>
              <textarea className="input" rows={2} placeholder="Причина виправлення (обов'язково)" value={reason} onChange={(e) => setReason(e.target.value)} />
              <button className="btn-primary w-full" disabled={!complete || !reason.trim()} onClick={handleCorrect}>Виправити протокол</button>
            </>
          )}
        </section>
      </div>
    </div>
  );
}
