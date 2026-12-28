import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from '../../../generated/api/model/api-error';

/** What to tell the user about a request that failed. */
export interface ApiFailure {
  /** The message of the whole request. It is empty when only some fields are wrong. */
  message: string;
  /** The message of each wrong field, by its path in the request, such as `origin.latitude`. */
  fields: Record<string, string>;
}

/** The message of each business error that a page expects. */
export type BusinessMessages = Partial<Record<ApiError.TypeEnum, string>>;

const NO_CONNECTION = 'We cannot reach Blablakar. Check your connection and try again.';
const UNEXPECTED = 'Something went wrong on our side. Try again in a few minutes.';

export function toApiFailure(error: unknown, messages: BusinessMessages = {}): ApiFailure {
  if (!(error instanceof HttpErrorResponse)) {
    return { message: UNEXPECTED, fields: {} };
  }
  if (error.status === 0) {
    return { message: NO_CONNECTION, fields: {} };
  }
  const body = error.error as ApiError | null;
  if (error.status !== 400 || !body?.type) {
    return { message: UNEXPECTED, fields: {} };
  }
  const fields = body.error ?? {};
  const hasFields = Object.keys(fields).length > 0;
  return { message: hasFields ? '' : (messages[body.type] ?? body.reason), fields };
}
