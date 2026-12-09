type JwtPayload = { sub?: string; exp?: number };

export function decodeJwt(token: string): JwtPayload | null {
  try {
    const part = token.split('.')[1];
    const json = atob(part.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(json);
  } catch {
    return null;
  }
}

// null, if token broken or expired
export function getValidUsername(token: string | null): string | null {
  if (!token) return null;
  const payload = decodeJwt(token);
  if (!payload?.sub) return null;
  if (payload.exp && payload.exp * 1000 <= Date.now()) return null;
  return payload.sub;
}