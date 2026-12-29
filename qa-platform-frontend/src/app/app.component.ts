import { Component } from '@angular/core';
import { QaDashboardPageComponent } from './presentation/pages/qa-dashboard-page/qa-dashboard-page.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [QaDashboardPageComponent],
  template: `<app-qa-dashboard-page />`
})
export class AppComponent {}
