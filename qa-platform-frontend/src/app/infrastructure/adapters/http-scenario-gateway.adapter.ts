import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import { GenerateCampaignInput } from '../../domain/models/ai-config.model';
import { QuotaUsage } from '../../domain/models/quota-usage.model';
import { ScenarioCampaign, TestScenario } from '../../domain/models/scenario-campaign.model';
import {
  ApplyTestDatasetInput,
  GenerateRandomTestDataInput,
  RandomTestDataResult
} from '../../domain/models/test-data.model';
import { ScenarioGatewayPort } from '../../domain/ports/scenario-gateway.port';

export class HttpScenarioGatewayAdapter implements ScenarioGatewayPort {
  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/scenarios`;

  constructor(private readonly http: HttpClient) {}

  generateCampaign(input: GenerateCampaignInput): Promise<ScenarioCampaign> {
    return firstValueFrom(
      this.http.post<ScenarioCampaign>(`${this.baseUrl}/generate`, input)
    );
  }

  getCampaignById(campaignId: string): Promise<ScenarioCampaign> {
    return firstValueFrom(
      this.http.get<ScenarioCampaign>(`${this.baseUrl}/campaigns/${campaignId}`)
    );
  }

  getQuotaUsage(projectId: string): Promise<QuotaUsage> {
    return firstValueFrom(
      this.http.get<QuotaUsage>(`${this.baseUrl}/quotas/usage`, {
        params: { projectId }
      })
    );
  }

  generateRandomTestData(
    scenarioId: string,
    input: GenerateRandomTestDataInput
  ): Promise<RandomTestDataResult> {
    return firstValueFrom(
      this.http.post<RandomTestDataResult>(
        `${this.baseUrl}/${scenarioId}/test-data/random-ai`,
        input
      )
    );
  }

  applyTestDataset(scenarioId: string, input: ApplyTestDatasetInput): Promise<TestScenario> {
    return firstValueFrom(
      this.http.put<TestScenario>(`${this.baseUrl}/${scenarioId}/test-data`, input)
    );
  }
}
