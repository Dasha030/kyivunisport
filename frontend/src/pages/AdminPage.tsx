import { useState } from 'react';
import ApplicationsTab from './admin/ApplicationsTab';
import AuditTab from './admin/AuditTab';
import CorrectionsTab from './admin/CorrectionsTab';
import TournamentsTab from './admin/TournamentsTab';
import UsersTab from './admin/UsersTab';
import VenuesTab from './admin/VenuesTab';

const TABS = [
  { id: 'applications', label: 'Заявки команд' },
  { id: 'tournaments', label: 'Турніри' },
  { id: 'venues', label: 'Зали' },
  { id: 'users', label: 'Користувачі' },
  { id: 'corrections', label: 'Виправлення' },
  { id: 'audit', label: 'Журнал аудиту' },
] as const;

type TabId = (typeof TABS)[number]['id'];

/** Кабінет організатора Універсіади. */
export default function AdminPage() {
  const [tab, setTab] = useState<TabId>('applications');

  return (
    <div className="mx-auto max-w-6xl space-y-4 p-4 sm:p-6">
      <h1 className="text-2xl font-semibold">Адміністрування</h1>
      <div role="tablist" className="flex flex-wrap gap-2">
        {TABS.map((t) => (
          <button key={t.id} role="tab" aria-selected={tab === t.id} onClick={() => setTab(t.id)}
                  className={`rounded-lg px-3 py-1.5 text-sm font-medium transition ${
                    tab === t.id ? 'bg-blue-700 text-white' : 'bg-white text-slate-700 hover:bg-slate-50 border border-slate-200'}`}>
            {t.label}
          </button>
        ))}
      </div>
      {tab === 'applications' && <ApplicationsTab />}
      {tab === 'tournaments' && <TournamentsTab />}
      {tab === 'venues' && <VenuesTab />}
      {tab === 'users' && <UsersTab />}
      {tab === 'corrections' && <CorrectionsTab />}
      {tab === 'audit' && <AuditTab />}
    </div>
  );
}
