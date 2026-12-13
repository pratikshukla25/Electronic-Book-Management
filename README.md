# Electronic Book Management System

A simple college-level Java console project using Core Java, JDBC and MySQL.

## Features
- Register and login
- Admin can add, view, search and delete books
- User can view and search books
- User can borrow and return books
- User can see currently borrowed books

## Files
- `Main.java` - displays menus and takes input
- `DBConnection.java` - connects Java with MySQL
- `User.java` - stores user information
- `Book.java` - stores book information
- `UserDAO.java` - registration and login database work
- `BookDAO.java` - book database work
- `BorrowDAO.java` - borrow and return database work

## Setup
1. Start MySQL Server.
2. Run `database/schema.sql` in MySQL Workbench or phpMyAdmin.
3. Put the MySQL Connector/J JAR file inside the `lib` folder.
4. Open `src/DBConnection.java` and change username/password if needed.
5. Open PowerShell in this project folder.

## Compile and run (Windows)
```powershell
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

## Admin login
Email: `admin@ebook.com`
Password: `admin123`

## Note
This version keeps the code basic for learning and viva practice. Passwords are stored as plain text only to keep the first JDBC example simple. This is not suitable for a real application.
