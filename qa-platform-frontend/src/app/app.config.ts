import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideHexagonalArchitecture } from './infrastructure/di/hexagonal-providers';
import { userContextInterceptor } from './infrastructure/interceptors/user-context.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideHttpClient(withInterceptors([userContextInterceptor])),
    ...provideHexagonalArchitecture()
  ]
};
