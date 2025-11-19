package org.BusinessLogic;

import org.Model.Server;
import org.Model.Task;

import java.util.List;

public class ShortestQueueStrategy implements Strategy {
    @Override
    public void addTask(List<Server> servers, Task task) {
        Server bestServer = null;
        int minQueueSize = Integer.MAX_VALUE;

        for (Server s : servers) {
            int size = s.getQueueSize();
            if (size < minQueueSize) {
                minQueueSize = size;
                bestServer = s;
            }
        }

        if (bestServer != null) {
            bestServer.addTask(task);
        }
    }
}
