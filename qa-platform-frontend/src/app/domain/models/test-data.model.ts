import { AiProvider } from './ai-config.model';
import { QuotaUsage } from './quota-usage.model';

export type TestDataCategory = 'VALID' | 'BOUNDARY' | 'INVALID';

export interface StepInputValue {
  stepOrder: number;
  locatorValue: string;
  inputData: string;
}

export interface GeneratedTestDataset {
  datasetName: string;
  category: TestDataCategory;
  description: string;
  expectedOutcome: string;
  stepInputs: StepInputValue[];
}

export interface GenerateRandomTestDataInput {
  projectId: string;
  aiProvider: AiProvider;
  modelName: string;
  usePlatformFallbackKey: boolean;
  userApiKey: string | null;
  categories: TestDataCategory[];
  count: number;
}

export interface RandomTestDataResult {
  scenarioId: string;
  datasets: GeneratedTestDataset[];
  quotaUsage: QuotaUsage | null;
}

export interface ApplyTestDatasetInput {
  stepInputs: StepInputValue[];
}
