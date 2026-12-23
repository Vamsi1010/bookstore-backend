# Leaf & Spine | Bookstore API

Spring Boot 3.5, Java 17+, Hibernate/JPA and MySQL 8. For a local demo, omit DB_URL to use a file-based H2 database. First startup requires ADMIN_PASSWORD (10–72 ASCII characters). Use a fresh database and run mvn spring-boot:run with a JDK and Maven 3.9+. The default port is 8080. GET /health returns ok.

## Configuration

- DB_URL, DB_USER, DB_PASSWORD configure the data source. A local MySQL URL looks like jdbc:mysql://localhost:3306/bookstore. Use a dedicated database user with schema creation, read and write permissions.
- FRONTEND_ORIGIN defaults to http://127.0.0.1:5173. Set to the exact Vercel origin when splitting servers.
- ADMIN_PASSWORD creates the initial admin account once. Changing it later does not reset an existing password.
- The Dockerfile sets BIND_ADDRESS to 0.0.0.0 and accepts PORT. For a persistent deployment configure a hosted MySQL database and TLS. DB_URL=jdbc:h2:mem:store;MODE=MySQL is only for disposable samples and loses all records on restart.

## API

POST /api/auth/register or /api/auth/login with {"username":"sample_reader","password":"unique-example-only"}. Include Authorization: Bearer followed by a space and the returned token on protected requests. POST /api/auth/logout invalidates it. Tokens expire after four hours or server restart. Public registration always creates customer accounts. Admin and customer permissions are checked on the server.

| Route | Access | Purpose |
| --- | --- | --- |
| GET /api/books?term=orbit&genre=Sci-fi&budget=500&available=true | Public | Search and filter |
| GET /api/cart | Customer | Current items and total |
| PUT /api/cart/{bookId} | Customer | Set quantity, e.g. {"quantity":2}. Zero removes the item. |
| POST /api/orders | Customer | Confirm the ordered array of id, quantity and unit price from the current basket |
| GET /api/orders | Customer | Personal receipts, newest first |
| POST /api/admin/books | Admin | Create using title, author, genre, price and stock |
| PUT /api/admin/books/{id} | Admin | Update price and stock with the latest revision from GET /api/books |

StoreController maps DTOs to StoreService. Repositories.java contains Spring Data repositories. A cart holds book references, not reservations. Checkout locks the buyer and book rows in ascending book ID order, validates available quantities and current prices, then records an immutable price snapshot, deducts inventory and clears the cart in one transaction. A conflict returns 409 and rolls back all changes. Prices are whole Indian rupees.

Run node test.mjs with Node 20+ and the same ADMIN_PASSWORD against a disposable server. It creates sample data. This is a practice application with a single-server session store and no real payment processing. Before public commercial use add abuse controls, account recovery, secure payment integration and order fulfilment.
