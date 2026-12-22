# Task Management System

Java Swing desktop application for managing employees and their tasks.

## Features
- Add employees and tasks
- Simple tasks (with start and end hour, including overnight intervals)
- Complex tasks made of other tasks (Composite pattern)
- Group tasks and assign them to employees
- Modify task status
- Employee and utility statistics

## Design
- `Task` is a sealed abstract class, extended by `SimpleTask` and `ComplexTask`
- A complex task's duration is the sum of its subtasks' durations
- Custom exceptions for invalid time intervals and duplicate IDs
- Separate packages for model, GUI and business logic

## Run
Requires JDK 17 or newer. Open the project in IntelliJ IDEA and run `main.MainClass`.
