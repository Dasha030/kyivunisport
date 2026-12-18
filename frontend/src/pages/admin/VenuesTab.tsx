import { useCallback, useEffect, useState } from 'react';
import { createVenue } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import { fetchVenues } from '../../api/venues';
import Field from '../../components/Field';
import Notice, { type NoticeState } from '../../components/Notice';
import type { Venue } from '../../types';

export default function VenuesTab() {
  const [list, setList] = useState<Venue[]>([]);
  const [name, setName] = useState('');
  const [address, setAddress] = useState('');
  const [notice, setNotice] = useState<NoticeState | null>(null);

  const reload = useCallback(() => fetchVenues().then(setList).catch((e) => setNotice({ kind: 'error', text: errorMessage(e) })), []);
  useEffect(() => { reload(); }, [reload]);

  async function handleCreate() {
    try {
      const created = await createVenue({ name, address });
      setNotice({ kind: 'success', text: `Зал «${created.name}» додано в довідник` });
      setName('');
      setAddress('');
      await reload();
    } catch (e) {
      setNotice({ kind: 'error', text: errorMessage(e) });
    }
  }

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <section className="card space-y-3">
        <h2 className="text-lg font-semibold">Новий спортивний зал</h2>
        <Notice notice={notice} />
        <Field label="Назва" htmlFor="v-name"><input id="v-name" className="input" value={name} onChange={(e) => setName(e.target.value)} /></Field>
        <Field label="Адреса" htmlFor="v-address"><input id="v-address" className="input" value={address} onChange={(e) => setAddress(e.target.value)} /></Field>
        <button className="btn-primary w-full" disabled={!name} onClick={handleCreate}>Додати зал</button>
      </section>
      <section className="card">
        <h2 className="mb-3 text-lg font-semibold">Довідник залів</h2>
        <ul className="divide-y divide-slate-100">
          {list.map((v) => (
            <li key={v.id} className="py-2">
              <p className="font-medium">{v.name}</p>
              <p className="text-sm text-slate-500">{v.address ?? 'адресу не вказано'}</p>
            </li>
          ))}
          {list.length === 0 && <li className="text-sm text-slate-500">Залів ще немає</li>}
        </ul>
      </section>
    </div>
  );
}
