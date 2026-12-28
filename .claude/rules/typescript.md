---
paths:
  - "blablakar-web/**/*.ts"
---

# TypeScript style

`make format` takes care of the layout. These are the conventions that it does not check. The
[web client guide](../../docs/technical/web-client.md) has the structure and the design rules of the SPA.

## Types

- Do not use `any`. Use `unknown` for a value that you do not know, such as the error of a `catch`, and check it with
  `instanceof` or a type guard before you read it.
- Do not silence the compiler with `!`, `as` or `@ts-ignore`. Handle the missing value, as you do with NullAway in Java.
  `as` is fine in a test, such as `fixture.nativeElement as HTMLElement`.
- Let the compiler infer the type of local variables. Write the return type of the public methods of a service.
- Use an `interface` for the shape of an object, and `type` for unions.
- Use a union of texts instead of an `enum`: `type Theme = 'light' | 'dark'`.
- Give each state its own type in a union, instead of one object with many optional fields. End its `switch` with a
  `never` check, so that a new case does not compile until you handle it:

  ```typescript
  default: {
    const unhandled: never = state;
    throw new Error(`Unhandled state: ${JSON.stringify(unhandled)}`);
  }
  ```

## Values

- Use `const`, and never `var`. Mark as `readonly` every field that is not assigned again, and the fields of the
  interfaces.
- Do not change the objects and arrays that you receive. Return a copy: `[...trips, trip]`.
- Use `===`. Use `??` for a default value, because `||` also replaces `0` and `''`.
- Use `undefined` for a value that is missing. Use `null` only where the API or a library does.

## Functions and modules

- Return early for each error, and keep the successful path last and without nesting.
- Use `async` and `await` instead of chains of `then`. Do not leave a promise without `await` or a `catch`.
- Use named exports, not `default`. Import types that have no value with `import type`.
- Import from the file that has the class. Do not add `index.ts` files that only export others.

## Names and comments

- Name files in kebab case after what they contain, without the type of the class: `create-vehicle.ts` has
  `CreateVehicle`, and `vehicle-api.ts` has `VehicleApi`.
- Do not start interfaces with `I`, or private fields with `_`.
- Write everything in English. Comment only what the code cannot say, such as the reason for a decision.
