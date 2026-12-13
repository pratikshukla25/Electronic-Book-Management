# Electronic Book Management System

This is a beginner-level Java console project. Most of the Java program is kept in one file, `Main.java`, so it is easier to follow during learning and viva.

## Features
- User registration and login
- Admin login
- Admin can add, view, search and delete books
- User can view and search books
- User can borrow and return books
- User can see currently borrowed books

## Files
- `src/Main.java` - menu, methods, JDBC queries and application logic
- `database/schema.sql` - creates the database and tables
- `lib/` - place the MySQL Connector/J JAR file here

## Setup
1. Start MySQL Server.
2. Run the complete `database/schema.sql` script in MySQL Workbench or phpMyAdmin.
3. Download MySQL Connector/J and copy its JAR file into `lib`.
4. Open `src/Main.java` and edit the database username/password in the `connect()` method if needed.
5. Open PowerShell in the project folder.

## Compile and run on Windows
```powershell
javac -cp "lib/*" -d out src/Main.java
java -cp "out;lib/*" Main
```

## Admin login
Email: `admin@ebook.com`
Password: `admin123`

## Learning note
This project keeps the methods together in one Java file to make the flow easier to trace. Passwords are stored as plain text to keep the first learning version simple. This is only for classroom practice, not for a real application.
