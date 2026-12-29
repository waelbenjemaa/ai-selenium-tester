export type AuthProviderType = 'LOCAL' | 'GOOGLE';

export interface AuthSession {
  userId: string;
  email: string;
  fullName: string;
  authProvider: AuthProviderType;
  countryCode: string;
  preferredCurrency: string;
}

export interface LoginInput {
  email: string;
  password: string;
}

export interface RegisterInput {
  email: string;
  password: string;
  fullName: string;
  countryCode: string;
  preferredCurrency: string;
}

export interface GoogleSignInInput {
  idToken: string | null;
  fallbackEmail: string | null;
  fallbackName: string | null;
  countryCode: string;
  preferredCurrency: string;
}
