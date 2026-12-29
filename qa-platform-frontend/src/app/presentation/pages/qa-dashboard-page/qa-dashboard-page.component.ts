import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { environment } from '../../../../environments/environment';
import { AuthFacade } from '../../../application/facades/auth.facade';
import { QaWorkflowFacade } from '../../../application/facades/qa-workflow.facade';
import { GenerateCampaignInput } from '../../../domain/models/ai-config.model';
import { BillingCurrency } from '../../../domain/models/billing.model';
import { ExportFormat } from '../../../domain/models/execution-report.model';
import { AiLaunchFormComponent } from '../../components/ai-launch-form/ai-launch-form.component';
import { ExecutionResultsTableComponent } from '../../components/execution-results-table/execution-results-table.component';
import {
  EmailLoginEvent,
  EmailRegisterEvent,
  GoogleAuthEvent,
  LoginScreenComponent
} from '../../components/login-screen/login-screen.component';
import { PaymentPageComponent } from '../../components/payment-page/payment-page.component';
import {
  ApplyTestDatasetEvent,
  LaunchSeleniumRequestEvent,
  ScenariosTreeComponent
} from '../../components/scenarios-tree/scenarios-tree.component';

@Component({
  selector: 'app-qa-dashboard-page',
  standalone: true,
  imports: [
    CommonModule,
    LoginScreenComponent,
    PaymentPageComponent,
    AiLaunchFormComponent,
    ScenariosTreeComponent,
    ExecutionResultsTableComponent
  ],
  templateUrl: './qa-dashboard-page.component.html',
  styleUrl: './qa-dashboard-page.component.css'
})
export class QaDashboardPageComponent implements OnInit, OnDestroy {
  constructor(
    readonly authFacade: AuthFacade,
    readonly facade: QaWorkflowFacade
  ) {}

  ngOnInit(): void {
    const loc = this.authFacade.detectDefaultLocale();
    const session = this.authFacade.session();
    const currency = (session?.preferredCurrency as BillingCurrency) ?? loc.currency;
    void this.facade.initializeContext(environment.defaultProjectId, currency);
  }

  ngOnDestroy(): void {
    this.facade.dispose();
  }

  async onLogin(event: EmailLoginEvent): Promise<void> {
    await this.authFacade.login(event.email, event.password);
    if (this.authFacade.isAuthenticated()) {
      await this.facade.loadQuota(environment.defaultProjectId);
    }
  }

  async onRegister(event: EmailRegisterEvent): Promise<void> {
    await this.authFacade.register(event.email, event.password, event.fullName);
    if (this.authFacade.isAuthenticated()) {
      await this.facade.loadQuota(environment.defaultProjectId);
    }
  }

  async onGoogleAuth(event: GoogleAuthEvent): Promise<void> {
    await this.authFacade.loginWithGoogle(event.idToken, event.fallbackEmail, event.fallbackName);
    if (this.authFacade.isAuthenticated()) {
      await this.facade.loadQuota(environment.defaultProjectId);
    }
  }

  onLogout(): void {
    this.authFacade.logout();
  }

  onSubmitCampaign(input: GenerateCampaignInput): void {
    void this.facade.submitCampaign(input);
  }

  onGenerateRandomData(scenarioId: string): void {
    void this.facade.generateRandomTestData(scenarioId);
  }

  onApplyDataset(event: ApplyTestDatasetEvent): void {
    void this.facade.applyTestDataset(event.scenarioId, event.stepInputs);
  }

  onRunSelenium(event: LaunchSeleniumRequestEvent): void {
    void this.facade.launchSeleniumExecution(
      event.browserType,
      event.headless,
      event.selectedScenarioIds
    );
  }

  onExportReport(format: ExportFormat): void {
    void this.facade.exportReport(format);
  }

  onOpenBilling(): void {
    void this.facade.openPaymentPreview();
  }

  onCurrencyChanged(currency: BillingCurrency): void {
    void this.facade.changeBillingCurrency(currency);
  }

  onPaymentConfirmed(cardLast4: string): void {
    void this.facade.confirmPaymentAndContinue(cardLast4);
  }

  onPaymentCancelled(): void {
    this.facade.closePaymentView();
  }
}
