# Personal Library Manager

**Name / Section:** Baril, Ksenia Marie- G7
## Description
A Java Swing desktop app to add, view, search, edit, borrow/return and delete books and magazines.

## Features
- JTable listing ID, title, author, year, genre and status (click headers to sort)
- Add / Edit / Delete (delete asks for confirmation)
- Search by title or author
- Input validation: non-empty title/author, year between 1450 and the current year, errors shown in JOptionPane
- Borrow / Return with borrower name
- Double-click a row to see details.
- Save and load the library to a CSV file (File > Save / Load), with error handling for missing or invalid files.
- Menu bar with File > Save, Load and Exit
- Sort the table by clicking any column header


## How to run
1. Open the folder in IntelliJ IDEA (JDK 17+).
2. Run `com.library.Main`.

## Screenshot
![screenshot](docs/screenshot.png)

## UML
![uml](docs/uml.png)

## Reflection (~300 words)
It was hard getting used to the IDE, since it is my first time encountering IntelliJ. It made the whole experience much harder. The coding after that was much harder. The hardest part was keeping the GUI and the data separate. I sketched out a rough version of the UML Diagram, but still, coding the entire thing was hard for me. It felt like I had to relearn Java all over again, which made me realize I still need to study more.

I applied all the principles as expected, though it did not come easily.  I organized the files before starting everything since I usually make mistakes in that part. I learned that planning the classes before building the GUI saves time. Debugging feels easier when each class has one clear job, and that committing to Git after each milestone makes progress easy to track.

I used all OOP principles in the project. For abstraction, I made LibraryItem an abstract class with the shared fields and abstract methods like getDetails(). For inheritance, Book and Magazine both extend LibraryItem and add their own fields, like author and genre for books and issue number for magazines. For Encapsulation, all my fields are private and I used getters and setters, and the setters throw an exception if the title is empty or if the year is invalid. Polymorphism is in MainFrame.java, in the double-click handler on the table. When you double-click a row, the program calls getDetails() on a LibraryItem, and it shows different details depending on whether it's a book or a magazine. I also made a Borrowable interface that Book and Magazine implement, so Library can borrow and return items the same way. Overall, I think the whole project made me relearn Java and understand the importance of OOP. It was hard but meaningful. I understood the importance of organizing, like planning the classes before writing the GUI. Which greatly helped me visualize the code better.

