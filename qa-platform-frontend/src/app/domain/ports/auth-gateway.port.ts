import {
  AuthSession,
  GoogleSignInInput,
  LoginInput,
  RegisterInput
} from '../models/auth.model';

export interface AuthGatewayPort {
  login(input: LoginInput): Promise<AuthSession>;
  register(input: RegisterInput): Promise<AuthSession>;
  loginWithGoogle(input: GoogleSignInInput): Promise<AuthSession>;
}
