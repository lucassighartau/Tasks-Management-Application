package model;

import java.io.Serializable;
import java.util.*;

public final class ComplexTask extends Task implements Serializable {
    private List<Task> tasks;

    public ComplexTask(int id, String status)
    {
        super(id,status);
        this.tasks = new ArrayList<>();
    }

    public void addTask(Task task)
    {
       this.tasks.add(task);
    }

    public void deleteTask(Task task)
    {
       this.tasks.remove(task);
    }

    public List<Task> getTasks()
    {
        return tasks;
    }

    public void setTasks(List<Task> tasks)
    {
        this.tasks = tasks;
    }

    public int estimateDuration()
    {
        int total = 0;
        for(Task t: this.tasks)
            total += t.estimateDuration();
        return total;
    }

    @Override
    public void setStatusTask(String statusTask)
    {
        super.setStatusTask(statusTask);
        if (this.tasks != null)
            for (Task t : this.tasks)
                t.setStatusTask(statusTask);
    }

    @Override
    public String getStatusTask()
    {

        if (this.tasks == null || this.tasks.isEmpty())
            return super.getStatusTask();
        boolean totiGata = true;
        for (Task t : this.tasks)
            if ("Uncompleted".equals(t.getStatusTask()))
            {
                totiGata = false;
                break;
            }
        if (totiGata)
            return "Completed";
        return super.getStatusTask();
    }
}
