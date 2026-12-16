import { useState } from 'react';
import { login } from '../api/auth';

export default function LoginPage({ onLoggedIn }: { onLoggedIn: () => void }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState<string | null>(null);

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    try {
      const result = await login(email, password);
      setMessage(`Вхід виконано, роль: ${result.role}`);
      onLoggedIn();
    } catch {
      setMessage('Невірна пошта або пароль');
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card mx-auto mt-10 flex max-w-sm flex-col gap-4">
      <h1 className="text-xl font-semibold">Вхід</h1>
      <input className="input" type="email" placeholder="Електронна пошта"
             value={email} onChange={(e) => setEmail(e.target.value)} required />
      <input className="input" type="password" placeholder="Пароль"
             value={password} onChange={(e) => setPassword(e.target.value)} required />
      <button className="btn-primary" type="submit">Увійти</button>
      {message && <p className="text-sm text-slate-600">{message}</p>}
    </form>
  );
}
