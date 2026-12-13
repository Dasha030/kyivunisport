import { useEffect, useState } from 'react';
import { fetchMatches } from '../api/matches';
import type { Match, MatchFilters } from '../types';

/** Публічний розклад і результати з фільтрами (FR-09). */
export default function SchedulePage() {
  const [filters, setFilters] = useState<MatchFilters>({});
  const [matches, setMatches] = useState<Match[]>([]);
  const [error, setError] = useState(false);

  useEffect(() => {
    fetchMatches(filters).then(setMatches).catch(() => setError(true));
  }, [filters]);

  const update = (patch: Partial<MatchFilters>) => setFilters((prev) => ({ ...prev, ...patch }));

  return (
    <div className="p-4">
      <h1 className="mb-3 text-xl font-semibold">Розклад матчів</h1>
      <div className="mb-3 grid grid-cols-1 gap-2 sm:grid-cols-4">
        <input className="rounded border p-2" placeholder="Університет"
               onChange={(e) => update({ university: e.target.value })} />
        <select className="rounded border p-2" onChange={(e) => update({ stage: e.target.value })}>
          <option value="">Усі стадії</option>
          <option value="GROUP">Груповий етап</option>
          <option value="PLAYOFF">Плей-оф</option>
        </select>
        <input className="rounded border p-2" type="date" onChange={(e) => update({ from: e.target.value })} />
        <input className="rounded border p-2" type="date" onChange={(e) => update({ to: e.target.value })} />
      </div>
      {error && <p>Не вдалося завантажити розклад</p>}
      <ul className="divide-y">
        {matches.map((m) => (
          <li key={m.id} className="py-2">
            <strong>{m.homeTeam} — {m.awayTeam}</strong>
            <div className="text-sm text-slate-600">
              {new Date(m.startsAt).toLocaleString('uk-UA')} · {m.venue} · {m.stage} · {m.status}
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
