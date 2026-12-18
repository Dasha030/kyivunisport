import { useState } from 'react';
import { createUser } from '../../api/admin';
import { errorMessage } from '../../api/errors';
import Field from '../../components/Field';
import Notice, { type NoticeState } from '../../components/Notice';
import type { Role } from '../../types';

const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Організатор', COACH: 'Тренер / представник команди', REFEREE: 'Суддя-секретар', PLAYER: 'Гравець',
};

export default function UsersTab() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('REFEREE');
  const [notice, setNotice] = useState<NoticeState | null>(null);

  async function handleCreate() {
    try {
      const created = await createUser({ email, password, role });
      setNotice({ kind: 'success', text: `Користувача ${created.email} створено (${ROLE_LABELS[created.role]})` });
      setEmail('');
      setPassword('');
    } catch (e) {
      setNotice({ kind: 'error', text: errorMessage(e) });
    }
  }

  return (
    <section className="card mx-auto max-w-lg space-y-3">
      <h2 className="text-lg font-semibold">Новий користувач</h2>
      <p className="text-sm text-slate-500">Пароль — щонайменше 8 символів. Передайте його користувачеві окремо.</p>
      <Notice notice={notice} />
      <Field label="Електронна пошта" htmlFor="u-email"><input id="u-email" type="email" className="input" value={email} onChange={(e) => setEmail(e.target.value)} /></Field>
      <Field label="Пароль" htmlFor="u-password"><input id="u-password" type="password" className="input" value={password} onChange={(e) => setPassword(e.target.value)} /></Field>
      <Field label="Роль" htmlFor="u-role">
        <select id="u-role" className="input" value={role} onChange={(e) => setRole(e.target.value as Role)}>
          {(Object.keys(ROLE_LABELS) as Role[]).map((r) => <option key={r} value={r}>{ROLE_LABELS[r]}</option>)}
        </select>
      </Field>
      <button className="btn-primary w-full" disabled={!email || password.length < 8} onClick={handleCreate}>Створити користувача</button>
    </section>
  );
}
