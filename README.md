# Task Management System

Java Swing desktop application for managing employees and their tasks.

## Features
- Add employees, simple tasks and complex tasks
- Group tasks into complex tasks (Composite pattern)
- Assign tasks and change their status
- Employee statistics, sorted by completed hours
- Pending tasks ordered with a `PriorityQueue` and chained comparators
- Business operations run on a background thread, so the UI stays responsive
- Data saved after each change and every 30 seconds using Java serialization

## Structure
`model`, `business_logic`, `data_access`, `gui`, `main`

## Run
Requires JDK 17 or newer. Open the project in IntelliJ IDEA and run `main.MainClass`.
