package org.BusinessLogic;

import org.Model.Server;
import org.Model.Task;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {

    private final List<Thread> threads = new ArrayList<>();
    private final List<Server> servers = new ArrayList<>();
    private Strategy strategy;

    public Scheduler(int maxNoServers) {
        for (int i = 0; i < maxNoServers; i++) {
            Server server = new Server();
            servers.add(server);
            Thread t = new Thread(server);
            t.start();
            threads.add(t);
        }
    }

    public void stopAllServers() {
        for (Server s : servers) {
            s.stopServer();
        }
        for (Thread t : threads) {
            t.interrupt();
        }
    }

    public void changeStrategy(SelectionPolicy policy) {
        if (policy == SelectionPolicy.SHORTEST_QUEUE) {
            strategy = new ShortestQueueStrategy();
        } else {
            strategy = new TimeStrategy();
        }
    }

    public void dispatchTask(Task task) {
        strategy.addTask(servers, task);
    }

    public List<Server> getServers() {
        return servers;
    }
}
