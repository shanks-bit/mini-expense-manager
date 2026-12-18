# Mini Expense Manager

A small full-stack expense tracker built with React + TypeScript, Java 17 / Spring Boot, and an H2 in-memory database.

## Features

- Add expenses manually (date, amount, vendor, description).
- Automatically categorize vendors using vendor-to-category rules.
- Import multiple expenses from CSV.
- Flag an expense when its amount is strictly greater than 3 times the average of the other expenses in its category.
- Dashboard: monthly category totals, top five vendors, anomaly count and anomaly list.

## Run with Docker (recommended)

Prerequisites: Docker Desktop with Docker Compose.

```bash
docker compose up --build
```

Then open:
- UI: http://localhost:5173
- API: http://localhost:8080/api/expenses
- H2 Console: http://localhost:8080/h2-console

H2 Console connection settings:
- JDBC URL: `jdbc:h2:mem:expenses`
- User Name: `sa`
- Password: leave blank

Stop with `docker compose down`.

## Run locally

### Backend
Prerequisites: Java 17+ and Maven.

```bash
cd backend
mvn spring-boot:run
```

The application uses H2 in-memory by default. No database server or separate database installation is required.

### Frontend
Prerequisites: Node.js 20+.

```bash
cd frontend
npm install
npm run dev
```

The Vite development server runs at http://localhost:5173 and proxies `/api` to `http://localhost:8080`.

## CSV format

The first row must be a header. Required columns:

```csv
date,amount,vendor,description
2026-12-01,450,Swiggy,Dinner
2026-12-02,120,Uber,Auto ride
```

Dates use ISO format `yyyy-MM-dd`. Amounts must be positive decimal numbers. Header names are case-insensitive; `vendor_name` is also accepted instead of `vendor`. Invalid rows are skipped and reported in the import response.

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/expenses` | List expenses |
| POST | `/api/expenses` | Add one expense |
| POST | `/api/expenses/import` | Upload CSV (`multipart/form-data`, field `file`) |
| GET | `/api/dashboard?month=2026-12` | Monthly summary, top vendors, anomalies |
| GET | `/api/rules` | List vendor rules |
| POST | `/api/rules` | Create/update a vendor rule |

Example expense JSON:

```json
{
  "date": "2026-12-01",
  "amount": 450.00,
  "vendor": "Swiggy",
  "description": "Dinner"
}
```

## Assumptions and design note

1. Vendor matching is case-insensitive and uses a normalized exact vendor-name match; unknown vendors are categorized as `Other`.
2. Rules are stored separately and can be added or updated through `POST /api/rules`.
3. Anomaly detection compares an expense with the average of other expenses in its category, excluding the expense itself.
4. A category with no other expense has no baseline, so its expense is not flagged.
5. The threshold is strict: an amount must be greater than (not equal to) 3 times the peer average.
6. Category is stored on each expense as a snapshot so later rule changes do not silently rewrite history.
7. CSV import validates each row independently, saves valid rows, and returns row-level errors.
8. Monthly category totals and top vendors use the selected month; anomaly list/count cover all saved expenses.
9. H2 is used as an in-memory database to keep setup simple. All data is reset when the Spring Boot process stops.
10. Authentication, pagination, currency conversion, and fuzzy vendor matching are out of scope.

## Design Note

Vendor rules are stored separately and matched case-insensitively against normalized vendor names; unknown vendors fall back to `Other`.
The same categorization service is used for manual entry and CSV import.
An anomaly is flagged when its amount is strictly greater than three times the average of other expenses in its category.
The current expense is excluded from its comparison average so it cannot inflate its own baseline.
Expenses store the resolved category as a snapshot, while vendor rules remain independently editable.
H2 stores expenses and vendor rules in memory, avoiding a separate database installation.
CSV rows are validated independently, allowing valid rows to be imported while returning errors for invalid rows.
Monthly category totals and top vendors use the selected month; anomaly reporting scans all expenses.
The trade-off is that data disappears when the application restarts; persistent storage is not required for this assignment.
