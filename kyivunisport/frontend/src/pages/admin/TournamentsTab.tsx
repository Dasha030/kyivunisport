import { useCallback, useEffect, useState } from 'react';
import { createTournament } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import { fetchTournaments } from '../../api/tournaments';
import Field from '../../components/Field';
import Notice, { type NoticeState } from '../../components/Notice';
import type { Tournament } from '../../types';

export default function TournamentsTab() {
  const [list, setList] = useState<Tournament[]>([]);
  const [name, setName] = useState('');
  const [sport, setSport] = useState('Волейбол');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const reload = useCallback(() => fetchTournaments().then(setList).catch((e) => setNotice({ kind: 'error', text: errorMessage(e) })), []);
  useEffect(() => { reload(); }, [reload]);

  async function handleCreate() {
    try {
      const created = await createTournament({ name, sport, startDate, endDate });
      setNotice({ kind: 'success', text: `Турнір «${created.name}» створено` });
      setName('');
      await reload();
    } catch (e) {
      setNotice({ kind: 'error', text: errorMessage(e) });
    }
  }

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <section className="card space-y-3">
        <h2 className="text-lg font-semibold">Новий турнір</h2>
        <Notice notice={notice} />
        <Field label="Назва" htmlFor="t-name"><input id="t-name" className="input" value={name} onChange={(e) => setName(e.target.value)} /></Field>
        <Field label="Вид спорту" htmlFor="t-sport"><input id="t-sport" className="input" value={sport} onChange={(e) => setSport(e.target.value)} /></Field>
        <div className="grid grid-cols-2 gap-3">
          <Field label="Початок" htmlFor="t-start"><input id="t-start" type="date" className="input" value={startDate} onChange={(e) => setStartDate(e.target.value)} /></Field>
          <Field label="Завершення" htmlFor="t-end"><input id="t-end" type="date" className="input" value={endDate} onChange={(e) => setEndDate(e.target.value)} /></Field>
        </div>
        <button className="btn-primary w-full" disabled={!name || !sport || !startDate || !endDate} onClick={handleCreate}>Створити турнір</button>
      </section>
      <section className="card">
        <h2 className="mb-3 text-lg font-semibold">Турніри</h2>
        <ul className="divide-y divide-slate-100">
          {list.map((t) => (
            <li key={t.id} className="py-2">
              <p className="font-medium">{t.name}</p>
              <p className="text-sm text-slate-500">{t.sport} · {t.startDate} — {t.endDate}</p>
            </li>
          ))}
          {list.length === 0 && <li className="text-sm text-slate-500">Турнірів ще немає</li>}
        </ul>
      </section>
    </div>
  );
}
