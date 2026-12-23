# Changelog

## [Unreleased]

### Added

- Add kubeconform and dart analyze linters. [#19](https://github.com/totakke/bosslint/pull/19)

## [0.11.192] - 2026-12-16

### Added

- Add Ruff linter. [#12](https://github.com/totakke/bosslint/pull/12)
- Add install-hook command to install a Git pre-commit hook. [#13](https://github.com/totakke/bosslint/pull/13)
- Load project configuration from .bosslint/config.edn. [#17](https://github.com/totakke/bosslint/pull/17)

### Changed

- Use tools.deps.edn instead of tools.deps. [#11](https://github.com/totakke/bosslint/pull/11)
- Use JGit instead of the git command. [#16](https://github.com/totakke/bosslint/pull/16)

### Fixed

- Fix jsonlint and sql-lint ignoring lint results. [#14](https://github.com/totakke/bosslint/pull/14)
- Skip commitlint when no commit range is specified. [#15](https://github.com/totakke/bosslint/pull/15)
- Fix kubeval and dartanalyzer ignoring lint results. [#18](https://github.com/totakke/bosslint/pull/18)

## [0.10.159] - 2026-09-12

### Added

- Add `:staged` ref to check only Git-staged files. [#9](https://github.com/totakke/bosslint/pull/9)

### Changed

- ansible-lint: scope to Ansible YAML by path with include/exclude. [#7](https://github.com/totakke/bosslint/pull/7)
- Update dependencies and CI actions. [#8](https://github.com/totakke/bosslint/pull/8)

### Removed

- Remove prebuilt binary for macOS amd64 (Intel).

## [0.9.146] - 2026-02-28

### Added

- Add dclint (Docker Compose Linter) linter. [#5](https://github.com/totakke/bosslint/pull/5)

### Fixed

- Update CI actions and Clojure CLI versions. [#6](https://github.com/totakke/bosslint/pull/6)

## [0.8.137] - 2025-05-31

### Added

- Add commitlint linter. [#3](https://github.com/totakke/bosslint/pull/3)

### Changed

- Change a build fn from `native-image` to `bin`. [b52412a](https://github.com/totakke/bosslint/commit/b52412a)

## [0.7.130] - 2025-03-02

### Added

- Add dotenv-linter linter. [a65ad21](https://github.com/totakke/bosslint/commit/a65ad21)
- eastwood: support options in a config. [647e4c1](https://github.com/totakke/bosslint/commit/647e4c1)
- cljfmt: support standalone cli. [93834f6](https://github.com/totakke/bosslint/commit/93834f6)
- Add ansible-lint linter. [8c931a2](https://github.com/totakke/bosslint/commit/8c931a2)

### Fixed

- Tweak Dockerfile regexp. [a518aab](https://github.com/totakke/bosslint/commit/a518aab)
- eastwood: replace project detection of clojure and leiningen. [b56de96](https://github.com/totakke/bosslint/commit/b56de96)
- tflint: fix file options. [9780488](https://github.com/totakke/bosslint/commit/9780488)

## [0.6.120] - 2025-02-15

### Changed

- Use tools.build to build a binary. ([4ef2c8d](https://github.com/totakke/bosslint/commit/4ef2c8d))
  - Change versioning to `MAJOR.MINOR.COMMITS`.

### Fixed

- Add missing CSS type. ([d72eba2](https://github.com/totakke/bosslint/commit/d72eba2))

## [0.6.0] - 2025-02-08

### Added

- Add shellcheck linter. ([c3dfd4d](https://github.com/totakke/bosslint/commit/c3dfd4d))
- Add actionlint linter ([a38293e](https://github.com/totakke/bosslint/commit/a38293e))
- Add cljstyle linter ([e3ca7bb](https://github.com/totakke/bosslint/commit/e3ca7bb))

### Changed

- Print official linter names. ([c8da9d0](https://github.com/totakke/bosslint/commit/c8da9d0))
- Allow both a linter key and a linter name for `-l` option. ([9a24621](https://github.com/totakke/bosslint/commit/9a24621))
- Add `$XDG_CONFIG_HOME/bosslint/config.edn` to config candidates. ([2f0c35f](https://github.com/totakke/bosslint/commit/2f0c35f))

## [0.5.0] - 2025-01-06

### Added

- Add an option `-C/--directory` to change working directory. ([1d5c123](https://github.com/totakke/bosslint/commit/1d5c123))
- Consider exit codes of linter executions. ([145810f](https://github.com/totakke/bosslint/commit/145810f))

### Changed

- Use `clojure.java.process` instead of `clojure.java.shell`. ([7b84acf](https://github.com/totakke/bosslint/commit/7b84acf))

### Fixed

- Fix clojure aliases on eastwood run. ([4750a14](https://github.com/totakke/bosslint/commit/4750a14))
- eastwood: use only aliases having :extra-paths. ([5d12519](https://github.com/totakke/bosslint/commit/5d12519))
- eastwood: fix run in a subdirectory. ([e216feb](https://github.com/totakke/bosslint/commit/e216feb))

## [0.4.1] - 2024-10-06

### Added

- Add `:disabled?` config. ([bdf5d1c](https://github.com/totakke/bosslint/commit/bdf5d1c))

### Fixed

- Return an error when unknown ref is supplied. ([37134e1](https://github.com/totakke/bosslint/commit/37134e1))
- Fix cljfmt group. ([fac5ed0](https://github.com/totakke/bosslint/commit/fac5ed0))

## [0.4.0] - 2023-03-28

### Added

- Add markdownlint linter. ([7da0a60](https://github.com/totakke/bosslint/commit/7da0a60))
- Add sql-lint linter. ([ece062d](https://github.com/totakke/bosslint/commit/ece062d))

## [0.3.0] - 2021-09-26

### Added

- Add tflint linter. ([d57bed9](https://github.com/totakke/bosslint/commit/d57bed9))
- Add kubeval linter. ([e982151](https://github.com/totakke/bosslint/commit/e982151))
- Add jsonlint linter. ([669111e](https://github.com/totakke/bosslint/commit/669111e))

### Fixed

- Fix cljfmt args. ([372fc22](https://github.com/totakke/bosslint/commit/372fc22))

## [0.2.1] - 2020-03-28

### Fixed

- Fix path->ns. ([e2a2e68](https://github.com/totakke/bosslint/commit/e2a2e68))
- Sort linters alphabetically. ([8c2f799](https://github.com/totakke/bosslint/commit/8c2f799))

## [0.2.0] - 2020-03-20

### Added

- Add dartanalyzer linter. ([6e8f2d5](https://github.com/totakke/bosslint/commit/6e8f2d5))
- Add yamllint linter. ([c4664d5](https://github.com/totakke/bosslint/commit/c4664d5))

### Changed

- Support diff between two commits. ([c1019b5](https://github.com/totakke/bosslint/commit/c1019b5))

## [0.1.0] - 2020-03-15

First release.

[Unreleased]: https://github.com/totakke/bosslint/compare/v0.11.192...HEAD
[0.11.192]: https://github.com/totakke/bosslint/compare/v0.10.159...v0.11.192
[0.10.159]: https://github.com/totakke/bosslint/compare/v0.9.146...v0.10.159
[0.9.146]: https://github.com/totakke/bosslint/compare/v0.8.137...v0.9.146
[0.8.137]: https://github.com/totakke/bosslint/compare/v0.7.130...v0.8.137
[0.7.130]: https://github.com/totakke/bosslint/compare/v0.6.120...v0.7.130
[0.6.120]: https://github.com/totakke/bosslint/compare/v0.6.0...v0.6.120
[0.6.0]: https://github.com/totakke/bosslint/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/totakke/bosslint/compare/v0.4.1...v0.5.0
[0.4.1]: https://github.com/totakke/bosslint/compare/0.4.0...v0.4.1
[0.4.0]: https://github.com/totakke/bosslint/compare/0.3.0...0.4.0
[0.3.0]: https://github.com/totakke/bosslint/compare/0.2.1...0.3.0
[0.2.1]: https://github.com/totakke/bosslint/compare/0.2.0...0.2.1
[0.2.0]: https://github.com/totakke/bosslint/compare/0.1.0...0.2.0
[0.1.0]: https://github.com/totakke/bosslint/compare/b32d91e...0.1.0
