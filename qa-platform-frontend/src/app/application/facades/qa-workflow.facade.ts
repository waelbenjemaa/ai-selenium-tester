import { computed, signal } from '@angular/core';
import { AiProvider, GenerateCampaignInput } from '../../domain/models/ai-config.model';
import {
  BillingConfig,
  BillingCurrency,
  BillingQuote,
  PaymentTransaction
} from '../../domain/models/billing.model';
import {
  BrowserType,
  ExecutionStatus,
  ExportFormat,
  TestReport
} from '../../domain/models/execution-report.model';
import { QuotaUsage } from '../../domain/models/quota-usage.model';
import { ScenarioCampaign, TestScenario } from '../../domain/models/scenario-campaign.model';
import {
  GeneratedTestDataset,
  StepInputValue,
  TestDataCategory
} from '../../domain/models/test-data.model';
import { ExecuteAndMonitorUseCase } from '../use-cases/execute-and-monitor.usecase';
import { ExportReportUseCase } from '../use-cases/export-report.usecase';
import { GenerateCampaignUseCase } from '../use-cases/generate-campaign.usecase';
import { ManageBillingUseCase } from '../use-cases/manage-billing.usecase';
import { ManageTestDataUseCase } from '../use-cases/manage-test-data.usecase';

interface TransientAiSessionConfig {
  aiProvider: AiProvider;
  modelName: string;
  usePlatformFallbackKey: boolean;
  userApiKey: string | null;
}

export class QaWorkflowFacade {
  readonly campaign = signal<ScenarioCampaign | null>(null);
  readonly quotaUsage = signal<QuotaUsage | null>(null);
  readonly executionStatus = signal<ExecutionStatus | null>(null);
  readonly report = signal<TestReport | null>(null);
  readonly datasetsByScenario = signal<Record<string, GeneratedTestDataset[]>>({});

  readonly billingConfig = signal<BillingConfig | null>(null);
  readonly activeCurrency = signal<BillingCurrency>('EUR');
  readonly currentQuote = signal<BillingQuote | null>(null);
  readonly lastPayment = signal<PaymentTransaction | null>(null);
  readonly pendingCampaignInput = signal<GenerateCampaignInput | null>(null);
  readonly showPaymentView = signal(false);
  readonly isPaying = signal(false);

  readonly isGenerating = signal(false);
  readonly isExecuting = signal(false);
  readonly isExporting = signal(false);
  readonly generatingDataForScenarioId = signal<string | null>(null);
  readonly applyingDataForScenarioId = signal<string | null>(null);
  readonly successNotice = signal<string | null>(null);
  readonly errorMessage = signal<string | null>(null);

  readonly totalScenariosCount = computed(() => {
    const current = this.campaign();
    if (!current) return 0;
    return current.pages.reduce(
      (acc, page) =>
        acc + page.features.reduce((fAcc, feat) => fAcc + feat.scenarios.length, 0),
      0
    );
  });

  readonly totalStepsCount = computed(() => {
    const current = this.campaign();
    if (!current) return 0;
    return current.pages.reduce(
      (acc, page) =>
        acc +
        page.features.reduce(
          (fAcc, feat) =>
            fAcc + feat.scenarios.reduce((sAcc, sc) => sAcc + sc.steps.length, 0),
          0
        ),
      0
    );
  });

  private transientAiConfig: TransientAiSessionConfig | null = null;
  private pollingTimer: ReturnType<typeof setInterval> | null = null;

  constructor(
    private readonly generateCampaignUseCase: GenerateCampaignUseCase,
    private readonly manageTestDataUseCase: ManageTestDataUseCase,
    private readonly manageBillingUseCase: ManageBillingUseCase,
    private readonly executeAndMonitorUseCase: ExecuteAndMonitorUseCase,
    private readonly exportReportUseCase: ExportReportUseCase
  ) {}

  async initializeContext(projectId: string, preferredCurrency: BillingCurrency): Promise<void> {
    this.activeCurrency.set(preferredCurrency);
    try {
      const cfg = await this.manageBillingUseCase.getConfig();
      this.billingConfig.set(cfg);
    } catch {
      // Ignore si backend indisponible au boot
    }
    await this.loadQuota(projectId);
  }

  async loadQuota(projectId: string): Promise<void> {
    try {
      const quota = await this.generateCampaignUseCase.loadQuotaUsage(projectId);
      this.quotaUsage.set(quota);
    } catch {
      // Silencieux au chargement initial
    }
  }

