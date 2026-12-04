# School Timetable Management System

A desktop application written in **Java (Swing)** for managing a school's course, lecturer and venue timetable.
It was built as an Object-Oriented Programming project, and the starter data comes from the
School of Computing 2026/2027 First Semester teaching timetable (Monday).

## Features
- **View** the Monday to Friday timetable in a table, sorted by day and time (filter by day)
- **Add** a class: course, student group, lecturer, venue, day, start and end hour
- **Edit** a class: select a row, then click *Edit Entry*
- **Delete** a class, with a confirmation
- **Search** by course, lecturer, venue or student group
- **Conflict detection**: a class is rejected if the lecturer, venue or student group is already busy at that time
- **Automatic saving** to `data/timetable.txt`

## How to run

You need a JDK (Java 17 or newer).

### From the command line (run these in the project folder)
```
javac -d out src/Main.java
java -cp out Main
```
Run the program from the project folder so it can find `data/timetable.txt`.

### In VS Code
1. Install the **Extension Pack for Java**.
2. Open this folder, open `src/Main.java`, and click **Run** above `main`.

## Project structure
```
src/Main.java        all the classes (listed below)
data/timetable.txt   saved timetable (starter data included)
```

| Class | What it does |
| --- | --- |
| `Main` | Starts the program: loads the saved data, then opens the window |
| `Course` | A subject: code and title |
| `Lecturer` | A lecturer's name |
| `Venue` | A room, hall or lab |
| `StudentGroup` | A group of students, e.g. "300L CS - Grp A" |
| `TimetableEntry` | One scheduled class: a course, lecturer, venue and group, plus day and time |
| `ConflictChecker` | Checks a class for lecturer, venue and group clashes |
| `Timetable` | Keeps the list of classes: add, edit, remove and search |
| `FileHandler` | Saves and loads the classes in a text file |
| `TimetableGUI` | The main window (table, search bar, Add / Edit / Delete buttons) |

## OOP concepts used
- **Encapsulation**: private fields with public getters
- **Composition**: a `TimetableEntry` is built from a `Course`, `Lecturer`, `Venue` and `StudentGroup`
- **Single responsibility**: each class has one job (clash checking, file handling, display...)
- **Inheritance**: `TimetableGUI` extends Swing's `JFrame`

## Data file format
One class per line, fields separated by `|`:
```
day|startHour|endHour|courseCode|courseTitle|group|lecturer|venue
Monday|7|9|CSC301|Data Structures|300L CS-GrpA & B|UDOSEN Alfred|BUCODEL Room 2
```
Hours use the 24-hour clock (13 = 1 PM).

## Notes and limitations
- Each class has one lecturer, and student groups are matched by their exact name.
- The starter data covers Monday only. 8 of the 91 Monday classes were left out because they clash under the rules:
  7 General Studies classes that share the large GEDS hall at the same time, and 1 student-group overlap.
- The program loads and saves one plain text file; there is no database and no login.

## Author
Your name here
