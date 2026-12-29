import {
  AuthSession,
  GoogleSignInInput,
  LoginInput,
  RegisterInput
} from '../../domain/models/auth.model';
import { AuthGatewayPort } from '../../domain/ports/auth-gateway.port';

export class AuthenticateUserUseCase {
  constructor(private readonly authGateway: AuthGatewayPort) {}

  login(input: LoginInput): Promise<AuthSession> {
    return this.authGateway.login(input);
  }

  register(input: RegisterInput): Promise<AuthSession> {
    return this.authGateway.register(input);
  }

  loginWithGoogle(input: GoogleSignInInput): Promise<AuthSession> {
    return this.authGateway.loginWithGoogle(input);
  }
}
