# Krid Rules

## Product Rules
- Krid is a Compose-first library for flexible activity grids and heatmaps.
- The API must support GitHub-like contribution views, LeetCode-style weekday/month layouts, and stacked habit cards.
- Grid cells must remain visually consistent inside a single rendered graph. If one dimension changes, all cells in that graph must respond coherently.
- Long labels such as month names must not break alignment. Layout must degrade gracefully by resizing, ellipsizing, or reflowing without overlapping cells.
- Customization should be broad but structured: color scales, spacing, corner radius, borders, legends, labels, tooltips/callouts later, orientation, and selection states.
- Sample app screens should expose customization controls so the library can be tuned without code edits.

## Engineering Rules
- `:krid` is a library module and must stay reusable.
- `:app` is a sample/demo app and may depend on `:krid`, but not the other way around.
- Prefer immutable config objects and small composables over huge parameter lists where possible.
- Add logs only where they help debug layout/config/state transitions. Avoid noisy logs during normal rendering.
- Prefer safe defaults and deterministic sample data.
- Avoid unnecessary external dependencies; justify each one.
- Use Compose best practices: state hoisting, stable models, previews, and clear separation between data shaping and rendering.

## Collaboration Rules
- Check `.agents/Checklist.md` before starting work to avoid overlap.
- Record major assumptions in `Plan.md`.
- If parallel agents are used later, assign disjoint ownership by file/module.
- Do not rewrite unrelated user changes.
- Never open or print populated local secret files such as `gradle.publish.properties`, `publish.properties`, `secrets.properties`, or real `.env` files. Only verify their existence or use them indirectly through tooling.

## Quality Rules
- Build before marking a task done when code changed.
- Add tests for layout/data transformation logic when behavior is non-trivial.
- Keep library naming, package structure, and Gradle setup ready for later publishing.
