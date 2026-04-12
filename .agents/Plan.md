# Krid Plan

## Vision
Build `Krid` as a Jetpack Compose library for highly customizable activity grids:
- GitHub-style contribution charts
- LeetCode-like study streak views
- Habit tracker cards
- Dense monthly consistency boards

The library should be reusable in any Compose app while the sample app acts as a live playground for tuning layout, colors, labels, and data density.

## Core Goals
- Compose-only rendering API with sane defaults.
- Flexible layout engine that keeps blocks uniform and aligned.
- Support for rows/columns, weekday labels, month labels, legends, and optional headers/summary stats.
- Stable data model that can represent arbitrary intensities and dates.
- Sample app with interactive controls for rapid iteration.

## Non-Goals For Initial Slice
- Backend analytics pipeline
- Remote data sync
- Full design-system packaging for long-term package hosting
- Desktop/iOS targets

## Proposed Architecture
### Modules
- `:krid`
  Reusable library code, models, rendering, defaults, tests.
- `:app`
  Playground/demo app using `:krid`.

### Library Layers
- `model`
  Dates, intensity/value model, axis labels, range selection, summary info.
- `layout`
  Data-to-grid transforms, label bucketing, cell sizing logic.
- `ui`
  Public composables, default styles, legends, cards, debug overlays.
- `debug`
  Optional lightweight logs/hooks for layout inspection.

## Public API Direction
- `KridGrid(...)`
  Base heatmap/activity graph composable.
- `KridCard(...)`
  Optional higher-level card wrapper for title, streak, legend, and metadata.
- `KridGridState`
  Selection/hover/focus/scroll-ready state holder for future expansion.
- `KridStyle`
  Visual customization object.
- `KridAxisStyle`
  Label and legend configuration.
- `KridCell`
  Render-ready cell model with date, level, and optional payload.

## Layout Principles
- Cell size should derive from available width/height and target row/column counts.
- Inter-cell spacing should scale with cell size or clamp to configured bounds.
- Month labels should align to their first visible column when possible.
- Axis labels should reserve space explicitly instead of overlapping the grid.
- Uniform cell sizing must win over decorative extras.

## Sample App Direction
- A playground screen with:
  - graph preset picker
  - sliders for cell size, spacing, corner radius, border width
  - toggles for month labels, weekday labels, legend, card chrome
  - palette controls
  - sample dataset presets based on the shared reference images
- Compose previews for multiple presets.

## Logging / Debugging
- Keep logging optional.
- Add debug logs around layout calculations and config changes only.
- If Timber is added later, keep it sample-app scoped unless a library-level debug abstraction is justified.

## Testing Strategy
- Unit tests for data bucketing and layout calculations.
- Compose screenshot or semantics tests later for key presets.
- Manual verification in sample app for narrow/wide and small/large datasets.

## Initial Execution Order
1. Create repo collaboration scaffolding.
2. Add `:krid` library module.
3. Implement first-pass grid models, styles, and renderer.
4. Replace hello-world app with a playground screen.
5. Verify build and refine checklist.

## Open Decisions
- Keep module name as `krid` and artifact name later as `krid`.
- Start without third-party color picker dependency unless the built-in sliders become too limiting.
- Keep logging lightweight until behavior justifies Timber.
- Use JitPack as the first public distribution path, then revisit a longer-term package host later.
