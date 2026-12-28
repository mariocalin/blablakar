import { Component } from '@angular/core';

/** The brand: a K made of roads that meet, with the destination at the end of one, and the name. */
@Component({
  selector: 'app-logo',
  styleUrl: './logo.css',
  template: `
    <img src="favicon.svg" alt="" width="36" height="36" />
    <span>Blablakar</span>
  `,
})
export class Logo {}
