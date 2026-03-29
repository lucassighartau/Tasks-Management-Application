package model;

import java.io.Serializable;
import java.util.*;

public class Employee implements Serializable {
    private int idEmployee;
    private String name;

    public Employee(int idEmployee, String name)
    {
        this.idEmployee = idEmployee;
        this.name = name;
    }

    public int getIdEmployee()
    {
        return idEmployee;
    }

    public void setIdEmployee(int idEmployee)
    {
        this.idEmployee = idEmployee;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    @Override
    public boolean equals(Object otherEmployee)
    {
        if(!(otherEmployee instanceof Employee) || otherEmployee == null)
            return false;
        return this.getIdEmployee() == ((Employee)otherEmployee).getIdEmployee() ;
    }

    //hashCode ul generat va fi pe baza id ului
    public int hashCode()
    {
        return Objects.hash(this.idEmployee);
    }
}