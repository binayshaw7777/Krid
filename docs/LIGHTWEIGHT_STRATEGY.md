# Krid Lightweight Strategy

This document is the operational version of the repo README’s lightweight section.

## Goal

Make Krid feel trustworthy:

- small dependency surface
- predictable rendering
- stable API
- easy maintenance
- low friction for adopters

## What “Lightweight” Means Here

Lightweight is not only APK or AAR size.

For Krid, it means:

- minimal runtime dependencies
- no unnecessary transitive baggage
- no hidden global state
- no surprise background work
- no unstable API churn after release
- no sample-only behavior leaking into library code

## Current Good Decisions

- dedicated `:krid` library module
- sample app split into `:app`
- immutable-style public models
- no logging framework dependency in runtime
- no image or networking dependencies
- no DI or codegen dependency pressure

## Risks To Watch

### Public API sprawl

Risk:
- adding too many one-off parameters directly to composables

Mitigation:
- prefer grouped style/config objects
- keep defaults centralized

### Compose recomposition overhead

Risk:
- unstable models or excessive work inside composition

Mitigation:
- preserve immutable models
- keep computed grid data cached
- audit parameters for stability

### Dependency creep

Risk:
- demo conveniences accidentally move into runtime API

Mitigation:
- sample-only dependencies stay in `:app`
- publishing / verification tooling stays outside runtime

### Publishing without compatibility discipline

Risk:
- breaking downstream apps after first release

Mitigation:
- enable ABI validation before 1.0.0
- document versioning policy

## Recommended Tooling Plan

### Now

- GitHub issue forms
- Dependabot config
- `SECURITY.md`
- strong README

### Before public publish

- ABI validation
- CI build verification
- release checklist
- signing and publishing config

### After adoption starts

- visual regression coverage
- benchmarks if rendering gets more complex
- release notes automation
- security advisory workflow

## Nice-To-Have, Not Yet

- `kotlinx.collections.immutable`
- custom benchmark module
- screenshot testing setup
- lint checks specific to API surface

Each of these should be added only if a measurable problem appears.

## Recommendation

For the next phase, the highest-leverage changes are:

1. tighten the public API surface
2. add ABI validation
3. add CI verification
4. prepare lightweight JitPack release metadata and tagged build flow
5. keep the sample app expressive without bloating the library
