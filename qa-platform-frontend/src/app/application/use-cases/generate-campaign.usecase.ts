import { GenerateCampaignInput } from '../../domain/models/ai-config.model';
import { QuotaUsage } from '../../domain/models/quota-usage.model';
import { ScenarioCampaign } from '../../domain/models/scenario-campaign.model';
import { ScenarioGatewayPort } from '../../domain/ports/scenario-gateway.port';

export class GenerateCampaignUseCase {
  constructor(private readonly scenarioGateway: ScenarioGatewayPort) {}

  async execute(input: GenerateCampaignInput): Promise<ScenarioCampaign> {
    const normalizedInput: GenerateCampaignInput = {
      ...input,
      targetUrl: input.targetUrl.trim(),
      userApiKey: input.usePlatformFallbackKey ? null : (input.userApiKey?.trim() || null)
    };
    return this.scenarioGateway.generateCampaign(normalizedInput);
  }

  async loadQuotaUsage(projectId: string): Promise<QuotaUsage> {
    return this.scenarioGateway.getQuotaUsage(projectId);
  }
}
