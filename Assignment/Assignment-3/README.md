# Student Record Application

A small Java console application that displays student records or searches by
student ID.

## Run

Open a terminal in this directory and run with JDK 21 or newer:

```powershell
java StudentRecordApp.java
java StudentRecordApp.java S02
```

The first command lists all sample students. The second looks up student `S02`.
Try `S99` to see the not-found message. Java source-file mode runs the program
without creating a `target/` folder or `.class` files.

## Student data

Each record contains an ID, name, and marks. The three sample records are in
`StudentRecordApp.java`.
