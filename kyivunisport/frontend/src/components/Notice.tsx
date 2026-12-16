export interface NoticeState {
  kind: 'success' | 'error';
  text: string;
}

export default function Notice({ notice }: { notice: NoticeState | null }) {
  if (!notice) return null;
  const style = notice.kind === 'success'
    ? 'border-green-200 bg-green-50 text-green-800'
    : 'border-red-200 bg-red-50 text-red-800';
  return (
    <p role="status" className={`rounded-lg border px-3 py-2 text-sm ${style}`}>
      {notice.text}
    </p>
  );
}
