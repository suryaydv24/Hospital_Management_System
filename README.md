# Hospital Management System

Java MVC Dynamic Web Project for Apache Tomcat 10.1 using JSP, Servlets, JDBC, MySQL, JSTL, HTML, CSS, and JavaScript.

## Structure

```text
src/main/java/com/hms/controller  Servlet controllers and auth filter
src/main/java/com/hms/dao         JDBC DAO classes
src/main/java/com/hms/model       Entity model classes
src/main/java/com/hms/util        DB, password, and validation utilities
src/main/webapp/WEB-INF/pages     Protected JSP views
src/main/webapp/css               CSS assets
src/main/webapp/js                JavaScript assets
database/hospital_db.sql          MySQL schema and seed data
pom.xml                           Maven dependencies
```

## Setup

1. Install Java 17 or newer, MySQL 8, Maven, and Apache Tomcat 10.1.
2. Run `database/hospital_db.sql` in MySQL Workbench or the MySQL CLI.
3. If your database credentials are not `root` with a blank password, set environment variables:
   - `HMS_DB_URL=jdbc:mysql://localhost:3306/hospital_db?useSSL=false&serverTimezone=UTC`
   - `HMS_DB_USER=root`
   - `HMS_DB_PASSWORD=your_password`
4. Build the WAR from the project root:
   ```bash
   mvn clean package
   ```
5. Deploy `target/hospital-management-system.war` to Tomcat 10.1, or import the project into Eclipse as a Maven/Dynamic Web Project.
6. Open `http://localhost:8091/hospital_management_system/` when using the Eclipse Tomcat server in this workspace.

## Seed Logins

All seed accounts use password `password123`.

- Admin: `admin@hms.com`
- Staff: `staff@hms.com`
- User: `user@hms.com`

## Modules

- Admin: dashboard, user/staff/customer CRUD, department CRUD, doctor CRUD.
- Staff: dashboard, patient CRUD, appointment CRUD/status, bill CRUD, doctor directory.
- User: dashboard, own patient profile CRUD, appointment booking, own bill viewing, doctor directory.

## Dependencies

Maven downloads Jakarta Servlet API 6, Jakarta JSTL 3, and MySQL Connector/J 8.4. For non-Maven Eclipse usage, place equivalent JARs in `src/main/webapp/WEB-INF/lib` and keep Tomcat 10.1 configured as the runtime.
# Hospital_Management_System
