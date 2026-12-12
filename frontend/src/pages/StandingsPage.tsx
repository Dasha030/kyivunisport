import { useEffect, useState } from 'react';
import { fetchStandings } from '../api/standings';
import type { StandingRow } from '../types';

/** Публічна турнірна таблиця. TODO (Спринт 2): вибір турніру/групи, назви команд замість teamId. */
export default function StandingsPage({ tournamentId = 1 }: { tournamentId?: number }) {
  const [rows, setRows] = useState<StandingRow[]>([]);
  const [error, setError] = useState(false);

  useEffect(() => {
    fetchStandings(tournamentId).then(setRows).catch(() => setError(true));
  }, [tournamentId]);

  if (error) return <p className="p-4">Не вдалося завантажити таблицю</p>;

  return (
    <div className="overflow-x-auto p-4">
      <h1 className="mb-3 text-xl font-semibold">Турнірна таблиця</h1>
      <table className="min-w-full text-left text-sm">
        <thead>
          <tr><th className="p-2">Команда</th><th>І</th><th>В</th><th>П</th><th>Сети</th><th>Очки</th></tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.teamId} className="border-t">
              <td className="p-2">#{r.teamId}</td><td>{r.played}</td><td>{r.wins}</td><td>{r.losses}</td>
              <td>{r.setsWon}:{r.setsLost}</td><td className="font-semibold">{r.points}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
