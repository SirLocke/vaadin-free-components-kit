# Free Components Kit for Vaadin Flow

Open-source Apache 2.0 Vaadin Flow add-on providing pure Flow drop-in alternatives for common Vaadin Pro component use cases without commercial per-seat licenses or phone-home license checks.

## Live Demo, Vaadin Directory & Extended Developer Bundle

- **Vaadin Directory**: [https://vaadin.com/directory/component/free-components-kit-for-vaadin-flow](https://vaadin.com/directory/component/free-components-kit-for-vaadin-flow)
- **Live Demo Application**: [https://vaadin-demo.nilsmahler.de/](https://vaadin-demo.nilsmahler.de/) *(Demo login: `admin` / `admin`)*
- **Extended Commercial Developer Bundle (€79 one-time)**: [https://vaadin-demo.nilsmahler.de/pro-bundle](https://vaadin-demo.nilsmahler.de/pro-bundle) — adds 3 designer CSS token themes (Fintech SaaS, Playful DevTool, Commerce Editorial), the complete Spring Boot + Vaadin 25 starter app (Security, Rate Limiting, Dashboard, Charts, Stepper, Audit Log), Playwright E2E + JUnit test suites, commercial rights for unlimited internal and client projects, and setup documentation as an instant ZIP download.
- **Direct Stripe Checkout (€79 one-time, instant ZIP download)**: [https://buy.stripe.com/4gM7sNamf5zz8LI6w957W00](https://buy.stripe.com/4gM7sNamf5zz8LI6w957W00)

## Screenshots

| Dashboard (Designer Theme) | Dashboard (Standard Lumo) |
| :---: | :---: |
| ![Dashboard view in Fintech SaaS theme](docs/screenshots/design/dashboard.png) | ![Dashboard view in standard Lumo theme](docs/screenshots/noDesign/dashboard.png) |

| CRUD Pattern | Grid Pro Pattern (Inline Editing & Export) |
| :---: | :---: |
| ![CRUD Pattern view with SplitLayout drawer editor](docs/screenshots/design/crud.png) | ![Grid Pro Pattern with inline editing and actions](docs/screenshots/design/grid.png) |

| Chart Pattern (Free SVG/CSS Charts) | Date Range Picker |
| :---: | :---: |
| ![Free Chart Pattern gallery](docs/screenshots/design/chart.png) | ![Date Range Picker with quick presets](docs/screenshots/design/date.png) |

## Included Components (Apache 2.0 Core)

- **`FreeCrud<T>`**: CRUD pattern with SplitLayout drawer and modal dialog modes, integrated Vaadin Binder, delete confirmation, and typed lifecycle events.
- **`FreeGridPro<T>`**: Buffered row inline editing with typed column helpers (`addTextEditColumn`, `addSelectEditColumn`), validation feedback, and live search filtering.
- **`FreeDateRangePicker`**: Dual-date range picker with quick presets (Last 7 Days, Month-to-date, Quarter, Year-to-date).
- **`FreeConfirmDialog`**: Accessible confirmation dialog with Confirm, Reject, and Cancel events.
- **`FreeGridExporter`**: Streaming CSV and Excel (XLSX) export with formula injection escaping directly from standard Vaadin Grid data providers.
- **`FreeUpload`**: Upload helper component with progress display and MIME type validation.
- **`FreeNotificationCenter`**: Bounded notification center component with automatic eviction of oldest entries.

## Compatibility

- Java: `21` (LTS)
- Spring Boot parent: `4.0.7`
- Vaadin Flow BOM: `25.1.8` (patterns compatible with Vaadin 24 LTS)

## Installation

Add the dependency after publishing or installing locally (`./mvnw -B clean install`):

```xml
<dependency>
    <groupId>org.vaadin.addons.sirlocke</groupId>
    <artifactId>vaadin-free-components-kit</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Usage

### FreeCrud

```java
FreeCrud<Customer> crud = new FreeCrud<>(
    Customer.class,
    Customer::new,
    Customer::copy
);

crud.getBinder().forField(nameField).asRequired().bind(Customer::getName, Customer::setName);
crud.addSaveListener(event -> customerService.save(event.getItem()));
crud.addDeleteListener(event -> customerService.delete(event.getItem().getId()));
add(crud);
```

### FreeGridPro

```java
FreeGridPro<Ticket> gridPro = new FreeGridPro<>(Ticket.class, tickets);
gridPro.addTextEditColumn("Title", Ticket::getTitle, Ticket::setTitle);
gridPro.addSelectEditColumn("Status", TicketStatus.class, Ticket::getStatus, Ticket::setStatus, TicketStatus::label);
gridPro.addItemSavedListener(event -> ticketService.save(event.getItem()));
add(gridPro);
```

## Build & Test

```bash
./mvnw -B test
./mvnw -B clean install
```

To build the Vaadin Directory archive (with sources, javadoc, and manifest):

```bash
./mvnw -pl kit -B clean package -Pdirectory -DskipTests
```

## Documentation

- [`docs/component-strategy.md`](docs/component-strategy.md)
- [`docs/free-vs-pro.md`](docs/free-vs-pro.md)
- [`docs/legal-and-trademark.md`](docs/legal-and-trademark.md)

## License & Trademark Disclaimer

Licensed under the **Apache License 2.0** — see [`LICENSE.md`](LICENSE.md).

*Vaadin* is a registered trademark of Vaadin Ltd. This project is an independent open-source library and reference kit and is **not** affiliated with, endorsed by, or sponsored by Vaadin Ltd.
