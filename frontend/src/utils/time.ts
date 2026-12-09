const ZONE = 'Europe/Warsaw';

export const formatDateTime = (iso: string) =>
  new Date(iso).toLocaleString('en-GB', {
    weekday: 'short', day: 'numeric', month: 'short',
    hour: '2-digit', minute: '2-digit', timeZone: ZONE,
  });

export const formatTime = (iso: string) =>
  new Date(iso).toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit', timeZone: ZONE });

// "2026-12-10" in Warsaw time
export const dayKey = (iso: string) =>
  new Date(iso).toLocaleDateString('en-CA', { timeZone: ZONE });

export const formatDayKey = (key: string) =>
  new Date(`${key}T12:00:00Z`).toLocaleDateString('en-GB', {
    weekday: 'long', day: 'numeric', month: 'long', timeZone: 'UTC',
  });

// Converts a Warsaw wall-clock date ("2026-12-10") and hour (0-23) to a UTC ISO string
export function warsawToIso(date: string, hour: number): string {
  const [y, m, d] = date.split('-').map(Number);
  const guess = Date.UTC(y, m - 1, d, hour);
  const warsawHour = Number(
    new Intl.DateTimeFormat('en-GB', { timeZone: ZONE, hour: 'numeric', hourCycle: 'h23' })
      .format(new Date(guess)),
  );
  const offset = (warsawHour - hour + 24) % 24; // 1 in winter, 2 in summer
  return new Date(guess - offset * 3600_000).toISOString();
}