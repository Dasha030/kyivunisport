import { describe, expect, it } from 'vitest';
import type { AxiosResponse, InternalAxiosRequestConfig } from 'axios';
import { api } from './client';

/** Підміняємо мережевий адаптер, щоб побачити, які заголовки реально формує клієнт. */
function echoAuthorization(config: InternalAxiosRequestConfig): Promise<AxiosResponse> {
  return Promise.resolve({
    data: config.headers.Authorization ?? null,
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  });
}

describe('api client', () => {
  it('додає JWT до заголовка Authorization, якщо токен є', async () => {
    api.defaults.adapter = echoAuthorization;
    localStorage.setItem('token', 'abc.def.ghi');
    const response = await api.get('/anything');
    expect(response.data).toBe('Bearer abc.def.ghi');
  });

  it('не додає заголовок для гостя без токена', async () => {
    api.defaults.adapter = echoAuthorization;
    const response = await api.get('/anything');
    expect(response.data).toBeNull();
  });

  it('використовує базовий шлях /api', () => {
    expect(api.defaults.baseURL).toBe('/api');
  });
});
