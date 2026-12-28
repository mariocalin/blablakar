import { HttpErrorResponse } from '@angular/common/http';
import { toApiFailure } from './api-failure';

describe('toApiFailure', () => {
  function badRequest(type: string, error: Record<string, string> = {}): HttpErrorResponse {
    return new HttpErrorResponse({ status: 400, error: { type, reason: 'The reason', error } });
  }

  it('gives the message of each wrong field', () => {
    const fields = { username: 'size must be between 5 and 24' };

    expect(toApiFailure(badRequest('WRONG_PARAMETERS', fields))).toEqual({ message: '', fields });
  });

  it('gives the message of the page for a business error', () => {
    const failure = toApiFailure(badRequest('DATE_IS_PAST'), { DATE_IS_PAST: 'Too late' });

    expect(failure.message).toBe('Too late');
  });

  it('gives the reason of the API for a business error that the page does not expect', () => {
    expect(toApiFailure(badRequest('DATE_IS_PAST')).message).toBe('The reason');
  });

  it('says that there is no connection', () => {
    expect(toApiFailure(new HttpErrorResponse({ status: 0 })).message).toContain('connection');
  });

  it('gives a general message for an unexpected error', () => {
    expect(toApiFailure(new HttpErrorResponse({ status: 500 })).message).toContain('went wrong');
  });
});
