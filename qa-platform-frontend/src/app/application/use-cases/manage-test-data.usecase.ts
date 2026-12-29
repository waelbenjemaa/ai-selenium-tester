import { TestScenario } from '../../domain/models/scenario-campaign.model';
import {
  ApplyTestDatasetInput,
  GenerateRandomTestDataInput,
  RandomTestDataResult
} from '../../domain/models/test-data.model';
import { ScenarioGatewayPort } from '../../domain/ports/scenario-gateway.port';

export class ManageTestDataUseCase {
  constructor(private readonly scenarioGateway: ScenarioGatewayPort) {}

  generateRandom(
    scenarioId: string,
    input: GenerateRandomTestDataInput
  ): Promise<RandomTestDataResult> {
    return this.scenarioGateway.generateRandomTestData(scenarioId, {
      ...input,
      userApiKey: input.usePlatformFallbackKey ? null : (input.userApiKey?.trim() || null)
    });
  }

  applyDataset(scenarioId: string, input: ApplyTestDatasetInput): Promise<TestScenario> {
    return this.scenarioGateway.applyTestDataset(scenarioId, input);
  }
}
