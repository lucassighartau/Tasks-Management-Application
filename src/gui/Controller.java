package gui;

import business_logic.TasksManagement;
import model.*;
import business_logic.Utility;

import javax.swing.*;
import javax.swing.table.*;
import java.io.*;
import java.util.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Controller implements ActionListener{
    private View view;
    private TasksManagement tasksManagement;

    private final String FILENAME = "tasks.ser";

    public Controller(View view)
    {
        this.view = view;
        this.tasksManagement = deserializare();

        this.view.getAdaugaAngajat().addActionListener(this);
        this.view.getAdaugaTask().addActionListener(this);
        this.view.getAtribuieTask().addActionListener(this);
        this.view.getModificareStatus().addActionListener(this);
        this.view.getStatistici().addActionListener(this);
        this.view.getStatisticiUtily().addActionListener(this);
        this.view.getGroupTasksBtn().addActionListener(this);

        refreshMainTable();
    }

    //centru comanda
    @Override
    public void actionPerformed(ActionEvent e)
    {
        //vedem ce buton apasam acolo
        Object src = e.getSource();
        try {
            if (src == view.getAdaugaAngajat()) handleAddEmployee();
            else if (src == view.getAdaugaTask()) handleAddTask();
            else if (src == view.getGroupTasksBtn()) handleGroupTasks();
            else if (src == view.getAtribuieTask()) handleAssignTask();
            else if (src == view.getModificareStatus()) handleModifyStatus();
            else if (src == view.getStatisticiUtily()) handleUtilityStatistics();
            else if (src == view.getStatistici()) handleEmployeeStatistics();
        } catch (Exception ex)
        {
            JOptionPane.showMessageDialog(view, "Eroare: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddEmployee()
    {
        //ca in casuta avem string
        int id = Integer.parseInt(view.getIdEmployee());
        String nume = view.getNameEmployee();
        Employee emp = new Employee(id, nume);

        if (tasksManagement.getMap().containsKey(emp))
        {
            JOptionPane.showMessageDialog(view, "Eroare: ID-ul angajatului exista deja");
        }
        else
        {
            tasksManagement.getMap().put(emp, new ArrayList<>());
            finalizareActiune("Angajat adăugat!");
        }
    }

    private void handleAddTask()
    {
        int idTask = Integer.parseInt(view.getIdTask());
        if (cautaTaskInToate(idTask) != null)
        {
            JOptionPane.showMessageDialog(view, "Exista deja un task cu acest id.", "Eroare ID", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task nou = view.getTaskCmb().equals("Simple") ?
                new SimpleTask(idTask, "Uncompleted", Integer.parseInt(view.getStartH()), Integer.parseInt(view.getEndH())) :
                new ComplexTask(idTask, "Uncompleted");

        tasksManagement.addAvailableTask(nou);
        finalizareActiune("Task salvat in memorie");
    }

    private void handleAssignTask()
    {
        int idEmp = Integer.parseInt(view.getIdEmployee());
        int idTaskCautat = Integer.parseInt(view.getIdTask());
        Task taskDeAtribuit = null;

        for (Task t : tasksManagement.getAvailableTasks())
        {
            if (t.getIdTask() == idTaskCautat)
            {
                taskDeAtribuit = (t instanceof SimpleTask st) ?
                        new SimpleTask(st.getIdTask(), st.getStatusTask(), st.getStartHour(), st.getEndHour()) :
                        new ComplexTask(t.getIdTask(), t.getStatusTask());
                break;
            }
        }

        if (taskDeAtribuit != null)
        {
            tasksManagement.assignTaskToEmployee(idEmp, taskDeAtribuit);
            finalizareActiune("Task atribuit cu succes");
        }
        else
        {
            JOptionPane.showMessageDialog(view, "Taskul nu exista în Available");
        }
    }

    private void handleGroupTasks()
    {
        int idEmp = Integer.parseInt(view.getIdEmployee());
        int idSubTask = Integer.parseInt(view.getIdTask());
        int idComplex = Integer.parseInt(JOptionPane.showInputDialog(view, "ID ComplexTask destinație:"));

        Task taskDeMutat = null;
        for (Task t : tasksManagement.getAvailableTasks())
        {
            if (t.getIdTask() == idSubTask)
            {
                taskDeMutat = t;
                break;
            }
        }

        if (taskDeMutat != null && cautaTaskInAngajat(idEmp, idComplex) instanceof ComplexTask complexDest)
        {
            complexDest.addTask(taskDeMutat);
            tasksManagement.getAvailableTasks().remove(taskDeMutat);
            finalizareActiune("Grupare reusita");
        }
        else
            JOptionPane.showMessageDialog(view, "Eroare: Verificați IDurile");
    }

    private void handleModifyStatus()
    {
        tasksManagement.modifyTaskStatus(Integer.parseInt(view.getIdEmployee()), Integer.parseInt(view.getIdTask()));
        finalizareActiune("Status modificat");
    }

    private void handleUtilityStatistics()
    {
        Utility util = new Utility();
        refreshUtilityTable(util.computeStatus(tasksManagement));
        view.resetFields();
    }

    private void handleEmployeeStatistics()
    {
        Utility util = new Utility();
        List<Employee> angajati = util.selectEmployees(tasksManagement);
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Time"}, 0);

        for (Employee emp : angajati)
        {
            model.addRow(new Object[]{emp.getIdEmployee(), emp.getName(), tasksManagement.calculateEmployeeWorkDuration(emp.getIdEmployee())});
        }
        view.getTableU().setModel(model);
        view.resetFields();
    }

    private void finalizareActiune(String mesaj)
    {
        serializare();
        refreshMainTable();
        JOptionPane.showMessageDialog(view, mesaj);
        view.resetFields();
    }

    private void ierarhieTaskComplex(DefaultTableModel model, Employee angajat, Task crtTask, int nivel)
    {
        String spatii = "  ".repeat(nivel);
        String tipTask = (crtTask instanceof SimpleTask) ? "Simple" : "Complex";

        model.addRow(new Object[] {
                (nivel == 0) ? angajat.getIdEmployee() : "",
                (nivel == 0) ? angajat.getName() : "",
                spatii + crtTask.getIdTask(),
                tipTask,
                crtTask.getStatusTask(),
                crtTask.estimateDuration()});
        if(crtTask instanceof ComplexTask ct)
            for(Task subT : ct.getTasks())
                ierarhieTaskComplex(model,angajat,subT,nivel+1);

    }

    private Task cautaTaskInToate(int id)
    {
        for (Task t : tasksManagement.getAvailableTasks())
        {
            Task g = cautaTaskRecursiv(t, id);
            if (g != null)
                return g;
        }
        for (List<Task> lista : tasksManagement.getMap().values())
        {
            for (Task t : lista)
            {
                Task g = cautaTaskRecursiv(t, id);
                if (g != null)
                    return g;
            }
        }
        return null;
    }

    private Task cautaTaskInAngajat(int idEmp, int idTask)
    {
        Employee angajatCautat = new Employee(idEmp, "");
        List<Task> listaTaskuri = tasksManagement.getMap().get(angajatCautat);

        if (listaTaskuri != null)
        {
            for (Task t : listaTaskuri)
            {
                Task gasit = cautaTaskRecursiv(t, idTask);
                if (gasit != null) return gasit;
            }
        }
        return null;
    }

    private void refreshMainTable()
    {
        String[] cols = {"ID employee", "Name", "ID Task", "Type", "Status", "Estimated Duration"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        for (Map.Entry<Employee, List<Task>> entry : tasksManagement.getMap().entrySet())
        {
            Employee emp = entry.getKey();
            List<Task> tasks = entry.getValue();

            if (tasks == null || tasks.isEmpty())
            {
                model.addRow(new Object[]{emp.getIdEmployee(), emp.getName(), "-", "-", "-", "-"});
            }
            else
                for (Task t : tasks)
                    ierarhieTaskComplex(model, emp, t, 0);
            model.addRow(new Object[] {"", "", "", "", "", ""});
        }
        view.getTable().setModel(model);
    }

    private void refreshUtilityTable(Map<String, Map<String, Integer>> statusData)
    {
        String[] coloane = {"Nume Angajat", "Task-uri Completed", "Task-uri Uncompleted"};
        DefaultTableModel tableModel = new DefaultTableModel(coloane, 0);

        for (Map.Entry<String, Map<String, Integer>> entry : statusData.entrySet())
        {
            String nume = entry.getKey();
            int completed = entry.getValue().get("Completed");
            int uncompleted = entry.getValue().get("Uncompleted");
            tableModel.addRow(new Object[]
                    {nume, completed, uncompleted});
        }
        view.getTableU().setModel(tableModel);
    }

    private Task cautaTaskRecursiv(Task crt, int idCautat)
    {
        if (crt.getIdTask() == idCautat)
            return crt;
        if (crt instanceof ComplexTask ct)
        {
            for (Task sub : ct.getTasks())
            {
                Task rez = cautaTaskRecursiv(sub, idCautat);
                if (rez != null)
                    return rez;
            }
        }
        return null;
    }


    private void serializare()
    {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILENAME)))
        {
            oos.writeObject(tasksManagement);
        }
        catch (IOException e)
        {
            System.err.println("Eroare la salvarea datelor: " + e.getMessage());
        }
    }

    private TasksManagement deserializare()
    {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILENAME)))
        {
            return (TasksManagement) ois.readObject();
        }
        catch (IOException | ClassNotFoundException e)
        {
            return new TasksManagement(new HashMap<>(), new ArrayList<>());
        }
    }
}
