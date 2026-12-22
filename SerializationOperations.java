package data_access;

import business_logic.TasksManagement;

import java.io.*;

public final class SerializationOperations
{
    private static final String FILE_NAME = "tasks.ser";

    private SerializationOperations() {}

    public static void save(TasksManagement manager)
    {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME)))
        {
            out.writeObject(manager);
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not save the data", e);
        }
    }

    public static TasksManagement load()
    {
        File file = new File(FILE_NAME);
        if (!file.exists())
            return new TasksManagement();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file)))
        {
            return (TasksManagement) in.readObject();
        }
        catch (IOException | ClassNotFoundException e)
        {
            throw new IllegalStateException("Could not read " + FILE_NAME, e);
        }
    }
}
