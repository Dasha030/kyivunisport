import { useState } from 'react';
import { addSet, approveProtocol } from '../api/matches';

/** Електронний протокол для судді-секретаря (FR-07): мобільний екран із великими елементами керування. */
export default function ProtocolPage() {
  const [matchId, setMatchId] = useState('');
  const [home, setHome] = useState('');
  const [away, setAway] = useState('');
  const [message, setMessage] = useState<string | null>(null);

  async function run(action: () => Promise<unknown>, success: string) {
    try {
      await action();
      setMessage(success);
    } catch {
      setMessage('Операцію відхилено: перевірте рахунок, права доступу або статус протоколу');
    }
  }

  return (
    <div className="mx-auto mt-4 flex max-w-sm flex-col gap-3 p-4">
      <h1 className="text-xl font-semibold">Протокол матчу</h1>
      <input className="rounded border p-3" inputMode="numeric" placeholder="Номер матчу"
             value={matchId} onChange={(e) => setMatchId(e.target.value)} />
      <div className="flex gap-2">
        <input className="w-1/2 rounded border p-3" inputMode="numeric" placeholder="Господарі"
               value={home} onChange={(e) => setHome(e.target.value)} />
        <input className="w-1/2 rounded border p-3" inputMode="numeric" placeholder="Гості"
               value={away} onChange={(e) => setAway(e.target.value)} />
      </div>
      <button className="rounded bg-blue-700 p-3 text-white"
              onClick={() => run(() => addSet(Number(matchId), Number(home), Number(away)), 'Партію додано')}>
        Додати партію
      </button>
      <button className="rounded bg-green-700 p-3 text-white"
              onClick={() => run(() => approveProtocol(Number(matchId)), 'Протокол затверджено й заблоковано')}>
        Затвердити протокол
      </button>
      {message && <p className="text-sm">{message}</p>}
    </div>
  );
}
