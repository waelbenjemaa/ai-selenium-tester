import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output, signal, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { environment } from '../../../../environments/environment';
import {
  AI_MODEL_CATALOG,
  AiModelOption,
  GenerateCampaignInput
} from '../../../domain/models/ai-config.model';
import { QuotaUsage } from '../../../domain/models/quota-usage.model';

@Component({
  selector: 'app-ai-launch-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './ai-launch-form.component.html',
  styleUrl: './ai-launch-form.component.css'
})
export class AiLaunchFormComponent {
  @Input() isLoading = false;
  @Input() quotaUsage: QuotaUsage | null = null;
  @Output() readonly submitted = new EventEmitter<GenerateCampaignInput>();

  readonly modelOptions: readonly AiModelOption[] = AI_MODEL_CATALOG;
  readonly showApiKey = signal(false);
  
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.group({
    targetUrl: ['', [Validators.required, Validators.pattern(/^https?:\/\/.+/)]],
    selectedModelIndex: [0, [Validators.required]],
    usePlatformFallbackKey: [false],
    userApiKey: ['', [Validators.required]]
  });
 

  get isFallbackSelected(): boolean {
    return Boolean(this.form.controls.usePlatformFallbackKey.value);
  }

  onFallbackToggle(): void {
    const useFallback = this.isFallbackSelected;
    const keyControl = this.form.controls.userApiKey;
    if (useFallback) {
      keyControl.setValue('');
      keyControl.clearValidators();
      keyControl.disable();
    } else {
      keyControl.enable();
      keyControl.setValidators([Validators.required]);
    }
    keyControl.updateValueAndValidity();
  }

  toggleApiKeyVisibility(): void {
    this.showApiKey.update((v) => !v);
  }

  onSubmit(): void {
    if (this.form.invalid || this.isLoading) {
      this.form.markAllAsTouched();
      return;
    }
    const idx = Number(this.form.controls.selectedModelIndex.value ?? 0);
    const selectedModel = this.modelOptions[idx] ?? this.modelOptions[0];
    const useFallback = this.isFallbackSelected;

    this.submitted.emit({
      projectId: environment.defaultProjectId,
      targetUrl: this.form.controls.targetUrl.value ?? '',
      aiProvider: selectedModel.provider,
      modelName: selectedModel.modelName,
      usePlatformFallbackKey: useFallback,
      userApiKey: useFallback ? null : (this.form.controls.userApiKey.value ?? null)
    });
  }
}
