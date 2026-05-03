# Book Rental Management System - JavaFX Final Coursework

## Project
Book Rental Management System

## Technologies
- Java 17+
- JavaFX 21
- MySQL
- Maven
- JDBC

## Main Features
- Login authentication
- Book management
- Customer management
- Book rental process
- Book return process
- Overdue fine calculation
- Search/filter
- Dashboard summary
- CSV report export

## Default Login
Username: `admin`  
Password: `admin123`

## How to Run

### 1. Create the database
Open MySQL and run the SQL script in:

```text
database.sql
```

### 2. Update database password
Open:

```text
src/main/java/com/icet/bookrental/db/DBConnection.java
```

Update:

```java
private static final String PASSWORD = "your_mysql_password";
```

### 3. Run with Maven

```bash
mvn clean javafx:run
```

## Submission Contents
- Full source code
- MySQL database script
- README setup guide
- Coursework report
