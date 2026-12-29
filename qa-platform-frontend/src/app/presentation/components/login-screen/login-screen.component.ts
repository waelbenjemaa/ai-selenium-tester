import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface EmailLoginEvent {
  email: string;
  password: string;
}

export interface EmailRegisterEvent {
  email: string;
  password: string;
  fullName: string;
}

export interface GoogleAuthEvent {
  idToken: string | null;
  fallbackEmail: string | null;
  fallbackName: string | null;
}

@Component({
  selector: 'app-login-screen',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login-screen.component.html',
  styleUrl: './login-screen.component.css'
})
export class LoginScreenComponent {
  @Input() isLoading = false;
  @Input() errorMessage: string | null = null;
  @Input() googleClientId = '';

  @Output() readonly loginSubmitted = new EventEmitter<EmailLoginEvent>();
  @Output() readonly registerSubmitted = new EventEmitter<EmailRegisterEvent>();
  @Output() readonly googleSubmitted = new EventEmitter<GoogleAuthEvent>();

  readonly mode = signal<'LOGIN' | 'REGISTER'>('LOGIN');
  email = '';
  password = '';
  fullName = '';

  toggleMode(nextMode: 'LOGIN' | 'REGISTER'): void {
    this.mode.set(nextMode);
  }

  onSubmitClassic(): void {
    if (this.isLoading) return;
    if (this.mode() === 'LOGIN') {
      this.loginSubmitted.emit({ email: this.email, password: this.password });
    } else {
      this.registerSubmitted.emit({
        email: this.email,
        password: this.password,
        fullName: this.fullName
      });
    }
  }

  onContinueWithGoogle(): void {
    if (this.isLoading) return;
    const win = window as unknown as {
      google?: {
        accounts?: {
          id?: {
            initialize: (cfg: { client_id: string; callback: (r: { credential: string }) => void }) => void;
            prompt: () => void;
          };
        };
      };
    };

    if (this.googleClientId && win.google?.accounts?.id) {
      win.google.accounts.id.initialize({
        client_id: this.googleClientId,
        callback: (resp: { credential: string }) => {
          this.googleSubmitted.emit({
            idToken: resp.credential,
            fallbackEmail: null,
            fallbackName: null
          });
        }
      });
      win.google.accounts.id.prompt();
      return;
    }

    // Mode local / dev sans Google Client ID configuré
    this.googleSubmitted.emit({
      idToken: null,
      fallbackEmail: this.email || 'capsil.google@logicpill.io',
      fallbackName: this.fullName || 'Utilisateur Google'
    });
  }
}
