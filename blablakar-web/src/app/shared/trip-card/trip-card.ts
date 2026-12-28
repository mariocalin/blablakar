import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

/** A trip as the people who look for a seat understand it: from where, to where, when and the seats. */
@Component({
  imports: [DatePipe],
  selector: 'app-trip-card',
  styleUrl: './trip-card.css',
  templateUrl: './trip-card.html',
})
export class TripCard {
  readonly name = input('');
  readonly origin = input('');
  readonly destination = input('');
  /** In the format of the API, or as the input of a form writes it. */
  readonly date = input('');
  readonly seats = input<number | null>(null);
}
