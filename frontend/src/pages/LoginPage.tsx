import { useState } from 'react';
import { login } from '../api/auth';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState<string | null>(null);

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    try {
      const result = await login(email, password);
      setMessage(`Вхід виконано, роль: ${result.role}`);
    } catch {
      setMessage('Невірна пошта або пароль');
    }
  }

  return (
    <form onSubmit={handleSubmit} className="mx-auto mt-8 flex max-w-sm flex-col gap-3">
      <h1 className="text-xl font-semibold">Вхід</h1>
      <input className="rounded border p-2" type="email" placeholder="Електронна пошта"
             value={email} onChange={(e) => setEmail(e.target.value)} required />
      <input className="rounded border p-2" type="password" placeholder="Пароль"
             value={password} onChange={(e) => setPassword(e.target.value)} required />
      <button className="rounded bg-blue-700 p-2 text-white" type="submit">Увійти</button>
      {message && <p className="text-sm">{message}</p>}
    </form>
  );
}
