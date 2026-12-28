import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { Session } from '../../../core/auth/session';
import { TripCard } from '../../../shared/trip-card/trip-card';

@Component({
  imports: [MatButtonModule, MatIconModule, RouterLink, TripCard],
  selector: 'app-home-page',
  styleUrl: './home-page.css',
  templateUrl: './home-page.html',
})
export class HomePage {
  protected readonly isLoggedIn = inject(Session).isLoggedIn;
}
