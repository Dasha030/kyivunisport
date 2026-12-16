import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import LoginPage from './LoginPage';
import { login } from '../api/auth';

vi.mock('../api/auth', () => ({
  login: vi.fn(),
}));

const mocked = vi.mocked(login);

function fillAndSubmit() {
  fireEvent.change(screen.getByPlaceholderText('Електронна пошта'), { target: { value: 'ref@test.local' } });
  fireEvent.change(screen.getByPlaceholderText('Пароль'), { target: { value: 'password123' } });
  fireEvent.click(screen.getByRole('button', { name: 'Увійти' }));
}

describe('LoginPage', () => {
  beforeEach(() => {
    mocked.mockReset();
  });

  it('після успішного входу повідомляє застосунок (FR-01)', async () => {
    mocked.mockResolvedValue({ token: 'tok', role: 'REFEREE' });
    const onLoggedIn = vi.fn();
    render(<LoginPage onLoggedIn={onLoggedIn} />);
    fillAndSubmit();
    await waitFor(() => expect(onLoggedIn).toHaveBeenCalledTimes(1));
    expect(mocked).toHaveBeenCalledWith('ref@test.local', 'password123');
    expect(await screen.findByText('Вхід виконано, роль: REFEREE')).toBeInTheDocument();
  });

  it('показує повідомлення про невірні дані', async () => {
    mocked.mockRejectedValue(new Error('401'));
    const onLoggedIn = vi.fn();
    render(<LoginPage onLoggedIn={onLoggedIn} />);
    fillAndSubmit();
    expect(await screen.findByText('Невірна пошта або пароль')).toBeInTheDocument();
    expect(onLoggedIn).not.toHaveBeenCalled();
  });
});
