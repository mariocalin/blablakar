import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  imports: [MatButtonModule, RouterLink],
  selector: 'app-not-found-page',
  template: `
    <div class="form-page">
      <h1>This road goes nowhere</h1>
      <p>The page does not exist, or its address has changed.</p>
      <p><a matButton="filled" routerLink="/">Go to the home page</a></p>
    </div>
  `,
})
export class NotFoundPage {}
