package org.BusinessLogic;

import org.BusinessLogic.Strategy;
import org.Model.Server;
import  org.Model.Task;
import java.util.List;

public class TimeStrategy implements Strategy {

    @Override
    public void addTask(List<Server> servers, Task task) {
        Server selected = servers.get(0);
        int minTime = selected.getWaitingPeriod();

        for (int i = 1; i < servers.size(); i++) {
            int time = servers.get(i).getWaitingPeriod();
            if (time < minTime) {
                minTime = time;
                selected = servers.get(i);
            }
        }

        selected.addTask(task);
    }
}

