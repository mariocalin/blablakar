---
paths:
  - "blablakar-web/src/**"
---

# Angular style

The [web client guide](../../docs/technical/web-client.md) says where each class goes and how the SPA works. This is how
to write it with Angular 22. Many examples on the internet are for older versions: if you have doubts, read
`blablakar-web/node_modules/@angular/core/resources/best-practices.md`, which comes with the installed version.

## Do not write the old way

| Do not write                                      | Write                                           |
|---------------------------------------------------|-------------------------------------------------|
| `standalone: true`, `NgModule`                    | Nothing: components are standalone              |
| `ChangeDetectionStrategy.OnPush`                  | Nothing: it is the default                      |
| `@Injectable({ providedIn: 'root' })`             | `@Service()`                                    |
| `constructor(private readonly api: VehicleApi)`   | `private readonly api = inject(VehicleApi)`     |
| `@Input()`, `@Output()`, `@ViewChild()`           | `input()`, `output()`, `viewChild()`            |
| `@HostBinding()`, `@HostListener()`               | The `host` object of the decorator              |
| `*ngIf`, `*ngFor`, `*ngSwitch`                    | `@if`, `@for`, `@switch`                        |
| `ngClass`, `ngStyle`                              | `[class.name]`, `[style.name]`                  |
| `CommonModule`                                    | Only what the template uses, such as `DatePipe` |
| `FormGroup`, `ngModel`                            | A signal form, from `@angular/forms/signals`    |
| `withFetch()`, class interceptors                 | Nothing, and an `HttpInterceptorFn`             |

## Components

- Give each component one job. A page loads the data and sends the actions. The components in it get the data with
  `input()` and tell what the user did with `output()`.
- Mark as `protected` the members that only the template uses, and as `readonly` every signal, `input()` and `output()`.
- Use `input.required()` when the component makes no sense without the value.

## State

- Calculate what depends on other signals with `computed()`. Do not copy it to another signal.
- Do not use `effect()` to change signals. Use it only for things outside Angular, such as `localStorage`. For a value
  that depends on another one and that the user can also change, use `linkedSignal()`.
- Change a signal with `set` or `update` and a new object. Angular does not see a change inside the same object.
- A service that shares a signal keeps it private, and gives the others `asReadonly()`.

## Data

- Read with `rxResource` and the generated client, and show its states in the template: loading, error, empty and
  with data. `value()` throws when the resource has an error, so check `hasValue()` first.
- Write with the generated client, without a resource. `rxResource` cancels a request when its signals
  change, so it is not safe for a `POST`.
- If you subscribe in a component, add `takeUntilDestroyed()`. Do not subscribe inside another `subscribe`.

## Templates

- Keep the logic in `computed()`, not in the template.
- Track the items of `@for` by their id: `@for (trip of trips(); track trip.id)`. Add `@empty` when a list can be empty.
- Do not use `[innerHTML]` or `bypassSecurityTrust...` with data of the API or of the user.

## Accessibility

- Use the element for the job: `<button>` for an action, `<a routerLink>` to open a page. Do not put a `(click)` on a
  `<div>`.
- Give each input a `<label>`, link its error with `aria-describedby`, and announce the errors of the form with
  `role="alert"`.
- Everything works with the keyboard, and the colors meet WCAG AA. Give each route a `title`.

## Tests

- Name each test with a sentence that states the behavior: `it('shows the error of the license plate')`.
- Look for elements as the user does, by their text or their label, not by a CSS class. Do not test private members.
- Wait with `await fixture.whenStable()`. Set the inputs with `fixture.componentRef.setInput(...)`.
- Test a service of `data` with `provideHttpClientTesting()`, and call `verify()` at the end.
