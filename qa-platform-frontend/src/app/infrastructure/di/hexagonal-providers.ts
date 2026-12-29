import { HttpClient } from '@angular/common/http';
import {EnvironmentInjector, InjectionToken, Provider, inject, runInInjectionContext} from '@angular/core';
import { AuthFacade } from '../../application/facades/auth.facade';
import { QaWorkflowFacade } from '../../application/facades/qa-workflow.facade';
import { AuthenticateUserUseCase } from '../../application/use-cases/authenticate-user.usecase';
import { ExecuteAndMonitorUseCase } from '../../application/use-cases/execute-and-monitor.usecase';
import { ExportReportUseCase } from '../../application/use-cases/export-report.usecase';
import { GenerateCampaignUseCase } from '../../application/use-cases/generate-campaign.usecase';
import { ManageBillingUseCase } from '../../application/use-cases/manage-billing.usecase';
import { ManageTestDataUseCase } from '../../application/use-cases/manage-test-data.usecase';
import { AuthGatewayPort } from '../../domain/ports/auth-gateway.port';
import { BillingGatewayPort } from '../../domain/ports/billing-gateway.port';
import { ExecutionReportGatewayPort } from '../../domain/ports/execution-report-gateway.port';
import { FileDownloadPort } from '../../domain/ports/file-download.port';
import { ScenarioGatewayPort } from '../../domain/ports/scenario-gateway.port';
import { BrowserFileDownloadAdapter } from '../adapters/browser-file-download.adapter';
import { HttpAuthGatewayAdapter } from '../adapters/http-auth-gateway.adapter';
import { HttpBillingGatewayAdapter } from '../adapters/http-billing-gateway.adapter';
import { HttpExecutionReportGatewayAdapter } from '../adapters/http-execution-report-gateway.adapter';
import { HttpScenarioGatewayAdapter } from '../adapters/http-scenario-gateway.adapter';
import { AuthSessionStore } from '../storage/auth-session.store';

export const AUTH_GATEWAY_PORT = new InjectionToken<AuthGatewayPort>('AUTH_GATEWAY_PORT');
export const BILLING_GATEWAY_PORT = new InjectionToken<BillingGatewayPort>('BILLING_GATEWAY_PORT');
export const SCENARIO_GATEWAY_PORT = new InjectionToken<ScenarioGatewayPort>('SCENARIO_GATEWAY_PORT');
export const EXECUTION_REPORT_GATEWAY_PORT = new InjectionToken<ExecutionReportGatewayPort>(
  'EXECUTION_REPORT_GATEWAY_PORT'
);
export const FILE_DOWNLOAD_PORT = new InjectionToken<FileDownloadPort>('FILE_DOWNLOAD_PORT');

export function provideHexagonalArchitecture(): Provider[] {
  return [
    { provide: AuthSessionStore, useFactory: () => new AuthSessionStore() },
    {
      provide: AUTH_GATEWAY_PORT,
      useFactory: (http: HttpClient) => new HttpAuthGatewayAdapter(http),
      deps: [HttpClient]
    },
    {
      provide: BILLING_GATEWAY_PORT,
      useFactory: (http: HttpClient) => new HttpBillingGatewayAdapter(http),
      deps: [HttpClient]
    },
    {
      provide: SCENARIO_GATEWAY_PORT,
      useFactory: (http: HttpClient) => new HttpScenarioGatewayAdapter(http),
      deps: [HttpClient]
    },
    {
      provide: EXECUTION_REPORT_GATEWAY_PORT,
      useFactory: (http: HttpClient) => new HttpExecutionReportGatewayAdapter(http),
      deps: [HttpClient]
    },
    {
      provide: FILE_DOWNLOAD_PORT,
      useFactory: () => new BrowserFileDownloadAdapter()
    },
    {
      provide: AuthenticateUserUseCase,
      useFactory: (port: AuthGatewayPort) => new AuthenticateUserUseCase(port),
      deps: [AUTH_GATEWAY_PORT]
    },
    {
      provide: ManageBillingUseCase,
      useFactory: (port: BillingGatewayPort) => new ManageBillingUseCase(port),
      deps: [BILLING_GATEWAY_PORT]
    },
    {
      provide: GenerateCampaignUseCase,
      useFactory: (port: ScenarioGatewayPort) => new GenerateCampaignUseCase(port),
      deps: [SCENARIO_GATEWAY_PORT]
    },
    {
      provide: ManageTestDataUseCase,
      useFactory: (port: ScenarioGatewayPort) => new ManageTestDataUseCase(port),
      deps: [SCENARIO_GATEWAY_PORT]
    },
    {
      provide: ExecuteAndMonitorUseCase,
      useFactory: (port: ExecutionReportGatewayPort) => new ExecuteAndMonitorUseCase(port),
      deps: [EXECUTION_REPORT_GATEWAY_PORT]
    },
    {
      provide: ExportReportUseCase,
      useFactory: (reportPort: ExecutionReportGatewayPort, downloadPort: FileDownloadPort) =>
        new ExportReportUseCase(reportPort, downloadPort),
      deps: [EXECUTION_REPORT_GATEWAY_PORT, FILE_DOWNLOAD_PORT]
    },
    {
      provide: AuthFacade,
      useFactory: () => {
        const envInjector = inject(EnvironmentInjector);
        return runInInjectionContext(envInjector, () => new AuthFacade());
      }
    },
    {
      provide: QaWorkflowFacade,
      useFactory: (
        generateUc: GenerateCampaignUseCase,
        testDataUc: ManageTestDataUseCase,
        billingUc: ManageBillingUseCase,
        executeUc: ExecuteAndMonitorUseCase,
        exportUc: ExportReportUseCase
      ) => new QaWorkflowFacade(generateUc, testDataUc, billingUc, executeUc, exportUc),
      deps: [
        GenerateCampaignUseCase,
        ManageTestDataUseCase,
        ManageBillingUseCase,
        ExecuteAndMonitorUseCase,
        ExportReportUseCase
      ]
    }
  ];
}