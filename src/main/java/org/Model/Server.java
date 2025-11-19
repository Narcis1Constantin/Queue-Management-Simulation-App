package org.Model;

import org.BusinessLogic.SimulationManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {

    private final BlockingQueue<Task> tasks = new LinkedBlockingQueue<>();
    private final AtomicInteger waitingPeriod = new AtomicInteger(0);
    private final List<Task> activeTasks = new ArrayList<>();
    private boolean open = false;
    private boolean stop = false;

    public void stopServer() {
        stop = true;
    }

    public void setOpen(boolean val) {
        open = val;
    }

    public boolean isOpen() {
        return open;
    }

    public void addTask(Task newTask) {
        tasks.add(newTask);
        waitingPeriod.addAndGet(newTask.getServiceTime());
        synchronized (activeTasks) {
            if (!activeTasks.contains(newTask)) {
                activeTasks.add(newTask);
            }
        }
        setOpen(true);
    }

    public int getWaitingPeriod() {
        return waitingPeriod.get();
    }

    public int getQueueSize() {
        synchronized (activeTasks) {
            return activeTasks.size();
        }
    }

    public boolean isEmpty() {
        return tasks.isEmpty() && activeTasks.isEmpty();
    }
    public void tick() {
        synchronized (activeTasks) {
            if (!activeTasks.isEmpty()) {
                Task currentTask = activeTasks.get(0); 
                if (currentTask.getServiceTime() > 0) {
                    currentTask.decreaseServiceTime();
                    waitingPeriod.decrementAndGet();
                }
                if (currentTask.getServiceTime() <= 0) {
                    activeTasks.remove(0);
                }
            }
            if (activeTasks.isEmpty() && tasks.isEmpty()) {
                setOpen(false);
            }
        }
    }



    public String getQueueStatus() {
        if (activeTasks.isEmpty()) return "closed";
        StringBuilder sb = new StringBuilder();
        synchronized (activeTasks) {
            for (Task t : activeTasks) {
                sb.append(t).append("; ");
            }
        }
        return sb.toString();
    }

    @Override
    public void run() {
        while (!stop) {
            try {
                Task currentTask = tasks.take();
                synchronized (SimulationManager.lock) {
                    if (currentTask.getStartServiceTime() == -1) {
                        int waitTime = SimulationManager.getCurrentTime() - currentTask.getArrivalTime();
                        currentTask.setStartServiceTime(SimulationManager.getCurrentTime());
                        if (waitTime >= 0) {
                            SimulationManager.addWaitingTime(waitTime);
                        }
                        SimulationManager.addServiceTime(currentTask.getInitialServiceTime());
                    }
                }
                while (currentTask.getServiceTime() > 0) {
                    Thread.sleep(1000);
                }

                synchronized (activeTasks) {
                    activeTasks.removeIf(t -> t.getId() == currentTask.getId());
                }
                if (tasks.isEmpty() && activeTasks.isEmpty()) {
                    setOpen(false);
                }
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
