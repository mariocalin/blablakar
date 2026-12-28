import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { VehicleCard } from '../../components/vehicle-card/vehicle-card';
import { VehicleApi } from '../../data/vehicle-api';

@Component({
  imports: [
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressBarModule,
    RouterLink,
    VehicleCard,
  ],
  selector: 'app-vehicle-list-page',
  styleUrl: './vehicle-list-page.css',
  templateUrl: './vehicle-list-page.html',
})
export class VehicleListPage {
  private readonly vehicleApi = inject(VehicleApi);

  protected readonly vehicles = rxResource({ stream: () => this.vehicleApi.findMine() });
}
