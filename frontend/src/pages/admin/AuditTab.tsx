import { useEffect, useState } from 'react';
import { fetchAudit } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import Notice, { type NoticeState } from '../../components/Notice';
import type { AuditEntry } from '../../types';

export default function AuditTab() {
  const [entries, setEntries] = useState<AuditEntry[]>([]);
  const [notice, setNotice] = useState<NoticeState | null>(null);

  useEffect(() => {
    fetchAudit().then(setEntries).catch((e) => setNotice({ kind: 'error', text: errorMessage(e) }));
  }, []);

  return (
    <section className="card space-y-3">
      <h2 className="text-lg font-semibold">Журнал аудиту виправлень (CON-03)</h2>
      <Notice notice={notice} />
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="text-left text-xs uppercase text-slate-500">
            <tr><th className="py-1">Час</th><th>Хто</th><th>Дія</th><th>Об'єкт</th><th>Деталі</th></tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {entries.map((e) => (
              <tr key={e.id} className="align-top">
                <td className="py-2 whitespace-nowrap">{new Date(e.createdAt).toLocaleString('uk-UA')}</td>
                <td>{e.actor}</td>
                <td>{e.action}</td>
                <td>{e.entityType} {e.entityId}</td>
                <td className="text-slate-600">{e.details}</td>
              </tr>
            ))}
            {entries.length === 0 && <tr><td colSpan={5} className="py-3 text-slate-500">Виправлень ще не було</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
