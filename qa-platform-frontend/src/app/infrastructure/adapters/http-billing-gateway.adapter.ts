import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  BillingConfig,
  BillingQuote,
  BillingQuoteInput,
  PaymentRequestInput,
  PaymentTransaction
} from '../../domain/models/billing.model';
import { BillingGatewayPort } from '../../domain/ports/billing-gateway.port';

export class HttpBillingGatewayAdapter implements BillingGatewayPort {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/billing`;

  constructor(private readonly http: HttpClient) {}

  getConfig(): Promise<BillingConfig> {
    return firstValueFrom(this.http.get<BillingConfig>(`${this.baseUrl}/config`));
  }

  calculateQuote(input: BillingQuoteInput): Promise<BillingQuote> {
    return firstValueFrom(this.http.post<BillingQuote>(`${this.baseUrl}/quote`, input));
  }

  processPayment(input: PaymentRequestInput): Promise<PaymentTransaction> {
    return firstValueFrom(this.http.post<PaymentTransaction>(`${this.baseUrl}/pay`, input));
  }
}
