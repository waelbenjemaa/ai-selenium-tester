import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AuthSession,
  GoogleSignInInput,
  LoginInput,
  RegisterInput
} from '../../domain/models/auth.model';
import { AuthGatewayPort } from '../../domain/ports/auth-gateway.port';

export class HttpAuthGatewayAdapter implements AuthGatewayPort {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/auth`;

  constructor(private readonly http: HttpClient) {}

  login(input: LoginInput): Promise<AuthSession> {
    return firstValueFrom(this.http.post<AuthSession>(`${this.baseUrl}/login`, input));
  }

  register(input: RegisterInput): Promise<AuthSession> {
    return firstValueFrom(this.http.post<AuthSession>(`${this.baseUrl}/register`, input));
  }

  loginWithGoogle(input: GoogleSignInInput): Promise<AuthSession> {
    return firstValueFrom(this.http.post<AuthSession>(`${this.baseUrl}/google`, input));
  }
}
