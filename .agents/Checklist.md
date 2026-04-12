# Krid Checklist

## Repo Scaffolding
- [x] Create root `AGENTS.md`
- [x] Create `.agents/Rules.md`
- [x] Create `.agents/Plan.md`
- [x] Create `.agents/Checklist.md`
- [x] Create `.agents/skills/` placeholders

## Project Structure
- [x] Add `:krid` library module
- [x] Wire `:app` to depend on `:krid`
- [x] Align package structure for future publishing

## Library Foundation
- [x] Define stable data models for cells, labels, metadata, and styles
- [x] Implement grid layout calculation
- [x] Implement base heatmap renderer
- [x] Implement optional card container
- [ ] Add previews for multiple presets

## Sample App Playground
- [x] Replace starter app UI
- [x] Add preset switcher based on reference inspirations
- [x] Add controls for sizes, spacing, colors, labels, and corners
- [x] Add simple color editing controls
- [x] Add sample summaries and streak metadata

## Verification
- [x] Run project build
- [x] Add first unit tests
- [ ] Review visual consistency on different widths

## JitPack Prep
- [x] Keep `:krid` installable via `publishToMavenLocal`
- [x] Add `jitpack.yml` with Java 17
- [ ] Verify clean JitPack-style build from a fresh Gradle home
- [x] Add JitPack dependency instructions to docs
- [ ] Create and push the release tag
- [ ] Trigger and verify the JitPack build
