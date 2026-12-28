import { ComponentFixture } from '@angular/core/testing';

/** Writes in the input of a label, as the user does. */
export function write<T>(fixture: ComponentFixture<T>, label: string, value: string): void {
  const input = field(fixture, label).querySelector('input');
  if (!input) {
    throw new Error(`The field ${label} has no input`);
  }
  input.value = value;
  input.dispatchEvent(new Event('input'));
}

export async function submit<T>(fixture: ComponentFixture<T>): Promise<void> {
  const page = fixture.nativeElement as HTMLElement;
  page.querySelector('form')?.dispatchEvent(new Event('submit', { cancelable: true }));
  await fixture.whenStable();
}

export function errorOf<T>(fixture: ComponentFixture<T>, label: string): string | undefined {
  return field(fixture, label).querySelector('mat-error')?.textContent?.trim();
}

export function alertOf<T>(fixture: ComponentFixture<T>): string | undefined {
  const page = fixture.nativeElement as HTMLElement;
  return page.querySelector('[role="alert"]')?.textContent?.trim();
}

function field<T>(fixture: ComponentFixture<T>, label: string): Element {
  const page = fixture.nativeElement as HTMLElement;
  const found = [...page.querySelectorAll('mat-form-field')].find((element) =>
    element.querySelector('mat-label')?.textContent?.startsWith(label),
  );
  if (!found) {
    throw new Error(`There is no field ${label}`);
  }
  return found;
}
