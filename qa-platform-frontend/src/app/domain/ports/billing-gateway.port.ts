import {
  BillingConfig,
  BillingQuote,
  BillingQuoteInput,
  PaymentRequestInput,
  PaymentTransaction
} from '../models/billing.model';

export interface BillingGatewayPort {
  getConfig(): Promise<BillingConfig>;
  calculateQuote(input: BillingQuoteInput): Promise<BillingQuote>;
  processPayment(input: PaymentRequestInput): Promise<PaymentTransaction>;
}
