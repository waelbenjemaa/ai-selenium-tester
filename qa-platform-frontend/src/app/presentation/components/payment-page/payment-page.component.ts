import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  BillingCurrency,
  BillingQuote,
  CURRENCY_OPTIONS
} from '../../../domain/models/billing.model';

@Component({
  selector: 'app-payment-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payment-page.component.html',
  styleUrl: './payment-page.component.css'
})
export class PaymentPageComponent {
  @Input({ required: true }) quote!: BillingQuote;
  @Input() selectedCurrency: BillingCurrency = 'EUR';
  @Input() isPaying = false;

  @Output() readonly currencyChanged = new EventEmitter<BillingCurrency>();
  @Output() readonly paymentConfirmed = new EventEmitter<string>();
  @Output() readonly cancelled = new EventEmitter<void>();

  readonly currencies = CURRENCY_OPTIONS;

  cardHolder = '';
  cardNumber = '4242 4242 4242 4242';
  expiry = '12/28';
  cvc = '123';

  onCurrencySelect(next: BillingCurrency): void {
    this.currencyChanged.emit(next);
  }

  onPay(): void {
    if (this.isPaying) return;
    const digits = this.cardNumber.replace(/\D/g, '');
    const last4 = digits.length >= 4 ? digits.slice(-4) : '4242';
    this.paymentConfirmed.emit(last4);
  }

  onCancel(): void {
    this.cancelled.emit();
  }
}
