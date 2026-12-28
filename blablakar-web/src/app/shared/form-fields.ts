import { Provider } from '@angular/core';
import {
  MAT_FORM_FIELD_DEFAULT_OPTIONS,
  MatFormFieldDefaultOptions,
} from '@angular/material/form-field';

const OPTIONS: MatFormFieldDefaultOptions = { appearance: 'outline', subscriptSizing: 'dynamic' };

/**
 * The look of the fields of every form. Each feature provides it in its routes, and not `app.config.ts`,
 * so that the first page does not download the code of the forms.
 */
export function provideFormFields(): Provider {
  return { provide: MAT_FORM_FIELD_DEFAULT_OPTIONS, useValue: OPTIONS };
}
