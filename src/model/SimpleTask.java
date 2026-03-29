package model;

import java.io.Serializable;

public final class SimpleTask extends Task implements Serializable {
    private int startHour;
    private int endHour;

    public SimpleTask(int idTask, String statusTask, int startHour, int endHour) throws WrongTimeTableException
    {
        super(idTask, statusTask);
        if((startHour < 0) || (startHour > 23)  || (endHour < 0) || (endHour > 23) || (startHour == endHour))
        {
            throw new WrongTimeTableException("Invalid start hour or end hour");
        }
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour()
    {
        return startHour;
    }

    public void setStartHour(int startHour)
    {
        this.startHour = startHour;
    }

    public int getEndHour()
    {
        return endHour;
    }

    public void setEndHour(int endHour)
    {
        this.endHour = endHour;
    }

    @Override
    public int estimateDuration()
    {
        if(endHour > startHour)
           return this.endHour - this.startHour;
        else
            return 24 - this.startHour + this.endHour;

    }
}
