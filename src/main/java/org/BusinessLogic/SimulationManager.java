package org.BusinessLogic;

import org.Model.Server;
import org.Model.Task;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SimulationManager implements Runnable {
    public int timeLimit;
    public int numberOfClients;
    public int numberOfServers;
    public int minArrivalTime;
    public int maxArrivalTime;
    public int minProcessingTime;
    public int maxProcessingTime;

    private final String logFile;
    private BufferedWriter logWriter;
    private Scheduler scheduler;
    private final List<Task> generatedTasks = new ArrayList<>();

    public static final Object lock = new Object();
    private static int totalWaitingTime = 0;
    private static int totalServiceTime = 0;
    private static int totalClients = 0;
    private static int currentTime = 0;
    private int peakHour = 0;
    private int maxClientsInQueues = 0;

    private JTextArea guiOutputArea;
    private SelectionPolicy selectionPolicy;

    public SimulationManager(String logFile) {
        this.logFile = logFile;
    }

    public void setParams(int numberOfClients, int numberOfServers, int timeLimit,
                          int minArrivalTime, int maxArrivalTime,
                          int minProcessingTime, int maxProcessingTime,
                          SelectionPolicy policy) {
        this.numberOfClients = numberOfClients;
        this.numberOfServers = numberOfServers;
        this.timeLimit = timeLimit;
        this.minArrivalTime = minArrivalTime;
        this.maxArrivalTime = maxArrivalTime;
        this.minProcessingTime = minProcessingTime;
        this.maxProcessingTime = maxProcessingTime;
        this.selectionPolicy = policy;
    }

    public void setOutputArea(JTextArea area) {
        this.guiOutputArea = area;
    }

    public static synchronized int getCurrentTime() {
        return currentTime;
    }

    public static synchronized void addWaitingTime(int time) {
        totalWaitingTime += time;
    }

    public static synchronized void addServiceTime(int time) {
        totalServiceTime += time;
        totalClients++;
    }

    private void generateTasks() {
        Random rand = new Random();
        for (int i = 1; i <= numberOfClients; i++) {
            int arrival = rand.nextInt(maxArrivalTime - minArrivalTime + 1) + minArrivalTime;
            int service = rand.nextInt(maxProcessingTime - minProcessingTime + 1) + minProcessingTime;
            generatedTasks.add(new Task(i, arrival, service));
        }
        generatedTasks.sort(Comparator.comparingInt(Task::getArrivalTime));
    }

    private boolean queuesEmpty() {
        return scheduler.getServers().stream().allMatch(Server::isEmpty);
    }

    @Override
    public void run() {
        try {
            scheduler = new Scheduler(numberOfServers);
            scheduler.changeStrategy(selectionPolicy);
            generateTasks();

            if (logFile != null) {
                logWriter = new BufferedWriter(new FileWriter(logFile));
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        currentTime = 0;

        while (currentTime <= timeLimit)
        {
            try {
                List<Task> toDispatch = new ArrayList<>();
                Iterator<Task> it = generatedTasks.iterator();
                while (it.hasNext()) {
                    Task t = it.next();
                    if (t.getArrivalTime() <= currentTime) {
                        toDispatch.add(t);
                        it.remove();
                    }
                }


                for (Task t : toDispatch) {
                    scheduler.dispatchTask(t);
                }

                int currentTasks = scheduler.getServers().stream().mapToInt(Server::getQueueSize).sum();
                if (currentTasks > maxClientsInQueues) {
                    maxClientsInQueues = currentTasks;
                    peakHour = currentTime;
                }

                StringBuilder tickLog = new StringBuilder();
                tickLog.append("Time ").append(currentTime).append("\n");
                tickLog.append("Waiting clients: ");
                for (Task t : generatedTasks) tickLog.append(t).append("; ");
                tickLog.append("\n");

                List<Server> servers = scheduler.getServers();
                for (int i = 0; i < servers.size(); i++) {
                    Server s = servers.get(i);
                    tickLog.append("Queue ").append(i + 1).append(": ");
                    tickLog.append(s.isOpen() ? s.getQueueStatus() : "closed").append("\n");
                }

                String finalTick = tickLog.toString();

                for (Server s : scheduler.getServers()) {
                    s.tick();
                }

                if (guiOutputArea != null) {
                    SwingUtilities.invokeAndWait(() -> guiOutputArea.append(finalTick));
                }


                System.out.print(finalTick);
                if (logWriter != null) {
                    logWriter.write(finalTick);
                    logWriter.flush();
                }

                Thread.sleep(1000);

                currentTime++;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        try {
            double avgWait = totalClients == 0 ? 0 : (double) totalWaitingTime / totalClients;
            double avgService = totalClients == 0 ? 0 : (double) totalServiceTime / totalClients;

            String summary = "\nSimulation finished.\n" +
                    "Average waiting time: " + avgWait + "\n" +
                    "Average service time: " + avgService + "\n" +
                    "Peak hour: " + peakHour + "\n";

            if (guiOutputArea != null) {
                SwingUtilities.invokeAndWait(() -> guiOutputArea.append(summary));
            }

            System.out.println(summary);

            if (logWriter != null) {
                logWriter.write(summary);
                logWriter.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