  async openPaymentPreview(currency?: BillingCurrency): Promise<void> {
    const targetCurrency = currency ?? this.activeCurrency();
    this.activeCurrency.set(targetCurrency);
    const activeCampaign = this.campaign();
    const pending = this.pendingCampaignInput();

    const stepCount = activeCampaign ? this.totalStepsCount() : null;
    const aiProvider = pending?.aiProvider ?? activeCampaign?.aiProvider ?? 'GEMINI';
    const modelName = pending?.modelName ?? activeCampaign?.modelName ?? '';
    const useFallback = pending?.usePlatformFallbackKey ?? activeCampaign?.usedPlatformFallbackKey ?? false;

    try {
      const quote = await this.manageBillingUseCase.calculateQuote({
        stepCount,
        campaignId: activeCampaign?.campaignId ?? null,
        usePlatformFallbackKey: useFallback,
        aiProvider,
        modelName,
        currency: targetCurrency
      });
      this.currentQuote.set(quote);
      this.showPaymentView.set(true);
    } catch (err) {
      this.errorMessage.set(this.extractErrorMessage(err, 'Impossible de calculer le devis de paiement.'));
    }
  }

  async changeBillingCurrency(currency: BillingCurrency): Promise<void> {
    await this.openPaymentPreview(currency);
  }

  closePaymentView(): void {
    this.showPaymentView.set(false);
    this.pendingCampaignInput.set(null);
  }

  async submitCampaign(input: GenerateCampaignInput): Promise<void> {
    this.errorMessage.set(null);
    this.successNotice.set(null);

    let bypassEnabled = this.billingConfig()?.paymentBypassEnabled;
    if (bypassEnabled === undefined) {
      try {
        const cfg = await this.manageBillingUseCase.getConfig();
        this.billingConfig.set(cfg);
        bypassEnabled = cfg.paymentBypassEnabled;
      } catch {
        bypassEnabled = true;
      }
    }

    if (!bypassEnabled && !input.paymentTransactionId) {
      this.pendingCampaignInput.set(input);
      await this.openPaymentPreview(this.activeCurrency());
      return;
    }

    await this.executeCampaignGeneration(input);
  }

  async confirmPaymentAndContinue(cardLast4: string): Promise<void> {
    const pending = this.pendingCampaignInput();
    const activeCampaign = this.campaign();
    const projectId = pending?.projectId ?? activeCampaign?.projectId;
    if (!projectId) return;

    this.isPaying.set(true);
    this.errorMessage.set(null);
    try {
      const tx = await this.manageBillingUseCase.processPayment({
        projectId,
        campaignId: activeCampaign?.campaignId ?? null,
        stepCount: activeCampaign ? this.totalStepsCount() : null,
        usePlatformFallbackKey:
          pending?.usePlatformFallbackKey ?? activeCampaign?.usedPlatformFallbackKey ?? false,
        aiProvider: pending?.aiProvider ?? activeCampaign?.aiProvider ?? 'GEMINI',
        modelName: pending?.modelName ?? activeCampaign?.modelName ?? '',
        currency: this.activeCurrency(),
        cardLast4
      });

      this.lastPayment.set(tx);
      this.showPaymentView.set(false);

      if (pending) {
        this.pendingCampaignInput.set(null);
        await this.executeCampaignGeneration({
          ...pending,
          paymentTransactionId: tx.id
        });
      } else {
        this.successNotice.set(`Paiement validé (${tx.totalAmount} ${tx.currency}).`);
      }
    } catch (err) {
      this.errorMessage.set(this.extractErrorMessage(err, 'Échec du paiement en ligne.'));
    } finally {
      this.isPaying.set(false);
    }
  }

  private async executeCampaignGeneration(input: GenerateCampaignInput): Promise<void> {
    this.stopPolling();
    this.isGenerating.set(true);
    this.campaign.set(null);
    this.datasetsByScenario.set({});
    this.executionStatus.set(null);
    this.report.set(null);

    this.transientAiConfig = {
      aiProvider: input.aiProvider,
      modelName: input.modelName,
      usePlatformFallbackKey: input.usePlatformFallbackKey,
      userApiKey: input.usePlatformFallbackKey ? null : input.userApiKey
    };

    try {
      const created = await this.generateCampaignUseCase.execute(input);
      this.campaign.set(created);
      if (created.quotaUsage) {
        this.quotaUsage.set(created.quotaUsage);
      }
    } catch (err) {
      this.errorMessage.set(this.extractErrorMessage(err, 'Échec de la génération des scénarios IA.'));
    } finally {
      this.isGenerating.set(false);
    }
  }

