# TestValues — Library Review & Improvement Plan

Review of `io.github.bjornvdlaan:testvalues` at version 0.1.1 (branch `master`, commit `5a5ce29`).

Overall: the library has a clear, well-scoped idea, a pleasant fluent API, good Javadoc coverage, and a solid test suite for its size. The issues below are grouped by priority: **P0** (correctness bugs that can produce wrong values or crashes today), **P1** (API/documentation consistency), **P2** (robustness and features), and **P3** (build, CI, and project hygiene).

---

## P0 — Correctness bugs

### 1. `RandomSource` captures a `ThreadLocalRandom` instance statically
`RandomSource.INSTANCE = ThreadLocalRandom.current()` (`RandomSource.java:7`) stores the instance returned for whichever thread happens to initialize the class. The JDK documentation is explicit that `ThreadLocalRandom` must be used as `ThreadLocalRandom.current().nextX(...)` on every call and never shared across threads: a thread that uses a captured instance without calling `current()` itself has an uninitialized per-thread seed, producing correlated or identical "random" sequences across threads. Any test suite running with JUnit parallel execution hits this.

**Fix:** make `RandomSource` expose methods (or a `current()` accessor) that call `ThreadLocalRandom.current()` on every use, and replace all `RandomSource.INSTANCE.nextX(...)` call sites. This also makes the unused `RandomSource.get()` meaningful or removable.

Related dead code: `TestString` declares its own `private static final Random random = ThreadLocalRandom.current()` (`TestString.java:24`) that is never used — same anti-pattern, should just be deleted along with the now-unused imports.

### 2. `TestNumber.anyLong(bound)` and `anyPositiveLong()` can return negative values
Both use `Math.abs(nextLong())` (`TestNumber.java:88, 112`). `Math.abs(Long.MIN_VALUE)` is still negative, so `anyLong(bound)` can return a negative number and `anyPositiveLong()` can return `Long.MIN_VALUE`. `% bound` also introduces modulo bias.

**Fix:** use `ThreadLocalRandom.current().nextLong(bound)` / `nextLong(1, Long.MAX_VALUE)`. Also note the naming inconsistency: `anyPositiveInt()` returns `>= 1` but `anyPositiveLong()` is documented as `>= 0` — align both to `>= 1` (or add `anyNonNegative*` variants).

### 3. `TestNumber.anyLong(min, max)` is biased and can breach its bounds
`min + (long) (nextDouble() * (max - min))` (`TestNumber.java:103`) loses precision for ranges wider than 2^53, produces non-uniform values, overflows on `max - min` for extreme ranges, and in edge cases double rounding can land exactly on `max` (violating the documented exclusive bound).

**Fix:** `ThreadLocalRandom.current().nextLong(min, max)`.

### 4. `TestNumber.anyInt(min, max)` overflows on wide ranges
`nextInt(max - min) + min` (`TestNumber.java:50`) throws `IllegalArgumentException: bound must be positive` when `max - min` overflows (e.g. `anyInt(-2_000_000_000, 2_000_000_000)`).

**Fix:** `ThreadLocalRandom.current().nextInt(min, max)` handles the full range correctly.

### 5. `TestDateTime.anyLocalDate(min, max)` never returns `max` despite documenting it as inclusive
The Javadoc promises an inclusive upper bound, but the implementation delegates to `anyLong(minDay, maxDay)` which is exclusive (`TestDateTime.java:42`). `anyPastLocalDate()` therefore never returns today, and `anyFutureLocalDate()` never returns 2030-12-31.

**Fix:** use `maxDay + 1`, and add a boundary test.

### 6. `StringConstraints.get()` crashes with a confusing error when prefix/suffix exceed the length budget
`get()` computes `anyInt(minLength - prefix - suffix, maxLength - prefix - suffix + 1)` (`TestString.java:256`). With e.g. `exactLength(3).prefix("user_")` this produces a negative length and throws `NegativeArraySizeException` (or `IllegalArgumentException` from `anyInt`) with no hint about the real problem. There is also no validation that `minLength <= maxLength` or that lengths are non-negative.

**Fix:** validate constraints in `get()` (or in the setters) and throw `IllegalArgumentException` with a message naming the conflicting settings. Document that prefix/suffix count toward the total length.

### 7. Default context is rebuilt on every static call
`TestValues.anyOf(...)`/`anyNullableOf(...)` call `getDefaultContext()`, which constructs a brand-new context with ~25 registrations per invocation (`TestValues.java:53, 104, 256`), even though the `DEFAULT_CONTEXT` field already holds one.

