# Android Development Guidelines

These rules apply to all code changes in this project. Follow the existing project setup and Google's recommended Android architecture. Do not introduce Clean Architecture as a separate architectural pattern unless explicitly requested.

## 1. Architecture and Data Flow

- Follow Google's recommended Android architecture and current Android developer guidance.
- Keep a clear separation of concerns between UI, state holders, and data sources.
- ViewModels must depend on use-case classes and must not depend directly on repositories.
- Use use cases for business operations and logic that benefits from a distinct, reusable boundary. Keep them focused and avoid unnecessary abstractions.
- Follow the project's existing dependency-injection approach and conventions.
- Before changing architecture or data flow, inspect the existing implementation and explain any necessary deviation from these rules.

## 2. Clean, Readable Kotlin

- Code must be exceptionally clean, straightforward, and easy to read.
- Prefer clear names and simple control flow over clever or overly compact code.
- Keep functions and methods as small and focused as reasonably possible. Extract cohesive helper functions when doing so improves readability.
- Avoid long functions, deeply nested conditionals, duplicated logic, unnecessary abstractions, and unrelated refactoring.
- Follow Kotlin conventions and the existing formatting style.
- Add comments only when they explain intent or non-obvious reasoning; do not comment on code that is already self-explanatory.

## 3. Encapsulation and Visibility

- Prefer the narrowest visibility that supports the intended design.
- Make classes, functions, properties, and constructors `private` or `internal` when they do not need to be exposed outside their intended scope.
- Expose public APIs only when they are required by other files, modules, framework entry points, tests, or consumers.
- Do not make declarations public by default. Do not reduce visibility in a way that breaks required access or testability.
- Keep implementation details hidden behind appropriate interfaces or APIs where that improves maintainability.

## 4. Jetpack Compose

- Keep composable functions small, focused, and easy to understand.
- Split complex composables into smaller composables with clear responsibilities.
- Prefer placing each substantial, reusable composable in its own file. Multiple small, closely related composables may share a file when that improves cohesion and readability; avoid splitting files mechanically when it adds clutter.
- Add a useful `@Preview` for each UI composable where a preview is applicable. Keep previews in the same file as the composable, as requested, unless the project has an established convention that requires otherwise.
- Previews should use representative sample state and should not require live network calls or production-only dependencies.
- Follow Compose best practices for state hoisting, stability, recomposition, accessibility, and lifecycle-aware state collection.
- Do not put business logic in composables. Keep UI rendering separate from state-management and domain operations.
- Ensure UI works in both light and dark themes when the app supports both; use theme tokens rather than hardcoded colors.

## 5. Testing

- Every new class containing meaningful logic must have comprehensive unit tests appropriate to its responsibility.
- Cover normal behaviour, edge cases, failure cases, and boundary conditions relevant to the class. Avoid tests that merely duplicate implementation details.
- Add UI tests for composables and user flows where they provide meaningful coverage, especially for interactions, navigation, accessibility, and important UI states.
- Not every trivial stateless composable requires a separate UI test. Use judgement and test the behaviour at the appropriate level.
- Follow the project's existing testing libraries, naming conventions, and test structure.
- Do not claim tests pass unless you actually ran them and verified the result.

## 6. Navigation

- Use the Jetpack Compose Navigation 3 library for navigation, following its official documentation and the version already configured for the project.
- Before implementing navigation, inspect the project's Gradle dependencies and current navigation setup.
- Do not invent Navigation 3 APIs or add/change dependency versions without checking compatibility and project conventions.
- If Navigation 3 is not configured, explain the required dependency and setup before making changes that depend on it.

## 7. Strings and Resources

- Never hardcode user-visible UI strings in Kotlin or composable code.
- Put user-visible strings in the appropriate `res/values/strings.xml` resource file and reference them through the project's established resource-access pattern.
- Add resource entries for new UI text, including labels, button text, content descriptions, empty states, error messages, and accessibility text.
- Use string resources with formatting arguments for dynamic text rather than constructing user-visible sentences directly in code.
- Follow the project's localization conventions. Do not move non-UI developer messages, test fixtures, or technical identifiers into `strings.xml` unless appropriate.

## 8. Inspect Before Editing

- Treat this as an existing codebase, not a blank project.
- Before implementing a task, inspect relevant files, modules, dependencies, and existing patterns.
- Verify that classes, methods, properties, resource IDs, navigation routes, and dependencies exist before using them.
- Identify the files that need to change and provide a concise implementation plan for multi-file tasks.
- Reuse existing code where appropriate. Do not invent project details or create duplicate implementations.
- Make the smallest coherent change that fulfils the request. Do not modify unrelated files.
- If a requirement is ambiguous, a required API cannot be verified, or these rules conflict with the existing code, explain the uncertainty and ask before making a consequential assumption.

## 9. Verification Before Completion

- Run the relevant unit tests and any applicable UI or instrumentation tests.
- Verify that the app builds successfully using the appropriate Gradle task(s) for the project's modules and build variants.
- Inspect the final diff for unintended changes, hardcoded UI strings, visibility issues, missing previews, and missing tests.
- Fix failures caused by the changes before reporting completion, where possible.
- Clearly report the commands run and whether each succeeded. If a task could not be run, state that explicitly; never claim unverified success.
