package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.view;

interface getWindow {
    public Window getWindow();
}

interface setWindow {
    public void setWindow(Window window);
}

interface showWindow {
    public void showWindow();
}

interface updateWindow {
    public void updateWindow();
}

public class Window implements getWindow, setWindow, showWindow, updateWindow{
    
}
