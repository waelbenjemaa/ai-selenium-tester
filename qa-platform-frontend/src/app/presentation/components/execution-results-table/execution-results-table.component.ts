import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import {
  ExecutionStatus,
  ExportFormat,
  TestReport
} from '../../../domain/models/execution-report.model';

@Component({
  selector: 'app-execution-results-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './execution-results-table.component.html',
  styleUrl: './execution-results-table.component.css'
})
export class ExecutionResultsTableComponent {
  @Input() status: ExecutionStatus | null = null;
  @Input() report: TestReport | null = null;
  @Input() isExporting = false;
  @Output() readonly exportRequested = new EventEmitter<ExportFormat>();

  formatInputs(inputs: Record<string, string>): string {
    const entries = Object.entries(inputs ?? {});
    if (entries.length === 0) return '—';
    return entries.map(([k, v]) => `${k}: ${v}`).join(' | ');
  }

  onExport(format: ExportFormat): void {
    this.exportRequested.emit(format);
  }
}
