import {
  BillingConfig,
  BillingQuote,
  BillingQuoteInput,
  PaymentRequestInput,
  PaymentTransaction
} from '../../domain/models/billing.model';
import { BillingGatewayPort } from '../../domain/ports/billing-gateway.port';

export class ManageBillingUseCase {
  constructor(private readonly billingGateway: BillingGatewayPort) {}

  getConfig(): Promise<BillingConfig> {
    return this.billingGateway.getConfig();
  }

  calculateQuote(input: BillingQuoteInput): Promise<BillingQuote> {
    return this.billingGateway.calculateQuote(input);
  }

  processPayment(input: PaymentRequestInput): Promise<PaymentTransaction> {
    return this.billingGateway.processPayment(input);
  }
}
