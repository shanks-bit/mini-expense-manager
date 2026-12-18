# Design Note

Vendor rules are stored separately and matched case-insensitively against normalized vendor names; unknown vendors fall back to `Other`.
The same categorization service is used for manual entry and CSV import.
An anomaly is flagged when its amount is strictly greater than three times the average of other expenses in its category.
The current expense is excluded from its comparison average so it cannot inflate its own baseline.
Expenses store the resolved category as a snapshot, while vendor rules remain independently editable.
H2 stores expenses and vendor rules in memory, avoiding a separate database installation.
CSV rows are validated independently, allowing valid rows to be imported while returning errors for invalid rows.
Monthly category totals and top vendors use the selected month; anomaly reporting scans all expenses.
The trade-off is that data disappears when the application restarts; persistent storage is not required for this assignment.
