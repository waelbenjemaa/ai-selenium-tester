import { AuthSession } from '../../domain/models/auth.model';

const STORAGE_KEY = 'capsil_auth_session';

export class AuthSessionStore {
  load(): AuthSession | null {
    try {
      const raw = sessionStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      return JSON.parse(raw) as AuthSession;
    } catch {
      return null;
    }
  }

  save(session: AuthSession): void {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
  }

  clear(): void {
    sessionStorage.removeItem(STORAGE_KEY);
  }
}
