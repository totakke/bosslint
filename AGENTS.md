# Bosslint Development Guide for AI Agents

## Build & Test Commands

```sh
# Run all tests
clojure -X:test

# Build native binary (clean + uberjar + native-image, requires $GRAALVM_HOME)
clojure -T:build bin

# Individual build steps
clojure -T:build clean
clojure -T:build uber         # produces target/bosslint.jar
clojure -T:build native-image # requires $GRAALVM_HOME
```

The project uses Clojure CLI tools (`deps.edn`) with `tools.build`. There is no
separate lint or format command — the project itself is the linter runner.

## Adding a New Linter

1. Create `src/bosslint/linter/<name>.clj` with a `deflinter` form. `lint` must
   return `:success`, `:warning`, `:error`, or `nil` (skipped)
2. Require the new namespace in `src/bosslint/main.clj`'s ns form
3. If it handles a new file type, add the regex→keyword to `path-type-pairs` in
   `linter.clj`
4. Update `example/config.edn`

## Code Style

- Formatted with cljfmt (config in `.cljfmt.edn`, notably custom indent for
  `deflinter`)
- Snake_case filenames map to kebab-case namespace segments (e.g.,
  `clj_kondo.clj` → `bosslint.linter.clj-kondo`)
