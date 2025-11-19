package org.BusinessLogic;

import org.Model.Server;
import org.Model.Task;

import java.util.List;

public interface Strategy {
    public void addTask(List<Server> servers, Task task);
}