**Fix:** use `DEFAULT_CONTEXT` in the static methods. This is both a performance fix and a consistency fix (`builderWithDefaults()` already parents onto the singleton).

---

## P1 — API design & documentation consistency

### 8. README documents methods that do not exist
The README (and `llms.txt`) must be brought in line with the actual API — this is the first thing a new user hits:

| README claims | Reality |
|---|---|
| `TestValues.anyOfThese("PENDING", ...)` | Does not exist; the varargs overload is `TestValues.anyOf(T...)` |
| `TestValues.anyListOf(5, 10, String.class)` | Only exists as `TestCollection.anyListOf(...)` |
| `TestValues.anySetOf(3, 7, Integer.class)` | Does not exist anywhere |
| `TestValues.anyMapOf(10, String.class, Integer.class)` | Only exists on `TestValuesContext` |
| `context.anyListOf(List.class, OrderLine.class, 1, 5)` | Context method is `anyCollectionOf(collectionClass, elementClass, min, max)`; there is no public `anyListOf` on the context |

**Fix (recommended direction):** add the missing convenience methods rather than shrinking the docs — `TestValues.anyListOf/anySetOf/anyMapOf` delegating to the default context, and public `anyListOf`/`anySetOf` on `TestValuesContext`. Then fix the remaining README snippets, add generics to the raw-typed examples (`List names` → `List<String> names`), and replace the `<version>`/`VERSION` placeholders with the real version. Sync `llms.txt` (it still says 0.1.0).

### 9. `anyOf(Class<T>)` vs `anyOf(T...)` overload is a trap
`TestValues.anyOf(String.class)` resolves to the generator overload, but `anyOf(someClass1, someClass2)` resolves to varargs and returns a `Class`. Users passing a single `Class` object *intending* the varargs behavior silently get a generated value instead.

**Fix:** rename the varargs overload to `anyOfThese(T...)` — which is what the README already calls it — and deprecate `anyOf(T...)`.

### 10. `TestValuesContext` is mutable after construction and not thread-safe
`register`, `unregister`, and `registerCollectionFactory` are public on the context itself (`TestValuesContext.java:54-98`), undermining the builder and making shared contexts (the documented pattern: a static company-wide context) unsafe under parallel test execution — plain `HashMap` mutation from multiple threads is a data race.

**Fix:** make built contexts immutable — move all mutation to `TestValuesContextBuilder`, make `register`/`unregister`/`registerCollectionFactory` on the context package-private (used only by the builder) or deprecate-then-remove. If runtime mutation must stay, switch to `ConcurrentHashMap`.

### 11. Redundant double lookup in `anyOf`
`anyOf` calls `hasGenerator(type)` (walks the parent chain) and then `getGenerator(type)` (walks it again) (`TestValuesContext.java:150-155`). Same pattern in `anyCollectionOf`. Call `getGenerator` once and null-check.

### 12. Misleading error message and gaps in collection support
- `anyCollectionOf` throws "No **generator** registered for type X" when what is missing is a **collection factory** (`TestValuesContext.java:200`).
- `anyMapOf` hardcodes `HashMap`, has no min/max-size variant, and keeps a redundant `usedKeys` set (`map.containsKey` suffices).
- Default factories cover only `List`/`ArrayList`/`Set`/`HashSet`; consider `Collection`, `LinkedList`, `TreeSet`, `LinkedHashSet`, `Deque`.
- Javadoc typo in `registerCollectionFactory`: `{@code List<?}}` (`TestValuesContext.java:87`).

### 13. Decide the fate of `TestObject` as public API
`TestObject` is package-private yet has full public-style Javadoc and its own test class, and its `with("fieldName", value)` override mechanism is genuinely useful. Either promote it to public API (ideally surfaced as something like `context.anyOf(User.class, overrides)` or a `TestValues.builderOf(User.class)`) or strip the public-facing docs. If promoted, replace stringly-typed field names or clearly document the refactoring hazard.

---

## P2 — Robustness & features

