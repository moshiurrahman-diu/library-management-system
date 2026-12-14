# Library Management System (Java OOP)

A Java Swing desktop application demonstrating encapsulation, inheritance, polymorphism and abstraction.

## Requirements
- JDK 17 or newer
- Eclipse, IntelliJ IDEA, or NetBeans (optional)

## Run
From the project root:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out main.Main
```
On Windows PowerShell, compile with:
```powershell
Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out main.Main
```
The application creates `library-data.ser` in the working directory to save books, members, and loan records.

## Features
- Add, update, delete, and search books by ID, title, author, or category.
- Register Student and Faculty members.
- Issue and return books.
- Borrowing limits: Student 3 active loans; Faculty 5 active loans.
- Input validation, duplicate-ID protection, stock checks, and persistent storage.

## OOP mapping
- Encapsulation: private fields and controlled accessors in `Book`, `LibraryUser`, and `Loan`.
- Inheritance: `StudentMember` and `FacultyMember` extend abstract `LibraryUser`.
- Polymorphism: overridden `getBorrowingLimit()` and `getMemberType()`; service handles all members through `LibraryUser`.
- Abstraction: `LibraryUser` defines abstract behaviour; GUI delegates operations to `LibraryService`.

## Test
Compile all source files plus `tests/LibraryServiceTest.java`, then run `LibraryServiceTest`.
The test checks creation, issuing, returning, updates, duplicate IDs, invalid email, stock limits, and persistence.
