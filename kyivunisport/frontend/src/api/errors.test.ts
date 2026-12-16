import { AxiosError, type AxiosResponse } from 'axios';
import { describe, expect, it } from 'vitest';
import { errorMessage } from './errors';

function axiosError(status: number, data?: unknown): AxiosError {
  return new AxiosError('x', 'ERR', undefined, undefined, { status, data } as AxiosResponse);
}

describe('errorMessage', () => {
  it('віддає текст помилки із сервера', () => {
    expect(errorMessage(axiosError(409, { message: 'Зал зайнятий у цей час' }))).toBe('Зал зайнятий у цей час');
  });

  it('пояснює 403 і 401 без тексту від сервера', () => {
    expect(errorMessage(axiosError(403))).toBe('Недостатньо прав для цієї дії');
    expect(errorMessage(axiosError(401))).toBe('Потрібно увійти в систему');
  });

  it('використовує запасний текст для невідомих помилок', () => {
    expect(errorMessage(new Error('boom'))).toBe('Не вдалося виконати операцію');
  });
});
