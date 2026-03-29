package business_logic;

import model.*;
import java.util.*;

public class Utility {

    // selectez ascending employee cu work duration > 40
    public List<Employee> selectEmployees(TasksManagement manager)
    {
        ArrayList<Employee> sortedEmployees = new ArrayList<>(manager.getMap().size());
        for(Employee e: manager.getMap().keySet())
        {
            int duration = manager.calculateEmployeeWorkDuration(e.getIdEmployee());
            if (duration > 40)
                sortedEmployees.add(e);
        }
            Comparare comparatorDur = new Comparare(manager);
            Collections.sort(sortedEmployees,comparatorDur);
            return sortedEmployees;
    }

    // numar cate taskuri sunt finalizate si cate nu
    public void numara(Task t, int[] status)
    {
        if(t.getStatusTask().equals("Completed"))
            status[1]++;
        else
            status[0]++;

        if(t instanceof ComplexTask ct)
            for(Task subTask : ct.getTasks())
                numara(subTask,status);
    }

    //calculez cate taskuri sunt complete si cate nu
    public Map<String, Map<String,Integer >> computeStatus(TasksManagement manager)
    {
        Map<String,Map<String,Integer>> countedStatus = new HashMap<>();
        for(Map.Entry<Employee,List<Task>> e : manager.getMap().entrySet())
        {
            int[] status = new int[2];
            for(Task t: e.getValue())
                numara(t, status);
            Map<String,Integer> tempMap = new HashMap<>();
            tempMap.put("Uncompleted",status[0]);
            tempMap.put("Completed",status[1]);
            countedStatus.put(e.getKey().getName(),tempMap);
        }
        return countedStatus;
    }
}
