package model;

import business_logic.TasksManagement;

import java.util.*;

public class Comparare implements Comparator<Employee>
{
    private final TasksManagement manager;
    public Comparare(TasksManagement manager)
    {
        this.manager = manager;
    }

    public int compare(Employee e1, Employee e2)
    {
        int dur1 = manager.calculateEmployeeWorkDuration(e1.getIdEmployee());
        int dur2 = manager.calculateEmployeeWorkDuration(e2.getIdEmployee());
        return dur1 - dur2;
    }
}
