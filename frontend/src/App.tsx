import { useState } from 'react';
import LoginPage from './pages/LoginPage';
import StandingsPage from './pages/StandingsPage';

type Page = 'standings' | 'login';

export default function App() {
  const [page, setPage] = useState<Page>('standings');
  return (
    <>
      <header className="flex items-center gap-4 bg-blue-900 p-3 text-white">
        <strong>KyivUniSport</strong>
        <button onClick={() => setPage('standings')}>Таблиця</button>
        <button onClick={() => setPage('login')}>Вхід</button>
      </header>
      <main>{page === 'standings' ? <StandingsPage /> : <LoginPage />}</main>
    </>
  );
}
