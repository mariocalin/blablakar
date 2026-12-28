import { Service } from '@angular/core';

const STORAGE_KEY = 'blablakar.vehicles';

/** The ids of the vehicles created in this browser. Delete it when the API lists the vehicles. */
@Service()
export class KnownVehicles {
  ids(): string[] {
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored ? stored.split(',') : [];
  }

  remember(id: string): void {
    localStorage.setItem(STORAGE_KEY, [...this.ids(), id].join(','));
  }
}
