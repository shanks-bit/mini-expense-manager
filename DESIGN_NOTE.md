# Design Note

1. **Rule-Based Categorization:** Implemented a vendor-to-category mapping stored in the database. Vendor names are normalized and matched case-insensitively. For example, Swiggy and Zomato are categorized as Food, while Uber is categorized as Transport. Unknown vendors are assigned to the Other category.

2. **Anomaly Detection:** An expense is flagged as an anomaly if its amount exceeds 3 times the average amount of other expenses within the same category. The current expense is excluded from the average calculation to avoid influencing its own baseline.

3. **Data Model:** Used two separate entities: `Expense` to store expense details (date, amount, vendor, category, and description), and `VendorCategoryRule` to maintain vendor-to-category mappings.

4. **Database:** Used H2 in-memory relational database with Spring Data JPA to simplify setup and avoid requiring a separate database installation.

5. **CSV Import:** Used Apache Commons CSV to parse uploaded files, validate individual rows, and save valid expense records while reporting invalid rows.

6. **Trade-offs:** H2 was selected instead of PostgreSQL for easier setup and evaluation. Data is temporary and is lost when the application restarts. Authentication, pagination, and advanced fuzzy vendor matching were kept out of scope.
