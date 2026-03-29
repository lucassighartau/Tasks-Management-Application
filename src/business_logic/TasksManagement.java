package business_logic;

import model.ComplexTask;
import model.Employee;
import model.SimpleTask;
import model.Task;

import java.io.Serializable;
import java.util.*;
public class TasksManagement implements Serializable {

    //mapam availableTasks la angajat in map
    private Map<Employee,List<Task>> map;
    private List<Task> availableTasks = new ArrayList<>();

    public TasksManagement(Map<Employee, List<Task>> map, List<Task> availableTasks)
    {
        this.map = map;
        this.availableTasks =  availableTasks;
    }

    public Map<Employee, List<Task>> getMap()
    {
        return map;
    }

    public void setMap(Map<Employee, List<Task>> map)
    {
        this.map = map;
    }

    public List<Task> getAvailableTasks()
    {
        return availableTasks;
    }

    public void addAvailableTask(Task t)
    {
        this.availableTasks.add(t);
    }

    public void setAvailableTasks(List<Task> availableTasks)
    {
        this.availableTasks = availableTasks;
    }

    public void assignTaskToEmployee(int idEmployee, Task task)
    {
        Employee angajatulCautat = new Employee(idEmployee,"Angajat" + idEmployee);
        List<Task> listaTaskuri = map.get(angajatulCautat);
        if(listaTaskuri == null)
        {
            listaTaskuri = new ArrayList<>();
            listaTaskuri.add(task);
            map.put(angajatulCautat,listaTaskuri);
        }
        else
            listaTaskuri.add(task);
    }

    //calculeaza nr de ore care sunt lucrate
    public int calculateEmployeeWorkDuration(int idEmployee)
    {
        int totalDuration = 0;
        Employee angajatulCautat = new Employee(idEmployee, "Angajat" + idEmployee);
        List<Task> listaTaskuri = map.get(angajatulCautat);

        if (listaTaskuri == null) return 0;
        for (Task t : listaTaskuri)
            totalDuration += calculeazaDurataRecursiv(t);
        return totalDuration;
    }

    private int calculeazaDurataRecursiv(Task t)
    {
        if (!t.getStatusTask().equals("Completed"))
            return 0;
        if (t instanceof SimpleTask)
            return t.estimateDuration();
        int sumaComplex = 0;
        if (t instanceof ComplexTask ct)
            for (Task subTask : ct.getTasks())
                sumaComplex += calculeazaDurataRecursiv(subTask);
        return sumaComplex;
    }

    public void modifyTaskStatus(int idEmployee, int idTask)
    {
        Employee angajatulCautat = new Employee(idEmployee, "Angajat" + idEmployee);
        List<Task> listaTaskuri = map.get(angajatulCautat);
        if (listaTaskuri == null)
            return;

        for (Task t : listaTaskuri)
        {
            Task gasit = gasesteTaskRecursiv(t, idTask);
            if (gasit != null)
            {
                if (gasit.getStatusTask().equals("Completed"))
                    gasit.setStatusTask("Uncompleted");
                else
                    gasit.setStatusTask("Completed");
                return;
            }
        }
    }

    private Task gasesteTaskRecursiv(Task crt, int idCautat)
    {
        if (crt.getIdTask() == idCautat)
            return crt;
        if (crt instanceof ComplexTask ct)
            for (Task sub : ct.getTasks())
            {
                Task rez = gasesteTaskRecursiv(sub, idCautat);
                if (rez != null)
                    return rez;
            }
        return null;
    }
}
