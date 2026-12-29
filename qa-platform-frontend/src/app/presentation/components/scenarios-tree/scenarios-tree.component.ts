import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BrowserType } from '../../../domain/models/execution-report.model';
import { ScenarioCampaign, TestScenario, TestStep } from '../../../domain/models/scenario-campaign.model';
import { GeneratedTestDataset, StepInputValue } from '../../../domain/models/test-data.model';

export interface LaunchSeleniumRequestEvent {
  browserType: BrowserType;
  headless: boolean;
  selectedScenarioIds: string[];
}

export interface ApplyTestDatasetEvent {
  scenarioId: string;
  stepInputs: StepInputValue[];
}

@Component({
  selector: 'app-scenarios-tree',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './scenarios-tree.component.html',
  styleUrl: './scenarios-tree.component.css'
})
export class ScenariosTreeComponent implements OnChanges {
  @Input({ required: true }) campaign!: ScenarioCampaign;
  @Input() isExecuting = false;
  @Input() datasetsByScenario: Record<string, GeneratedTestDataset[]> = {};
  @Input() generatingDataForScenarioId: string | null = null;
  @Input() applyingDataForScenarioId: string | null = null;

  @Output() readonly runTests = new EventEmitter<LaunchSeleniumRequestEvent>();
  @Output() readonly generateRandomData = new EventEmitter<string>();
  @Output() readonly applyDataset = new EventEmitter<ApplyTestDatasetEvent>();

  selectedBrowser: BrowserType = 'CHROME';
  headless = true;
  readonly selectedIds = signal<Set<string>>(new Set());

  private editableInputs: Record<string, Record<number, string>> = {};

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['campaign'] && this.campaign) {
      this.syncEditableInputsFromCampaign();
    }
  }

  get totalScenariosCount(): number {
    return this.campaign.pages.reduce(
      (acc, p) => acc + p.features.reduce((fAcc, f) => fAcc + f.scenarios.length, 0),
      0
    );
  }

  toggleScenarioSelection(scenarioId: string): void {
    this.selectedIds.update((current) => {
      const next = new Set(current);
      if (next.has(scenarioId)) {
        next.delete(scenarioId);
      } else {
        next.add(scenarioId);
      }
      return next;
    });
  }

  isSelected(scenarioId: string): boolean {
    return this.selectedIds().has(scenarioId);
  }

  getEditableSteps(scenario: TestScenario): TestStep[] {
    return scenario.steps.filter((s) =>
      ['TYPE', 'SELECT', 'NAVIGATE'].includes(s.actionType.toUpperCase())
    );
  }

  getStepInputValue(scenarioId: string, step: TestStep): string {
    return this.editableInputs[scenarioId]?.[step.stepOrder] ?? step.inputData;
  }

  onStepInputChange(scenarioId: string, stepOrder: number, value: string): void {
    if (!this.editableInputs[scenarioId]) {
      this.editableInputs[scenarioId] = {};
    }
    this.editableInputs[scenarioId][stepOrder] = value;
  }

  getDatasetsForScenario(scenarioId: string): GeneratedTestDataset[] {
    return this.datasetsByScenario[scenarioId] ?? [];
  }

  onInsertDataset(scenario: TestScenario): void {
    const steps = this.getEditableSteps(scenario);
    const stepInputs: StepInputValue[] = steps.map((step) => ({
      stepOrder: step.stepOrder,
      locatorValue: step.locatorValue,
      inputData: this.getStepInputValue(scenario.id, step)
    }));
    this.applyDataset.emit({ scenarioId: scenario.id, stepInputs });
  }

  onGenerateRandomAi(scenarioId: string): void {
    this.generateRandomData.emit(scenarioId);
  }

  onInsertGeneratedDataset(scenario: TestScenario, dataset: GeneratedTestDataset): void {
    if (!this.editableInputs[scenario.id]) {
      this.editableInputs[scenario.id] = {};
    }
    for (const item of dataset.stepInputs) {
      this.editableInputs[scenario.id][item.stepOrder] = item.inputData;
    }
    this.applyDataset.emit({
      scenarioId: scenario.id,
      stepInputs: dataset.stepInputs
    });
  }

  triggerExecution(): void {
    this.runTests.emit({
      browserType: this.selectedBrowser,
      headless: this.headless,
      selectedScenarioIds: Array.from(this.selectedIds())
    });
  }

  private syncEditableInputsFromCampaign(): void {
    const map: Record<string, Record<number, string>> = {};
    for (const page of this.campaign.pages) {
      for (const feature of page.features) {
        for (const sc of feature.scenarios) {
          map[sc.id] = {};
          for (const step of sc.steps) {
            map[sc.id][step.stepOrder] = step.inputData;
          }
        }
      }
    }
    this.editableInputs = map;
  }
}
