package dika_dandika.mobprog.todolist.model;

import java.io.Serializable;

public class Todo implements Serializable {
    public int id;
    public int userId;
    public String title;
    public String description;
    public boolean isCompleted;

    public Todo(int id, int userId, String title, String description, boolean isCompleted) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.isCompleted = isCompleted;
    }
}
