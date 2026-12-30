# Free vs Pro

| Pro use case | Free approach used here | Trade-offs | Example location |
| --- | --- | --- | --- |
| Vaadin CRUD | Standard `Grid`, `FormLayout`, `Binder`, `SplitLayout`, and service callbacks | More hand-written wiring, but clearer ownership and easier customization | `ui.views.TicketsView`, `ui.components.crud.TicketForm` |
| Vaadin Dashboard | Responsive layouts, KPI cards, and composed panels | No packaged dashboard designer or widget framework | `ui.views.DashboardView`, `ui.components.dashboard` |
| Vaadin Charts | CSS/HTML/SVG chart primitives, documented coverage matrix, and future free JS wrapper strategy | No built-in Highcharts feature parity; advanced interactions, financial charts, export, and large datasets need deliberate custom code or an open-source chart library | `ui.views.ChartExampleView`, `ui.components.charts`, `docs/chart-strategy.md` |
| Vaadin Grid Pro | Standard `Grid` with filters, badges, details rows, and buffered Binder editing | Supports validated single-row save/cancel; no spreadsheet navigation, fill handle, or bulk cell editing | `ui.components.grid.TicketPatternGrid` |
| Vaadin Confirm Dialog | Standard `Dialog` with explicit cancel and confirm buttons | The wrapper provides the focused two-action flow used by this kit | `ui.components.FreeConfirmDialog`, `ui.views.TicketsView` |
| Vaadin TestBench | Spring tests and future Playwright browser tests | Less Vaadin-specific API support; more responsibility for selectors and fixtures | `src/test`, roadmap Playwright setup |

The running comparison matrix is available at `/component-catalog`.
