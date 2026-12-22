package business_logic;

import model.*;

import java.io.Serializable;
import java.util.*;

public class TasksManagement implements Serializable
{
    private static final long serialVersionUID = 1L;

    private final Map<Employee, List<Task>> assignments = new HashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();

    public void addEmployee(Employee employee)
    {
        if (assignments.containsKey(employee))
            throw new IdUnicException("Employee ID already exists");
        assignments.put(employee, new ArrayList<>());
    }

    public void addTask(Task task)
    {
        if (tasks.containsKey(task.getIdTask()))
            throw new IdUnicException("Task ID already exists");
        tasks.put(task.getIdTask(), task);
    }

    public void assignTaskToEmployee(int idEmployee, int idTask)
    {
        List<Task> assigned = assignments.get(findEmployee(idEmployee));
        Task task = findTask(idTask);
        if (assigned.contains(task))
            throw new IllegalArgumentException("Task is already assigned to this employee");
        assigned.add(task);
    }

    public void modifyTaskStatus(int idEmployee, int idTask)
    {
        Task task = findTask(idTask);
        if (!assignments.get(findEmployee(idEmployee)).contains(task))
            throw new IllegalArgumentException("Task is not assigned to this employee");
        task.setStatusTask("Completed".equals(task.getStatusTask()) ? "Uncompleted" : "Completed");
    }

    public void groupTasks(int idComplexTask, List<Integer> idSubtasks)
    {
        if (!(findTask(idComplexTask) instanceof ComplexTask parent))
            throw new IllegalArgumentException("The parent task must be complex");
        List<Task> children = new ArrayList<>();
        for (int id : idSubtasks)
        {
            Task child = findTask(id);
            if (contains(child, parent))
                throw new IllegalArgumentException("A task cannot contain itself");
            if (!parent.getTasks().contains(child) && !children.contains(child))
                children.add(child);
        }
        children.forEach(parent::addTask);
    }

    private boolean contains(Task root, Task target)
    {
        if (root == target)
            return true;
        if (root instanceof ComplexTask complex)
            return complex.getTasks().stream().anyMatch(t -> contains(t, target));
        return false;
    }

    public int calculateEmployeeWorkDuration(int idEmployee)
    {
        return assignments.get(findEmployee(idEmployee)).stream()
                .filter(t -> "Completed".equals(t.getStatusTask()))
                .mapToInt(Task::estimateDuration)
                .sum();
    }

    public Employee findEmployee(int idEmployee)
    {
        return assignments.keySet().stream()
                .filter(e -> e.getIdEmployee() == idEmployee)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    public Task findTask(int idTask)
    {
        Task task = tasks.get(idTask);
        if (task == null)
            throw new IllegalArgumentException("Task not found");
        return task;
    }

    public Map<Employee, List<Task>> getAssignments()
    {
        return Collections.unmodifiableMap(assignments);
    }

    public Collection<Task> getAllTasks()
    {
        return Collections.unmodifiableCollection(tasks.values());
    }
}
