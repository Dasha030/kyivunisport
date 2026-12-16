import { useState } from 'react';
import { currentRole, logout } from './api/auth';
import LoginPage from './pages/LoginPage';
import ProtocolPage from './pages/ProtocolPage';
import SchedulePage from './pages/SchedulePage';
import StandingsPage from './pages/StandingsPage';

type Page = 'standings' | 'schedule' | 'protocol' | 'login';

export default function App() {
  const [page, setPage] = useState<Page>('standings');
  const [role, setRole] = useState(currentRole());

  function handleLogout() {
    logout();
    setRole(null);
    setPage('standings');
  }

  const tab = (id: Page, label: string) => (
    <button
      onClick={() => setPage(id)}
      aria-current={page === id ? 'page' : undefined}
      className={`rounded-lg px-3 py-1.5 text-sm transition ${
        page === id ? 'bg-white/20 font-semibold' : 'hover:bg-white/10'}`}>
      {label}
    </button>
  );

  return (
    <div className="min-h-screen">
      <header className="bg-blue-900 text-white shadow">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-2 px-4 py-3">
          <span className="mr-4 text-lg font-bold tracking-tight">KyivUniSport</span>
          <nav className="flex flex-wrap gap-1">
            {tab('standings', 'Таблиця')}
            {tab('schedule', 'Розклад')}
            {role === 'REFEREE' && tab('protocol', 'Протокол')}
          </nav>
          <div className="ml-auto">
            {role ? (
              <button className="rounded-lg px-3 py-1.5 text-sm hover:bg-white/10" onClick={handleLogout}>
                Вийти ({role})
              </button>
            ) : (
              <button className="rounded-lg px-3 py-1.5 text-sm hover:bg-white/10" onClick={() => setPage('login')}>
                Вхід
              </button>
            )}
          </div>
        </div>
      </header>
      <main>
        {page === 'standings' && <StandingsPage />}
        {page === 'schedule' && <SchedulePage />}
        {page === 'protocol' && <ProtocolPage />}
        {page === 'login' && (
          <LoginPage onLoggedIn={() => { setRole(currentRole()); setPage('standings'); }} />
        )}
      </main>
    </div>
  );
}
