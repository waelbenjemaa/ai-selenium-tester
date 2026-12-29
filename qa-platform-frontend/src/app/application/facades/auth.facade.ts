import { Injectable, computed, inject, signal } from '@angular/core';
import { AuthSession } from '../../domain/models/auth.model';
import { BillingCurrency } from '../../domain/models/billing.model';
import { AuthSessionStore } from '../../infrastructure/storage/auth-session.store';
import { AuthenticateUserUseCase } from '../use-cases/authenticate-user.usecase';


@Injectable({ providedIn: 'root' })
export class AuthFacade {
  private readonly authUseCase = inject(AuthenticateUserUseCase);
  private readonly sessionStore = inject(AuthSessionStore);

  readonly session = signal<AuthSession | null>(this.sessionStore.load());
  readonly isAuthenticated = computed(() => this.session() !== null);
  readonly isLoading = signal(false);
  readonly errorMessage = signal<string | null>(null);

  detectDefaultLocale(): { countryCode: string; currency: BillingCurrency } {
    const lang = (navigator.language || 'fr-FR').toLowerCase();
    if (lang.includes('tn')) return { countryCode: 'TN', currency: 'TND' };
    if (lang.includes('ma')) return { countryCode: 'MA', currency: 'MAD' };
    if (lang.includes('us')) return { countryCode: 'US', currency: 'USD' };
    if (lang.includes('gb')) return { countryCode: 'GB', currency: 'GBP' };
    if (lang.includes('ch')) return { countryCode: 'CH', currency: 'CHF' };
    if (lang.includes('ca')) return { countryCode: 'CA', currency: 'CAD' };
    return { countryCode: 'FR', currency: 'EUR' };
  }

  async login(email: string, password: string): Promise<void> {
    this.errorMessage.set(null);
    this.isLoading.set(true);
    try {
      const s = await this.authUseCase.login({ email, password });
      this.saveSession(s);
    } catch (err) {
      this.errorMessage.set(this.extractError(err, 'Connexion impossible. Vérifiez vos identifiants.'));
    } finally {
      this.isLoading.set(false);
    }
  }

  async register(email: string, password: string, fullName: string): Promise<void> {
    this.errorMessage.set(null);
    this.isLoading.set(true);
    const loc = this.detectDefaultLocale();
    try {
      const s = await this.authUseCase.register({
        email,
        password,
        fullName,
        countryCode: loc.countryCode,
        preferredCurrency: loc.currency
      });
      this.saveSession(s);
    } catch (err) {
      this.errorMessage.set(this.extractError(err, 'Création de compte impossible.'));
    } finally {
      this.isLoading.set(false);
    }
  }

  async loginWithGoogle(idToken: string | null, fallbackEmail: string | null, fallbackName: string | null): Promise<void> {
    this.errorMessage.set(null);
    this.isLoading.set(true);
    const loc = this.detectDefaultLocale();
    try {
      const s = await this.authUseCase.loginWithGoogle({
        idToken,
        fallbackEmail,
        fallbackName,
        countryCode: loc.countryCode,
        preferredCurrency: loc.currency
      });
      this.saveSession(s);
    } catch (err) {
      this.errorMessage.set(this.extractError(err, 'Échec de la connexion Google.'));
    } finally {
      this.isLoading.set(false);
    }
  }

  logout(): void {
    this.sessionStore.clear();
    this.session.set(null);
  }

  private saveSession(s: AuthSession): void {
    this.sessionStore.save(s);
    this.session.set(s);
  }

  private extractError(err: unknown, fallback: string): string {
    if (typeof err === 'object' && err !== null) {
      const maybe = err as { error?: { message?: string }; message?: string };
      if (maybe.error?.message) return maybe.error.message;
      if (maybe.message) return maybe.message;
    }
    return fallback;
  }
}
