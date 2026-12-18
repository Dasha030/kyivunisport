import { useState } from 'react';
import { currentEmail, currentRole, logout } from './api/auth';
import AdminPage from './pages/AdminPage';
import LoginPage from './pages/LoginPage';
import ProtocolPage from './pages/ProtocolPage';
import SchedulePage from './pages/SchedulePage';
import StandingsPage from './pages/StandingsPage';
import TeamsPage from './pages/TeamsPage';

type Page = 'standings' | 'schedule' | 'teams' | 'protocol' | 'admin' | 'login';

const ROLE_NAMES = { ADMIN: 'Організатор', COACH: 'Тренер', REFEREE: 'Суддя', PLAYER: 'Гравець' } as const;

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
    <div className="flex min-h-screen flex-col">
      <header className="bg-blue-900 text-white shadow">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-2 px-4 py-3">
          <span className="mr-4 text-lg font-bold tracking-tight">KyivUniSport</span>
          <nav className="flex flex-wrap gap-1">
            {tab('standings', 'Таблиця')}
            {tab('schedule', 'Розклад')}
            {(role === 'COACH' || role === 'ADMIN') && tab('teams', 'Команди й заявки')}
            {role === 'REFEREE' && tab('protocol', 'Протокол')}
            {role === 'ADMIN' && tab('admin', 'Адміністрування')}
          </nav>
          <div className="ml-auto flex items-center gap-2">
            {role && (
              <span className="hidden text-xs text-blue-100 sm:inline">
                {currentEmail() ?? ''} · {ROLE_NAMES[role]}
              </span>
            )}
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
      <main className="flex-1">
        {page === 'standings' && <StandingsPage />}
        {page === 'schedule' && <SchedulePage />}
        {page === 'teams' && <TeamsPage />}
        {page === 'protocol' && <ProtocolPage />}
        {page === 'admin' && <AdminPage />}
        {page === 'login' && (
          <LoginPage onLoggedIn={() => { setRole(currentRole()); setPage('standings'); }} />
        )}
      </main>
      <footer className="border-t border-slate-200 bg-white py-4 text-center text-xs text-slate-500">
        KyivUniSport · Студентська Універсіада м. Києва · команда «Київський політехнік»
      </footer>
    </div>
  );
}
