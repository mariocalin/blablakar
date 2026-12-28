import { FieldTree, ValidationError } from '@angular/forms/signals';
import { ApiFailure } from '../core/api/api-failure';

/** The errors that the API found in the fields, for the form to show them next to each input. */
export function toFieldErrors(
  failure: ApiFailure,
  fields: Record<string, FieldTree<unknown>>,
): ValidationError.WithFieldTree[] {
  return Object.entries(failure.fields)
    .filter(([path]) => path in fields)
    .map(([path, message]) => ({ kind: 'api', message, fieldTree: fields[path] }));
}

/** The message of the whole form: the one of the API, or the errors of fields that it does not show. */
export function toFormMessage(
  failure: ApiFailure,
  fields: Record<string, FieldTree<unknown>>,
): string {
  const hidden = Object.entries(failure.fields).filter(([path]) => !(path in fields));
  return [failure.message, ...hidden.map(([path, message]) => `${path}: ${message}`)]
    .filter((message) => message !== '')
    .join('. ');
}

export function focusFirstError(form: FieldTree<unknown>): void {
  form().errorSummary().at(0)?.fieldTree().focusBoundControl();
}
