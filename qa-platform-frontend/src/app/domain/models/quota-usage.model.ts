export interface QuotaUsage {
  userId: string;
  projectId: string;
  billingPeriod: string;
  monthlyTokenLimit: number;
  consumedTokens: number;
  remainingTokens: number;
  accumulatedCostUsd: number;
}
