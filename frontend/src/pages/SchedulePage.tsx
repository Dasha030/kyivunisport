import { useEffect, useState } from 'react';
import { fetchMatches } from '../api/matches';
import StatusBadge from '../components/StatusBadge';
import { STAGE_LABELS, formatDateTime, setsScore } from '../matchUtils';
import type { Match, MatchFilters } from '../types';

/** Публічний розклад і результати з фільтрами (FR-09). */
export default function SchedulePage() {
  const [filters, setFilters] = useState<MatchFilters>({});
  const [matches, setMatches] = useState<Match[]>([]);
  const [error, setError] = useState(false);

  useEffect(() => {
    fetchMatches(filters)
      .then((list) => setMatches(list.map((m) => ({ ...m, sets: m.sets ?? [] }))))
      .catch(() => setError(true));
  }, [filters]);

  const update = (patch: Partial<MatchFilters>) => setFilters((prev) => ({ ...prev, ...patch }));

  return (
    <div className="mx-auto max-w-4xl space-y-4 p-4 sm:p-6">
      <h1 className="text-2xl font-semibold">Розклад і результати</h1>

      <div className="card grid grid-cols-1 gap-3 sm:grid-cols-4">
        <div>
          <label className="label" htmlFor="f-univ">Університет</label>
          <input id="f-univ" className="input" placeholder="Університет"
                 onChange={(e) => update({ university: e.target.value })} />
        </div>
        <div>
          <label className="label" htmlFor="f-stage">Стадія</label>
          <select id="f-stage" className="input" onChange={(e) => update({ stage: e.target.value })}>
            <option value="">Усі стадії</option>
            <option value="GROUP">Груповий етап</option>
            <option value="PLAYOFF">Плей-оф</option>
          </select>
        </div>
        <div>
          <label className="label" htmlFor="f-from">Від дати</label>
          <input id="f-from" className="input" type="date" onChange={(e) => update({ from: e.target.value })} />
        </div>
        <div>
          <label className="label" htmlFor="f-to">До дати</label>
          <input id="f-to" className="input" type="date" onChange={(e) => update({ to: e.target.value })} />
        </div>
      </div>

      {error && <p className="text-red-700">Не вдалося завантажити розклад</p>}

      <ul className="space-y-3">
        {matches.map((m) => {
          const score = setsScore(m);
          const played = m.sets.length > 0;
          return (
            <li key={m.id} className="card flex flex-wrap items-center justify-between gap-3">
              <div>
                <p className="font-semibold">{m.homeTeam} — {m.awayTeam}</p>
                <p className="text-sm text-slate-500">
                  {formatDateTime(m.startsAt)} · {m.venue} · {STAGE_LABELS[m.stage] ?? m.stage}
                </p>
                {played && (
                  <p className="mt-1 text-sm text-slate-600">
                    Партії: {m.sets.map((s) => `${s.homePoints}:${s.awayPoints}`).join(', ')}
                  </p>
                )}
              </div>
              <div className="flex items-center gap-3">
                {played && <span className="text-2xl font-bold">{score.home}:{score.away}</span>}
                <StatusBadge status={m.status} />
              </div>
            </li>
          );
        })}
        {matches.length === 0 && !error && (
          <li className="card text-center text-slate-500">Матчів за обраними фільтрами немає</li>
        )}
      </ul>
    </div>
  );
}
