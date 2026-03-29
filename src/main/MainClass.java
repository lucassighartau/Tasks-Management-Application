package main;
import gui.Controller;
import gui.View;

public class MainClass {
    public static void main(String[] args)
    {
        View view = new View("Task Management System");
        Controller controller = new Controller(view);
        view.setVisible(true);
    }
}
