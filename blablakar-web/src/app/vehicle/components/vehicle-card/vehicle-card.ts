import { Component, computed, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

/** More icons than these do not fit in one line, and nobody would count them. */
const MAX_ICONS = 8;

/** A vehicle as its passengers see it when they look for it: the model, the license plate and the seats. */
@Component({
  imports: [MatIconModule],
  selector: 'app-vehicle-card',
  styleUrl: './vehicle-card.css',
  templateUrl: './vehicle-card.html',
})
export class VehicleCard {
  readonly model = input('');
  /** It can be incomplete, while the user writes it. */
  readonly licensePlate = input('');
  readonly seats = input<number | null>(null);

  protected readonly country = computed(() => this.licensePlate().slice(0, 2).toUpperCase());
  protected readonly plateNumber = computed(() => this.licensePlate().slice(2, 9).toUpperCase());
  protected readonly passengers = computed(() => {
    const count = Math.min(Math.floor(this.seats() ?? 0), MAX_ICONS);
    return Array.from({ length: Math.max(count, 0) }, (_, index) => index);
  });
}
