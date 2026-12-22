package business_logic;

import model.Comparare;
import model.Employee;
import model.Task;

import java.util.*;

public class Utility
{
    private final TasksManagement manager;

    public Utility(TasksManagement manager)
    {
        this.manager = manager;
    }

    public List<Employee> employeesByWorkDuration()
    {
        List<Employee> employees = new ArrayList<>(manager.getAssignments().keySet());
        employees.sort(new Comparare(manager).thenComparingInt(Employee::getIdEmployee));
        return employees;
    }

    public List<Task> pendingTasks(Comparator<Task> order)
    {
        PriorityQueue<Task> queue = new PriorityQueue<>(order);
        for (Task task : manager.getAllTasks())
            if ("Uncompleted".equals(task.getStatusTask()))
                queue.offer(task);
        List<Task> sorted = new ArrayList<>();
        while (!queue.isEmpty())
            sorted.add(queue.poll());
        return sorted;
    }

    public Map<String, Integer> countByStatus(Employee employee)
    {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("Completed", 0);
        counts.put("Uncompleted", 0);
        for (Task task : manager.getAssignments().get(employee))
            counts.merge(task.getStatusTask(), 1, Integer::sum);
        return counts;
    }
}
