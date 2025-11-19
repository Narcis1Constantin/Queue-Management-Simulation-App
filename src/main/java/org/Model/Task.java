package org.Model;

public class Task {
    private int ID;
    private int arrival;
    private int serviceTime;
    private int initialServiceTime;
    private int startServiceTime = -1;

    public Task(int ID, int arrival, int serviceTime) {
        this.ID = ID;
        this.arrival = arrival;
        this.serviceTime = serviceTime;
        this.initialServiceTime = serviceTime; // Stocăm timpul inițial
    }

    public int getId() {
        return ID;
    }

    public int getArrivalTime() {
        return arrival;
    }

    public int getServiceTime() {
        return serviceTime;
    }

    public void decreaseServiceTime() {
        if (serviceTime > 0) {
            serviceTime--;
        }
    }

    public void setStartServiceTime(int t) {
        this.startServiceTime = t;
    }

    public int getStartServiceTime() {
        return startServiceTime;
    }

    public int getInitialServiceTime() {
        return initialServiceTime;
    }

    @Override
    public String toString() {
        return "(" + ID + "," + arrival + "," + serviceTime + ")";
    }
}
