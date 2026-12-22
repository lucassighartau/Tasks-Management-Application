package model;

public class WrongTimeTableException extends RuntimeException
{
    public WrongTimeTableException(String message)
    {
        super(message);
    }
}
