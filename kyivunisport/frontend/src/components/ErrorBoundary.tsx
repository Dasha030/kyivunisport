import { Component, type ErrorInfo, type ReactNode } from 'react';

/** Запобігає «білій сторінці»: якщо компонент зламався, користувач бачить зрозуміле повідомлення. */
export default class ErrorBoundary extends Component<{ children: ReactNode }, { failed: boolean }> {
  state = { failed: false };

  static getDerivedStateFromError() {
    return { failed: true };
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error('UI error:', error, info.componentStack);
  }

  render() {
    if (this.state.failed) {
      return (
        <div className="mx-auto mt-10 max-w-md rounded-xl border border-red-200 bg-red-50 p-6 text-center">
          <p className="font-semibold text-red-800">Щось пішло не так під час відображення сторінки</p>
          <button className="btn-secondary mt-4" onClick={() => window.location.reload()}>Оновити сторінку</button>
        </div>
      );
    }
    return this.props.children;
  }
}
