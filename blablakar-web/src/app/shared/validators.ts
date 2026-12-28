import { SchemaPath, validate } from '@angular/forms/signals';

/** The API rejects the texts that only have spaces, and `required` accepts them. */
export function notBlank(path: SchemaPath<string>, message: string): void {
  validate(path, ({ value }) => (value().trim() === '' ? { kind: 'blank', message } : undefined));
}

export function wholeNumberFromOne(path: SchemaPath<number | null>, message: string): void {
  validate(path, ({ value }) => {
    const number = value();
    const isValid = number === null || (Number.isInteger(number) && number >= 1);
    return isValid ? undefined : { kind: 'wholeNumberFromOne', message };
  });
}
