Library Management System

 Project Description
The Library Management System is a Java-based desktop application developed to manage library operations efficiently. It provides a graphical user interface for managing library items and members, borrowing and returning items, and tracking loan records.
The application uses SQLite for persistent data storage and multithreading to keep the graphical user interface responsive.

 Features
- Manage library members, including students and staff.
- Manage library items, including books, DVDs, and magazines.
- Search for library items.
- Borrow and return library items.
- Track active loans and loan history.
- Store items, members, and loan records in an SQLite database.
- Detect overdue loans using a background thread.
- Import sample books in the background with a progress bar.
- Prevent race conditions using synchronized methods.
- Maintain data after restarting the application.

Technologies Used

- Java 21
- Object-Oriented Programming (OOP)
- Java Swing
- JDBC
- SQLite
- Multithreading and SwingWorker
- IntelliJ IDEA
- Git and GitHub

 Project Architecture

The application follows the Model-View-Controller (MVC) architecture.

- Model: Represents library items and members.
- View: Provides the graphical user interface using Java Swing.
- Controller: Handles application operations and connects the GUI with the model and database.

Project Structure
The main packages and classes include:
- 'lms.model' – Library items and member classes.
- 'lms.GUI' – Graphical user interface.
- 'lms.service' – Library operations and background overdue checking.
- 'lms.dao' – Database access objects.
- 'lms.exception' – Custom exception handling.
- 'lms.RaceDemo' – Demonstrates race conditions.
- 'lms.ImportWorker' – Imports sample books in the background.

Database
The application uses SQLite to store:
- Library items
- Library members
- Borrowing and returning records
The database allows information to remain available after the application is closed and restarted.

Multithreading
Multithreading is used to improve application responsiveness and data consistency.
- Synchronized methods protect shared library data.
- 'OverdueChecker' checks overdue loans in a background daemon thread.
- 'ImportWorker' imports sample books using 'SwingWorker'.
- 'SwingUtilities.invokeLater()' safely updates GUI components from background threads.

How to Run
1. Install Java 21 or later.
2. Clone or download this repository.
3. Open the project in IntelliJ IDEA.
4. Ensure the SQLite JDBC library is available in the project dependencies.
5. Run 'lms.GUI.GuiMain'.
The application creates and initializes its SQLite database when required.

Project Documentation
Project documentation and screenshots are available in the 'docs' directory.
- Database ER diagram
- Multithreading UML diagram
- Application screenshots

Student Details

- Name: Kuganenthiran Sureka
- Index Number: SE/2024/046
- Course: SENG 12233 – Object-Oriented Programming
