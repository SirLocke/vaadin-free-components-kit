# Component Strategy

## Stay With Basic Vaadin Components

Use standard Vaadin components when the interaction is common, accessible, and easy to express with composition. Prefer `Grid`, `FormLayout`, `Binder`, `Dialog`, `SplitLayout`, `Tabs`, `Details`, and standard layout components before creating custom abstractions.

## Build Small Custom Components

Build custom Java components when the same UI pattern appears in multiple examples or when a small wrapper teaches a reusable approach. Good candidates are status badges, KPI cards, empty states, form shells, toolbar patterns, and simple metric visualizations.

Custom components should have a narrow API, minimal styling assumptions, and no hidden persistence or security behavior.

## Wrap Open-Source JavaScript Libraries

Wrap a free JavaScript library when the browser already has a mature solution and implementing it in Java would create needless maintenance. Charts, rich text editors, advanced calendars, and spreadsheet-like controls may fall into this category.

Before wrapping a library, check license compatibility, bundle size, accessibility, maintenance health, theming, and whether server-side Vaadin integration will remain understandable.

## Chart Component Strategy

Use three tiers for chart examples:

- CSS/HTML for simple business metrics such as bars, columns, donuts, bullet indicators, heatmaps, and timelines.
- Custom SVG for small trend, area, scatter, statistical, gauge, and waterfall patterns.
- A free JavaScript wrapper only when the chart family needs a real plotting engine, such as financial charts, treemaps, large heatmaps, or interactive Gantt charts.

Every chart example should document which Vaadin Charts use case it replaces, what it deliberately does not replace, and where paying for Vaadin Charts may still be more economical.

## Design Mode Strategy

The `Turn on design` button demonstrates how a written design spec can become theme tokens without changing business code. The current example maps the root-level `DESIGN.md` commerce design into a single UI class and CSS variable overrides.

This is intentionally simple:

- The design document remains the source of intent.
- CSS variables are the implementation boundary.
- The app can switch visual direction without touching services, repositories, or domain classes.
- The toggle styles Vaadin buttons, forms, grids, cards, badges, and chart primitives so teams can see how reusable components respond to a design system.
- Future versions can replace the hard-coded demo class with generated design tokens from `DESIGN.md`.

## Pay For Vaadin Pro When It Is Worth It

Vaadin Pro may still be worth paying for when a commercial component materially reduces delivery risk, gives the team support coverage, or avoids maintaining complex UI behavior in-house. This kit is not anti-commercial software; it is a practical option for teams that need free-first examples.
