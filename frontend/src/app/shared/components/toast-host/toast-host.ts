import { Component, computed, inject } from '@angular/core';
import { I18nService } from '../../../core/i18n/i18n.service';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../icon/icon';

@Component({
  selector: 'app-toast-host',
  imports: [Icon],
  template: `
    <div class="toast-host" aria-live="polite">
      @for (toast of toasts(); track toast.id) {
        <div class="toast" [class]="'toast toast--' + toast.kind">
          <app-icon
            [name]="toast.kind === 'error' ? 'warning' : toast.kind === 'success' ? 'check' : 'info'"
            [size]="17"
          />
          <span>{{ toast.text }}</span>
          <button
            class="toast__close"
            type="button"
            (click)="dismiss(toast.id)"
            [attr.aria-label]="closeLabel()"
          >
            <app-icon name="close" [size]="15" />
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastHost {
  private readonly service = inject(ToastService);
  private readonly i18n = inject(I18nService);

  protected readonly toasts = this.service.toasts;
  protected readonly closeLabel = computed(() => this.i18n.msgs().toast.close);

  protected dismiss(id: number): void {
    this.service.dismiss(id);
  }
}
