import { AiProvider } from './ai-config.model';

export type BillingCurrency = 'EUR' | 'USD' | 'GBP' | 'CHF' | 'CAD' | 'TND' | 'MAD';

export interface CurrencyOption {
  code: BillingCurrency;
  label: string;
  countryLabel: string;
}

export const CURRENCY_OPTIONS: readonly CurrencyOption[] = [
  { code: 'EUR', label: 'EUR (€)', countryLabel: 'Europe / France' },
  { code: 'USD', label: 'USD ($)', countryLabel: 'États-Unis / International' },
  { code: 'GBP', label: 'GBP (£)', countryLabel: 'Royaume-Uni' },
  { code: 'CHF', label: 'CHF', countryLabel: 'Suisse' },
  { code: 'CAD', label: 'CAD (CA$)', countryLabel: 'Canada' },
  { code: 'TND', label: 'TND (DT)', countryLabel: 'Tunisie' },
  { code: 'MAD', label: 'MAD (DH)', countryLabel: 'Maroc' }
];

export interface BillingConfig {
  paymentBypassEnabled: boolean;
  pricePerStepEur: number;
  defaultEstimatedSteps: number;
  googleOAuthConfigured: boolean;
  googleClientId: string;
}

export interface BillingQuote {
  stepCount: number;
  usedPlatformFallbackKey: boolean;
  currency: BillingCurrency;
  exchangeRateFromEur: number;
  unitPricePerStepEur: number;
  unitPricePerStepConverted: number;
  stepsCostEur: number;
  stepsCostConverted: number;
  aiTokenCostEur: number;
  aiTokenCostConverted: number;
  totalAmountEur: number;
  totalAmountConverted: number;
  paymentBypassEnabled: boolean;
  calculationDetails: string;
}

export interface BillingQuoteInput {
  stepCount: number | null;
  campaignId: string | null;
  usePlatformFallbackKey: boolean;
  aiProvider: AiProvider;
  modelName: string;
  currency: BillingCurrency;
}

export interface PaymentRequestInput {
  projectId: string;
  campaignId: string | null;
  stepCount: number | null;
  usePlatformFallbackKey: boolean;
  aiProvider: AiProvider;
  modelName: string;
  currency: BillingCurrency;
  cardLast4: string;
}

export interface PaymentTransaction {
  id: string;
  userId: string;
  projectId: string;
  campaignId: string | null;
  stepCount: number;
  usedPlatformFallbackKey: boolean;
  currency: BillingCurrency;
  totalAmount: number;
  status: 'PAID' | 'BYPASSED_DEV' | 'FAILED';
  cardLast4: string | null;
  createdAt: string;
}
