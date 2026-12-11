# AutoXpress

AutoXpress is a Java and SQL management system for AutoXpress Uganda Limited, located in Kisenyi, Kampala. The company imports brand-new and used vehicle tyres and spare parts, sells to individuals and organisations, and operates a tyre clinic for repairing and servicing damaged tyres.

The system replaces the company’s manual black books with a digital relational database and web application.

## Business requirements

The system manages:

- Imported tyres and spare parts, including batch/unit details, source, unit cost, and resale price
- Imports from Italy, Germany, Japan, Kenya, and China
- Customers and suppliers
- Cash and deferred-payment sales
- Tyre-clinic repairs and servicing
- User accounts, roles, and management reports

## Technologies

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC and Spring JDBC
- Spring Security
- MySQL
- MySQL Workbench
- Maven
- HTML, CSS, and JavaScript
- JUnit Jupiter and Mockito

## Application structure

```text
src/main/java/com/autoxpress/
├── controller/     REST API controllers
├── model/          Application data models
├── repository/     SQL queries and JdbcTemplate database access
├── security/       Login, password hashing, roles, and CSRF protection
└── *Application    Spring Boot entry point

src/main/resources/
├── static/         HTML, CSS, and JavaScript dashboards
└── application.properties

database/setup.sql  MySQL database setup and migration SQL
src/test/java/      JUnit and Mockito tests
```

The application flow is:

```text
Browser dashboards → Spring controllers → JDBC repositories → MySQL database
```

## Requirements

- JDK 21
- MySQL Server
- MySQL Workbench
- IntelliJ IDEA or another Java IDE
- Maven, or IntelliJ IDEA's integrated Maven support

## Database setup

1. Start MySQL Server.
2. Open `database/setup.sql` in MySQL Workbench or the MySQL client.
3. Run the script using an account with permission to create databases and users.
4. Confirm that the database `autoxpress_db` exists.

The application expects MySQL at `127.0.0.1:3306`. Update `src/main/resources/application.properties` if your database host, username, password, or port is different.

The current development configuration uses:

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/autoxpress_db
spring.datasource.username=admin
spring.datasource.password=TEMP123
```

Change the development password before using the application in a real environment. The database script contains setup and migration statements for the current database structure; verify that the required business tables exist when preparing a completely new database.

## Run the application

In IntelliJ IDEA:

1. Open the project and reload the Maven project from `pom.xml`.
2. Make sure MySQL is running and configured.
3. Run `src/main/java/com/autoxpress/AutoXpressApplication.java`.
4. Open:

```text
http://localhost:8080/login.html
```

The development setup creates an administrator account with username `admin` and password `TEMP123`. Change this password after first login.

Using Maven from PowerShell:

```powershell
mvn spring-boot:run
mvn test
mvn clean package
```

If `mvn` is not recognized, use IntelliJ's Maven tool window or install Maven and add it to the Windows `PATH`.

## Main API areas

| Area | Base endpoint |
|---|---|
| Products | `/api/products` |
| Customers | `/api/customers` |
| Suppliers | `/api/suppliers` |
| Sales | `/api/sales` |
| Import batches and items | `/api/import-batches`, `/api/import-items` |
| Tyre-clinic services | `/api/clinic-services` |
| Reports | `/api/reports` |
| Users | `/api/users` |
| Account and password | `/api/account` |

## Security

Spring Security protects the application. Users log in through `/login.html`. The system supports `ADMIN`, `MANAGER`, and `SALESPERSON` roles. User management and reports are restricted to administrators, while inventory, customer, supplier, sales, and clinic operations are controlled by role permissions. CSRF protection is enabled for browser write requests.

## Testing

Tests are located in `src/test/java` and use JUnit Jupiter with Mockito. The current tests cover:

- `Product` model construction and setters
- `ProductRepository.save()` with a mocked `JdbcTemplate`
- Valid and invalid product creation in `ProductController`

Run all tests by right-clicking `src/test/java` in IntelliJ and selecting **Run 'All Tests'**. The current suite contains 5 passing tests.

## Project status

This project was developed as part of professional software-engineering training to digitalize AutoXpress operations using Java, SQL, MySQL Workbench, and a web-based interface. Before production use, replace development credentials, review database migrations, configure secrets securely, and expand integration and security testing.
