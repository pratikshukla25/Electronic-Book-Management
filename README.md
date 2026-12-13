# Electronic Book Management

A beginner-friendly desktop application built using Core Java, Java Swing, JDBC and MySQL.

## Project folders

- `src` - all Java source files.
- `out` - compiled `.class` files created when the application is built.
- `lib` - MySQL Connector/J JDBC driver.
- `database` - SQL script for creating the database and tables.
- `run.bat` - compiles and starts the application on Windows.

## Setup

1. Install JDK and MySQL.
2. Open `database/schema.sql` in MySQL Workbench (or another MySQL client) and execute it.
3. Download MySQL Connector/J and place its JAR file inside `lib`.
4. Open `src/DBConnection.java` and set `DB_USER` and `DB_PASSWORD` to match your MySQL setup.
5. Double-click `run.bat`, or open PowerShell in this folder and run `run.bat`.

## Manual commands (Windows PowerShell)

Compile:
```powershell
javac -cp "lib/*" -d out src/*.java
```

Run:
```powershell
java -cp "out;lib/*" Main
```

## Demo admin account

- Email: `admin@ebook.com`
- Password: `admin123`

## Main features

- User registration and login
- Browse and search books
- Borrow available books
- View borrowing history and return books
- Admin can add, update and delete books

This is a learning/college project. The SHA-256 password hashing included in the sample is for demonstration and is not a production password-storage solution.
