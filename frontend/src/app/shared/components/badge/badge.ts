import { Component, input } from '@angular/core';
import type { Tone } from '../../models/labels';

@Component({
  selector: 'app-badge',
  template: `<span class="badge" [class]="'badge badge--' + tone()">{{ label() }}</span>`,
})
export class Badge {
  readonly label = input.required<string>();
  readonly tone = input<Tone>('neutral');
}
