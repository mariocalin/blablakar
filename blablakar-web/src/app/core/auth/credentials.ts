import { HttpContextToken } from '@angular/common/http';

export interface Credentials {
  email: string;
  password: string;
}

/** The email and the password of a login request. The interceptor sends them with HTTP Basic. */
export const CREDENTIALS = new HttpContextToken<Credentials | null>(() => null);

/** `btoa` only accepts Latin-1 characters, so the text goes as its UTF-8 bytes. */
export function toBasicHeader({ email, password }: Credentials): string {
  const bytes = new TextEncoder().encode(`${email}:${password}`);
  return `Basic ${btoa(String.fromCharCode(...bytes))}`;
}
