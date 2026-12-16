import axios from 'axios';

/** Людське повідомлення про помилку: текст із сервера, інакше пояснення за кодом відповіді. */
export function errorMessage(error: unknown, fallback = 'Не вдалося виконати операцію'): string {
  if (axios.isAxiosError(error)) {
    const message = (error.response?.data as { message?: string } | undefined)?.message;
    if (message) return message;
    switch (error.response?.status) {
      case 400: return 'Перевірте правильність введених даних';
      case 401: return 'Потрібно увійти в систему';
      case 403: return 'Недостатньо прав для цієї дії';
    }
  }
  return fallback;
}
