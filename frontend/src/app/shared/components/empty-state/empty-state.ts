import { Component, input } from '@angular/core';
import { Icon, type IconName } from '../icon/icon';

@Component({
  selector: 'app-empty-state',
  imports: [Icon],
  template: `
    <div class="empty">
      <span class="empty__icon"><app-icon [name]="icon()" [size]="22" /></span>
      <p class="empty__title">{{ title() }}</p>
      <p class="empty__text">{{ text() }}</p>
      <ng-content />
    </div>
  `,
})
export class EmptyState {
  readonly title = input.required<string>();
  readonly text = input('');
  readonly icon = input<IconName>('info');
}
