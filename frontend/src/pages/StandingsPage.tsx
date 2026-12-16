import { useEffect, useState } from 'react';
import { fetchStandings } from '../api/standings';
import { fetchTournaments } from '../api/tournaments';
import type { StandingRow, Tournament } from '../types';

/** Публічна турнірна таблиця (FR-08) із вибором турніру та експортом у PDF (FR-10). */
export default function StandingsPage() {
  const [tournaments, setTournaments] = useState<Tournament[]>([]);
  const [tournamentId, setTournamentId] = useState<number | null>(null);
  const [rows, setRows] = useState<StandingRow[]>([]);
  const [error, setError] = useState(false);

  useEffect(() => {
    fetchTournaments()
      .then((list) => {
        setTournaments(list);
        if (list.length > 0) setTournamentId(list[0].id);
      })
      .catch(() => setError(true));
  }, []);

  useEffect(() => {
    if (tournamentId === null) return;
    fetchStandings(tournamentId).then(setRows).catch(() => setError(true));
  }, [tournamentId]);

  if (error) return <p className="p-6">Не вдалося завантажити дані</p>;

  return (
    <div className="mx-auto max-w-4xl space-y-4 p-4 sm:p-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold">Турнірна таблиця</h1>
          <p className="text-sm text-slate-500">Очки: перемога 3:0 або 3:1 — 3, 3:2 — 2, поразка 2:3 — 1, інакше 0</p>
        </div>
        <div className="flex items-center gap-2">
          <select className="input min-w-[16rem]" aria-label="Турнір" value={tournamentId ?? ''}
                  onChange={(e) => setTournamentId(Number(e.target.value))}>
            {tournaments.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
          {tournamentId !== null && (
            <a className="btn-secondary whitespace-nowrap" href={`/api/public/reports/standings/${tournamentId}`}>
              Завантажити PDF
            </a>
          )}
        </div>
      </div>

      <div className="card overflow-x-auto p-0 sm:p-0">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th className="w-12 px-4 py-3 text-left">№</th>
              <th className="px-4 py-3 text-left">Команда</th>
              <th className="px-3 py-3 text-center" title="Зіграно матчів">І</th>
              <th className="px-3 py-3 text-center" title="Перемоги">В</th>
              <th className="px-3 py-3 text-center" title="Поразки">П</th>
              <th className="px-3 py-3 text-center">Сети</th>
              <th className="px-4 py-3 text-center">Очки</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {rows.map((r, index) => (
              <tr key={r.teamId} className="hover:bg-slate-50">
                <td className="px-4 py-3 text-slate-500">{index + 1}</td>
                <td className="px-4 py-3 font-medium">{r.teamName}</td>
                <td className="px-3 py-3 text-center">{r.played}</td>
                <td className="px-3 py-3 text-center">{r.wins}</td>
                <td className="px-3 py-3 text-center">{r.losses}</td>
                <td className="px-3 py-3 text-center">{r.setsWon}:{r.setsLost}</td>
                <td className="px-4 py-3 text-center text-base font-semibold">{r.points}</td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                  Результатів ще немає: таблиця з'явиться після затвердження першого протоколу
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