### 14. Reflection engine (`TestObject`) robustness
- **Cyclic graphs cause `StackOverflowError`:** a class with a field of its own type (or an A→B→A cycle) recurses infinitely through `populateFields` → `context.anyOf`. Add a recursion-depth limit or cycle detection with a clear error.
- **Nondeterministic constructor selection:** `getDeclaredConstructors()[0]` is unspecified order (existing TODO at `TestObject.java:93`). Prefer the canonical record constructor, then the constructor with the most parameters (or fewest — but pick a rule and document it).
- **`populateFields` overwrites constructor-set state:** after constructing via an args constructor, every non-final field is re-randomized, bypassing constructor validation (existing TODO at `TestObject.java:105`). Only field-populate when the no-arg constructor path was used.
- **Field overrides fail on records:** `Field.set` on a record's final fields throws in Java 17. Either construct records through the canonical constructor with overrides mapped to parameters, or reject overrides on records with a clear message.
- **Error handling:** `catch (Exception e) → RuntimeException` loses the failure mode. Introduce a dedicated `TestValuesException` with actionable messages ("no generator registered for X, encountered while generating field `user.address`").

### 15. Widen built-in type coverage
Missing default generators that users will expect: `BigDecimal`, `BigInteger`, `LocalTime`, `ZonedDateTime`, `OffsetDateTime`, `Duration`, `Period`, `Year`, `YearMonth`. Also:
- `Character` default only produces A–Z (`TestValues.java:270`) — at least document this, or use a broader printable set.
- `TestDateTime.anyLocalDateTime()` only generates days 1–28 and seconds are always 0 (`TestDateTime.java:70-71`); generate via a random epoch-second instead.
- `TestDateTime.anyInstant()` depends on the system default time zone — use `ZoneOffset.UTC` or random epoch millis so results don't vary by machine.

### 16. Complete the `StringConstraints` builder
The `CharSet` enum defines `ALPHABETIC`, `LOWERCASE`, `UPPERCASE`, `SPECIAL`, and `ALL`, but the builder only exposes `alphanumeric()` and `numeric()`. Add the missing shorthand methods plus a general `charSet(CharSet)` / `chars(String)` escape hatch.

### 17. Failure reproducibility (without abandoning the no-seeding philosophy)
The README's stance against seeding is coherent, but today a randomly failing test gives the user no way to see *which* values failed. Two philosophy-compatible options:
- Log or record generated values per test (e.g. an optional JUnit 5 extension that reports the values generated during a failed test).
- An opt-in reproduction hook (`-Dtestvalues.seed=...`) that is *only* meant for replaying a failure locally — document it as a debugging aid, not a default. At minimum, add a README section on "what to do when a test fails randomly".

### 18. Input validation on public entry points
`anyNullableOf` accepts probabilities outside [0,1]; `register(null, ...)` NPEs later instead of at call time; `anyListOf(min, max, ...)` with `min > max` fails inside `anyInt` with a generic message. Validate at the boundary with parameter-named messages.

---

## P3 — Build, CI & project hygiene

### 19. CI does not run on pull requests
`publish.yml` builds only on push to `master` and on release. Add a `ci.yml` that runs `./gradlew build` on `pull_request` and pushes to all branches, ideally as a matrix over JDK 17 and 21.

### 20. Dependency & toolchain updates
- JUnit BOM 5.9.1 (2022) → 5.11+; AssertJ 3.25.1 → 3.27+; Gradle wrapper 8.8 → 8.14+.
- Replace `sourceCompatibility`/`targetCompatibility` with the Gradle Java toolchain (`languageVersion = JavaLanguageVersion.of(17)`).
- Add `Automatic-Module-Name` (`io.github.bjornvdlaan.testvalues`) to the jar manifest for JPMS consumers.
- Consider Dependabot/Renovate for automated updates.

### 21. Static analysis & coverage
Add ErrorProne or SpotBugs (either would have flagged the `Math.abs(nextLong())` bug) and JaCoCo with a modest coverage gate. Enable `javadoc` doclint so Javadoc typos fail the build.

### 22. Release & docs hygiene
- Add a `CHANGELOG.md` (Keep a Changelog format) and start tagging releases against it.
- Add badges (Maven Central version, CI status, javadoc.io) to the README.
- Keep `llms.txt` version/content in sync with releases — or generate it.
- Add a short `CONTRIBUTING.md`.

---

## Suggested execution order

| Phase | Scope | Items |
|---|---|---|
| 1 | Correctness release (0.1.2) | 1–7, plus regression tests for each |
| 2 | API/docs alignment (0.2.0) | 8–13 (deprecations for renamed/removed methods) |
| 3 | Robustness & features (0.3.0) | 14–18 |
| 4 | Continuous | 19–22 (CI first — do this alongside Phase 1) |

Phase 1 is safe to ship immediately: every item is a behavior bug fix with no intended API change. Phase 2 contains the only breaking-ish changes (`anyOf(T...)` rename, context immutability) and should follow a deprecation cycle since the library is already on Maven Central.
