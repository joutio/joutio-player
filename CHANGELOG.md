## [0.5.0](https://github.com/joutio/joutio-player/compare/v0.4.4...v0.5.0) (2026-12-23)

### ⚠ BREAKING CHANGES

* domain contracts reshaped for the BFF screens; interests and onboarding removed; schema reset (V1 only).

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01SY4koa9iWd37JKs7uutTNQ

### Features

* judge profile, locker, follows and blocks in the service and serve player reads ([8e986f5](https://github.com/joutio/joutio-player/commit/8e986f5fe95c90f66e9ccf9f4f9e9729d4208ece))

## [0.4.4](https://github.com/joutio/joutio-player/compare/v0.4.3...v0.4.4) (2026-12-15)

### Bug Fixes

* **deps:** bump joutio-parent to 0.8.1 ([0808dc2](https://github.com/joutio/joutio-player/commit/0808dc266bc52cec6b15dc3f13a081549f3d6b7d))

## [0.4.3](https://github.com/joutio/joutio-player/compare/v0.4.2...v0.4.3) (2026-12-15)

### Bug Fixes

* **deps:** pin the published domain contracts ([cd0d1d2](https://github.com/joutio/joutio-player/commit/cd0d1d2403bf474e0057446caf7e130f519fd540))

## [0.4.2](https://github.com/joutio/joutio-player/compare/v0.4.1...v0.4.2) (2026-12-15)

### Bug Fixes

* **deps:** bump joutio-parent to 0.8.0 ([70cc519](https://github.com/joutio/joutio-player/commit/70cc5198e22f0ac272f8541e857b62465eb9ec09))

## [0.4.1](https://github.com/joutio/joutio-player/compare/v0.4.0...v0.4.1) (2026-12-14)

### Bug Fixes

* **deps:** bump joutio-parent to 0.6.0 ([d344660](https://github.com/joutio/joutio-player/commit/d3446603fbb7426e7ccf0d7b4f9ec4219ccdc593))

## [0.4.0](https://github.com/joutio/joutio-player/compare/v0.3.1...v0.4.0) (2026-12-10)

### ⚠ BREAKING CHANGES

* **player:** live query updates carry the query record; the read-only event types are removed.

### Features

* **player:** emit the whole player values to their live queries ([89e6681](https://github.com/joutio/joutio-player/commit/89e66813d639550a6eaee4c161639e26e3c51813))

## [0.3.1](https://github.com/joutio/joutio-player/compare/v0.3.0...v0.3.1) (2026-12-09)

### Bug Fixes

* **player:** release the previous pseudonym within the command transaction ([d94d5ef](https://github.com/joutio/joutio-player/commit/d94d5efbadc03d88886673ee2637745c80db8efa))

## [0.3.0](https://github.com/joutio/joutio-player/compare/v0.2.0...v0.3.0) (2026-12-09)

### ⚠ BREAKING CHANGES

* **player:** presence commands and facts are renamed and the connection facts are gone; command, event and served
record fields are value objects (same JSON); the event store must be reset.

### Code Refactoring

* **player:** model the player with value objects and a business-only presence ([6849a5f](https://github.com/joutio/joutio-player/commit/6849a5fcdb134f9e086421649afd0006b20c2057))

## [0.2.0](https://github.com/joutio/joutio-player/compare/v0.1.2...v0.2.0) (2026-12-09)

### ⚠ BREAKING CHANGES

* **player:** model the player aggregates with domain facts

### Bug Fixes

* **deps:** pin the published parent, identity and game contracts ([ce5acf7](https://github.com/joutio/joutio-player/commit/ce5acf7ac780a1c804bb430bc06dc9bb2bced2f3))

### Code Refactoring

* **player:** model the player aggregates with domain facts ([bf757f0](https://github.com/joutio/joutio-player/commit/bf757f0ff4996712c3ca9489b7baea35446aaa56))

## [0.1.2](https://github.com/joutio/joutio-player/compare/v0.1.1...v0.1.2) (2026-12-08)

### Bug Fixes

* **presence:** publish the offline event inside a transaction ([8ae7b5f](https://github.com/joutio/joutio-player/commit/8ae7b5f8d6238da96eb38ab9be76a96a6e2bebee))

## [0.1.1](https://github.com/joutio/joutio-player/compare/v0.1.0...v0.1.1) (2026-12-08)

### Bug Fixes

* **deps:** pin the published domain contracts ([a5dce9a](https://github.com/joutio/joutio-player/commit/a5dce9aec76cd57df237639cda47072419a7b994))

## [0.1.0](https://github.com/joutio/joutio-player/compare/v0.0.3...v0.1.0) (2026-12-08)

### ⚠ BREAKING CHANGES

* **player:** serve the player records and their domain events

### Features

* **player:** serve the player records and their domain events ([5a84a73](https://github.com/joutio/joutio-player/commit/5a84a7391160e439c522430170b5917e13177aa4))

## [0.0.3](https://github.com/joutio/joutio-player/compare/v0.0.2...v0.0.3) (2026-12-03)

### Performance Improvements

* **deps:** bump joutio-parent to 0.0.3 ([e950562](https://github.com/joutio/joutio-player/commit/e950562ccca9f43e9b2eb8e828985eb031a7956a))

## [0.0.2](https://github.com/joutio/joutio-player/compare/v0.0.1...v0.0.2) (2026-12-03)

### Bug Fixes

* **deps:** bump joutio-parent to 0.0.2 ([d57981c](https://github.com/joutio/joutio-player/commit/d57981c1d79eb579377217dad61effd3b6f4eb11))

## [0.0.1](https://github.com/joutio/joutio-player/compare/v0.0.0...v0.0.1) (2026-12-02)

### Bug Fixes

* first release ([b8b1254](https://github.com/joutio/joutio-player/commit/b8b1254c6194f32d728a62b1543ffb93fbf45d31))
