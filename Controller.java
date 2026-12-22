package gui;

import business_logic.TasksManagement;
import business_logic.Utility;
import data_access.SerializationOperations;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.*;
import java.util.concurrent.*;

public class Controller
{
    private final View view;
    private final TasksManagement manager;
    private final Utility utility;
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();

    public Controller(View view)
    {
        this.view = view;
        this.manager = SerializationOperations.load();
        this.utility = new Utility(manager);

        view.getAdaugaAngajat().addActionListener(e -> addEmployee());
        view.getAdaugaTask().addActionListener(e -> addTask());
        view.getAtribuieTask().addActionListener(e -> assignTask());
        view.getModificareStatus().addActionListener(e -> modifyStatus());
        view.getGroupTasksBtn().addActionListener(e -> groupTasks());
        view.getStatistici().addActionListener(e -> showEmployeeStatistics());
        view.getStatisticiUtily().addActionListener(e -> showUtilityStatistics());
        view.getPendingBtn().addActionListener(e -> showPendingTasks());
        view.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent event)
            {
                shutdown();
            }
        });

        runInBackground(this::refreshTable);
        worker.scheduleAtFixedRate(() -> SerializationOperations.save(manager), 30, 30, TimeUnit.SECONDS);
    }

    private void runInBackground(Runnable job)
    {
        worker.execute(() -> {
            try
            {
                job.run();
            }
            catch (RuntimeException e)
            {
                showError(e.getMessage());
            }
        });
    }

    private void change(Runnable action)
    {
        runInBackground(() -> {
            action.run();
            SerializationOperations.save(manager);
            refreshTable();
        });
    }

    private void readInput(Runnable action)
    {
        try
        {
            action.run();
        }
        catch (NumberFormatException e)
        {
            showError("Please enter valid numbers");
        }
        catch (IllegalArgumentException e)
        {
            showError(e.getMessage());
        }
    }

    private void addEmployee()
    {
        readInput(() -> {
            int id = parse(view.getIdEmployee());
            String name = view.getNameEmployee().trim();
            if (name.isEmpty())
                throw new IllegalArgumentException("Employee name is required");
            change(() -> {
                manager.addEmployee(new Employee(id, name));
                SwingUtilities.invokeLater(view::resetFields);
            });
        });
    }

    private void addTask()
    {
        readInput(() -> {
            int id = parse(view.getIdTask());
            boolean simple = "Simple".equals(view.getTaskCmb());
            int start = simple ? parse(view.getStartH()) : 0;
            int end = simple ? parse(view.getEndH()) : 0;
            change(() -> {
                manager.addTask(simple
                        ? new SimpleTask(id, "Uncompleted", start, end)
                        : new ComplexTask(id, "Uncompleted"));
                SwingUtilities.invokeLater(view::resetFields);
            });
        });
    }

    private void assignTask()
    {
        readInput(() -> {
            int employee = parse(view.getIdEmployee());
            int task = parse(view.getIdTask());
            change(() -> manager.assignTaskToEmployee(employee, task));
        });
    }

    private void modifyStatus()
    {
        readInput(() -> {
            int employee = parse(view.getIdEmployee());
            int task = parse(view.getIdTask());
            change(() -> manager.modifyTaskStatus(employee, task));
        });
    }

    private void groupTasks()
    {
        readInput(() -> {
            int parent = parse(view.getIdTask());
            String input = JOptionPane.showInputDialog(view, "Subtask IDs, separated by commas:");
            if (input == null)
                return;
            List<Integer> children = Arrays.stream(input.split(",")).map(this::parse).toList();
            change(() -> manager.groupTasks(parent, children));
        });
    }

    private void shutdown()
    {
        worker.execute(() -> SerializationOperations.save(manager));
        worker.shutdown();
        try
        {
            if (!worker.awaitTermination(5, TimeUnit.SECONDS))
                showError("Saving is taking too long");
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    private int parse(String text)
    {
        return Integer.parseInt(text.trim());
    }

    private void refreshTable()
    {
        DefaultTableModel model = createModel("Employee ID", "Name", "Task ID", "Type", "Status", "Duration (h)");
        Set<Task> assigned = new HashSet<>();
        manager.getAssignments().entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> entry.getKey().getIdEmployee()))
                .forEach(entry -> {
                    Employee employee = entry.getKey();
                    if (entry.getValue().isEmpty())
                        model.addRow(new Object[]{employee.getIdEmployee(), employee.getName(), "-", "-", "-", "-"});
                    for (Task task : entry.getValue())
                    {
                        assigned.add(task);
                        addTaskRow(model, employee.getIdEmployee(), employee.getName(), task);
                    }
                });
        for (Task task : manager.getAllTasks())
            if (!assigned.contains(task))
                addTaskRow(model, "-", "Unassigned", task);
        SwingUtilities.invokeLater(() -> view.getTable().setModel(model));
    }

    private void addTaskRow(DefaultTableModel model, Object idEmployee, String name, Task task)
    {
        String type = task instanceof SimpleTask ? "Simple" : "Complex";
        model.addRow(new Object[]{idEmployee, name, task.getIdTask(), type, task.getStatusTask(), task.estimateDuration()});
    }

    private void showEmployeeStatistics()
    {
        runInBackground(() -> {
            DefaultTableModel model = createModel("Employee ID", "Name", "Completed hours");
            for (Employee employee : utility.employeesByWorkDuration())
                model.addRow(new Object[]{employee.getIdEmployee(), employee.getName(),
                        manager.calculateEmployeeWorkDuration(employee.getIdEmployee())});
            showLowerTable(model);
        });
    }

    private void showUtilityStatistics()
    {
        runInBackground(() -> {
            DefaultTableModel model = createModel("Name", "Completed tasks", "Uncompleted tasks");
            for (Employee employee : utility.employeesByWorkDuration())
            {
                Map<String, Integer> counts = utility.countByStatus(employee);
                model.addRow(new Object[]{employee.getName(), counts.get("Completed"), counts.get("Uncompleted")});
            }
            showLowerTable(model);
        });
    }

    private void showPendingTasks()
    {
        Comparator<Task> byId = Comparator.comparingInt(Task::getIdTask);
        Comparator<Task> byDuration = Comparator.comparingInt(Task::estimateDuration);
        Comparator<Task> byType = Comparator.comparing(task -> task.getClass().getSimpleName());
        Comparator<Task> order = switch (view.getSortCmb())
        {
            case "Duration" -> byDuration.thenComparing(byId);
            case "Type" -> byType.thenComparing(byDuration).thenComparing(byId);
            default -> byId;
        };
        runInBackground(() -> {
            DefaultTableModel model = createModel("Task ID", "Type", "Duration (h)");
            for (Task task : utility.pendingTasks(order))
                model.addRow(new Object[]{task.getIdTask(),
                        task instanceof SimpleTask ? "Simple" : "Complex", task.estimateDuration()});
            showLowerTable(model);
        });
    }

    private void showLowerTable(DefaultTableModel model)
    {
        SwingUtilities.invokeLater(() -> view.getTableU().setModel(model));
    }

    private DefaultTableModel createModel(String... columns)
    {
        return new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };
    }

    private void showError(String message)
    {
        Runnable dialog = () -> JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
        if (SwingUtilities.isEventDispatchThread())
            dialog.run();
        else
            SwingUtilities.invokeLater(dialog);
    }
}
