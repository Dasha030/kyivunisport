import { useCallback, useEffect, useState } from 'react';
import { approveApplication, confirmMedical, fetchApplications, returnApplication } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import { fetchPlayers } from '../../api/teams';
import ApplicationBadge from '../../components/ApplicationBadge';
import Notice, { type NoticeState } from '../../components/Notice';
import type { Application, Player } from '../../types';

const mark = (value: boolean) => (value ? '✓' : '—');

/** Мандатна комісія (FR-05): перевірка гравців, схвалення або повернення заявки з коментарем. */
export default function ApplicationsTab() {
  const [applications, setApplications] = useState<Application[]>([]);
  const [selected, setSelected] = useState<Application | null>(null);
  const [players, setPlayers] = useState<Player[]>([]);
  const [comment, setComment] = useState('');
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const fail = (e: unknown) => setNotice({ kind: 'error', text: errorMessage(e) });
  const reload = useCallback(() => fetchApplications().then(setApplications).catch(fail), []);
  useEffect(() => { reload(); }, [reload]);

  async function open(app: Application) {
    setSelected(app);
    setComment('');
    try {
      setPlayers(await fetchPlayers(app.teamId));
    } catch (e) {
      fail(e);
    }
  }

  async function handleConfirm(player: Player) {
    try {
      const updated = await confirmMedical(player.id);
      setPlayers((list) => list.map((p) => (p.id === updated.id ? updated : p)));
    } catch (e) {
      fail(e);
    }
  }

  async function decide(action: () => Promise<Application>, text: string) {
    try {
      const updated = await action();
      setSelected(updated);
      setNotice({ kind: 'success', text });
      await reload();
    } catch (e) {
      fail(e);
    }
  }

  return (
    <div className="grid gap-4 lg:grid-cols-5">
      <section className="card lg:col-span-2">
        <h2 className="mb-3 text-lg font-semibold">Заявки команд</h2>
        <ul className="space-y-2">
          {applications.map((a) => (
            <li key={a.id}>
              <button onClick={() => open(a)}
                      className={`flex w-full items-center justify-between gap-2 rounded-lg border p-3 text-left hover:bg-slate-50 ${
                        selected?.id === a.id ? 'border-blue-600 bg-blue-50' : 'border-slate-200'}`}>
                <span>
                  <span className="block font-medium">{a.teamName}</span>
                  <span className="text-xs text-slate-500">Турнір № {a.tournamentId}</span>
                </span>
                <ApplicationBadge status={a.status} />
              </button>
            </li>
          ))}
          {applications.length === 0 && <li className="text-sm text-slate-500">Заявок ще немає</li>}
        </ul>
      </section>

      <section className="card space-y-3 lg:col-span-3">
        <Notice notice={notice} />
        {!selected ? (
          <p className="text-sm text-slate-500">Оберіть заявку зі списку, щоб перевірити склад команди.</p>
        ) : (
          <>
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-lg font-semibold">{selected.teamName}</h2>
              <ApplicationBadge status={selected.status} />
            </div>
            {selected.moderatorComment && <p className="text-sm text-red-700">Коментар комісії: {selected.moderatorComment}</p>}
            <table className="w-full text-sm">
              <thead className="text-left text-xs uppercase text-slate-500">
                <tr><th className="py-1">№</th><th>ПІБ</th><th>Квиток</th><th>Довідка</th><th>Допуск</th></tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {players.map((p) => (
                  <tr key={p.id}>
                    <td className="py-1.5">{p.shirtNumber}</td>
                    <td>{p.fullName}</td>
                    <td>{mark(p.hasStudentCardScan)}</td>
                    <td>{mark(p.hasMedicalCertificate)}</td>
                    <td>
                      {p.medicalCleared ? '✓' : (
                        <button className="btn-secondary px-2 py-1 text-xs" disabled={!p.hasMedicalCertificate}
                                onClick={() => handleConfirm(p)}>Підтвердити</button>
                      )}
                    </td>
                  </tr>
                ))}
                {players.length === 0 && <tr><td colSpan={5} className="py-2 text-slate-500">У команді ще немає гравців</td></tr>}
              </tbody>
            </table>
            {selected.status === 'SUBMITTED' && (
              <div className="space-y-2 border-t border-slate-100 pt-3">
                <button className="btn-success" onClick={() => decide(() => approveApplication(selected.id), 'Заявку схвалено, команду допущено до турніру')}>
                  Схвалити заявку
                </button>
                <div className="flex flex-wrap gap-2">
                  <input className="input flex-1" placeholder="Коментар для доопрацювання" value={comment}
                         onChange={(e) => setComment(e.target.value)} />
                  <button className="btn-secondary" disabled={!comment.trim()}
                          onClick={() => decide(() => returnApplication(selected.id, comment), 'Заявку повернено на доопрацювання')}>
                    Повернути
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  );
}
