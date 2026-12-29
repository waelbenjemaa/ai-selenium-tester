import { AiProvider } from './ai-config.model';
import { QuotaUsage } from './quota-usage.model';

export type CampaignStatus = 'PENDING' | 'GENERATING' | 'READY' | 'FAILED';

export interface TestStep {
  id: string;
  stepOrder: number;
  actionType: string;
  locatorStrategy: string;
  locatorValue: string;
  inputData: string;
  expectedOutput: string;
}

export interface TestScenario {
  id: string;
  code: string;
  title: string;
  description: string;
  testType: string;
  preconditions: string;
  expectedResult: string;
  steps: TestStep[];
}

export interface PageFeature {
  id: string;
  name: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL' | string;
  scenarios: TestScenario[];
}

export interface DiscoveredPage {
  id: string;
  pageUrl: string;
  pageTitle: string;
  pagePath: string;
  features: PageFeature[];
}

export interface ScenarioCampaign {
  campaignId: string;
  projectId: string;
  targetUrl: string;
  status: CampaignStatus;
  aiProvider: AiProvider;
  modelName: string;
  keySourceUsed: 'USER_PROVIDED' | 'PLATFORM_FALLBACK' | string;
  usedPlatformFallbackKey: boolean;
  errorMessage: string | null;
  createdAt: string;
  quotaUsage: QuotaUsage | null;
  pages: DiscoveredPage[];
}
