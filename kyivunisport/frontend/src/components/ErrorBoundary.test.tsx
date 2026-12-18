import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import ErrorBoundary from './ErrorBoundary';

function Broken(): never {
  throw new Error('boom');
}

describe('ErrorBoundary', () => {
  it('замість білої сторінки показує зрозуміле повідомлення', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    render(<ErrorBoundary><Broken /></ErrorBoundary>);
    expect(screen.getByText(/Щось пішло не так/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Оновити сторінку' })).toBeInTheDocument();
  });

  it('не заважає, коли помилок немає', () => {
    render(<ErrorBoundary><p>усе гаразд</p></ErrorBoundary>);
    expect(screen.getByText('усе гаразд')).toBeInTheDocument();
  });
});