  async generateRandomTestData(
    scenarioId: string,
    categories: TestDataCategory[] = ['VALID', 'BOUNDARY', 'INVALID']
  ): Promise<void> {
    const activeCampaign = this.campaign();
    if (!activeCampaign) return;

    this.errorMessage.set(null);
    this.successNotice.set(null);
    this.generatingDataForScenarioId.set(scenarioId);

    const cfg: TransientAiSessionConfig = this.transientAiConfig ?? {
      aiProvider: activeCampaign.aiProvider,
      modelName: activeCampaign.modelName,
      usePlatformFallbackKey: activeCampaign.usedPlatformFallbackKey,
      userApiKey: null
    };

    try {
      const result = await this.manageTestDataUseCase.generateRandom(scenarioId, {
        projectId: activeCampaign.projectId,
        aiProvider: cfg.aiProvider,
        modelName: cfg.modelName,
        usePlatformFallbackKey: cfg.usePlatformFallbackKey,
        userApiKey: cfg.userApiKey,
        categories,
        count: 3
      });

      this.datasetsByScenario.update((map) => ({
        ...map,
        [scenarioId]: result.datasets
      }));

      if (result.quotaUsage) {
        this.quotaUsage.set(result.quotaUsage);
      }
    } catch (err) {
      this.errorMessage.set(
        this.extractErrorMessage(err, 'Échec de la génération aléatoire de données par IA.')
      );
    } finally {
      this.generatingDataForScenarioId.set(null);
    }
  }

  async applyTestDataset(scenarioId: string, stepInputs: StepInputValue[]): Promise<void> {
    this.errorMessage.set(null);
    this.successNotice.set(null);
    this.applyingDataForScenarioId.set(scenarioId);

    try {
      const updatedScenario = await this.manageTestDataUseCase.applyDataset(scenarioId, {
        stepInputs
      });
      this.replaceScenarioInCampaign(updatedScenario);
      this.successNotice.set(
        `Jeu de données inséré dans le scénario ${updatedScenario.code} et prêt pour Selenium.`
      );
    } catch (err) {
      this.errorMessage.set(
        this.extractErrorMessage(err, 'Impossible d’insérer le jeu de données dans le scénario.')
      );
    } finally {
      this.applyingDataForScenarioId.set(null);
    }
  }

  async launchSeleniumExecution(
    browserType: BrowserType,
    headless: boolean,
    selectedScenarioIds: string[] | null = null
  ): Promise<void> {
    const activeCampaign = this.campaign();
    if (!activeCampaign) return;

    this.stopPolling();
    this.errorMessage.set(null);
    this.successNotice.set(null);
    this.isExecuting.set(true);
    this.report.set(null);

    try {
      const accepted = await this.executeAndMonitorUseCase.launch({
        projectId: activeCampaign.projectId,
        campaignId: activeCampaign.campaignId,
        targetUrlOverride: activeCampaign.targetUrl,
        selectedScenarioIds:
          selectedScenarioIds && selectedScenarioIds.length > 0 ? selectedScenarioIds : null,
        browserType,
        headless
      });

      await this.pollOnce(accepted.executionRunId);
      this.pollingTimer = setInterval(() => {
        void this.pollOnce(accepted.executionRunId);
      }, 2000);
    } catch (err) {
      this.isExecuting.set(false);
      this.errorMessage.set(this.extractErrorMessage(err, 'Impossible de démarrer les tests Selenium.'));
    }
  }

  async exportReport(format: ExportFormat): Promise<void> {
    const activeReport = this.report();
    if (!activeReport) return;

    this.isExporting.set(true);
    this.errorMessage.set(null);
    try {
      await this.exportReportUseCase.execute(activeReport.executionRunId, format);
    } catch (err) {
      this.errorMessage.set(this.extractErrorMessage(err, `Échec de l'export ${format}.`));
    } finally {
      this.isExporting.set(false);
    }
  }

  dispose(): void {
    this.stopPolling();
  }

  private replaceScenarioInCampaign(updated: TestScenario): void {
    this.campaign.update((current) => {
      if (!current) return null;
      return {
        ...current,
        pages: current.pages.map((page) => ({
          ...page,
          features: page.features.map((feat) => ({
            ...feat,
            scenarios: feat.scenarios.map((sc) => (sc.id === updated.id ? updated : sc))
          }))
        }))
      };
    });
  }

  private async pollOnce(executionRunId: string): Promise<void> {
    try {
      const status = await this.executeAndMonitorUseCase.fetchStatus(executionRunId);
      this.executionStatus.set(status);

      const liveReport = await this.executeAndMonitorUseCase.fetchReport(executionRunId);
      this.report.set(liveReport);

      if (status.status === 'COMPLETED' || status.status === 'FAILED') {
        this.stopPolling();
        this.isExecuting.set(false);
      }
    } catch (err) {
      this.stopPolling();
      this.isExecuting.set(false);
      this.errorMessage.set(this.extractErrorMessage(err, 'Erreur lors du suivi d’exécution Selenium.'));
    }
  }

  private stopPolling(): void {
    if (this.pollingTimer !== null) {
      clearInterval(this.pollingTimer);
      this.pollingTimer = null;
    }
  }

  private extractErrorMessage(err: unknown, fallback: string): string {
    if (typeof err === 'object' && err !== null) {
      const maybeHttp = err as { error?: { message?: string }; message?: string };
      if (maybeHttp.error?.message) return maybeHttp.error.message;
      if (maybeHttp.message) return maybeHttp.message;
    }
    return fallback;
  }
}
