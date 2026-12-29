import { GenerateCampaignInput } from '../models/ai-config.model';
import { QuotaUsage } from '../models/quota-usage.model';
import { ScenarioCampaign, TestScenario } from '../models/scenario-campaign.model';
import {
  ApplyTestDatasetInput,
  GenerateRandomTestDataInput,
  RandomTestDataResult
} from '../models/test-data.model';

export interface ScenarioGatewayPort {
  generateCampaign(input: GenerateCampaignInput): Promise<ScenarioCampaign>;
  getCampaignById(campaignId: string): Promise<ScenarioCampaign>;
  getQuotaUsage(projectId: string): Promise<QuotaUsage>;
  generateRandomTestData(
    scenarioId: string,
    input: GenerateRandomTestDataInput
  ): Promise<RandomTestDataResult>;
  applyTestDataset(scenarioId: string, input: ApplyTestDatasetInput): Promise<TestScenario>;
}
