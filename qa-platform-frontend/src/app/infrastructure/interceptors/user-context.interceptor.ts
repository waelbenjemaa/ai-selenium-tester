import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { AuthSessionStore } from '../storage/auth-session.store';

const sessionStore = new AuthSessionStore();

export const userContextInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.includes('/api/v1/') && !req.url.includes('/api/v1/auth/')) {
    const session = sessionStore.load();
    const userId = session?.userId ?? environment.defaultUserId;
    return next(
      req.clone({
        setHeaders: {
          'X-User-Id': userId
        }
      })
    );
  }
  return next(req);
};
