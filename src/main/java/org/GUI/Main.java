package org.GUI;

import org.BusinessLogic.SimulationManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {


        SwingUtilities.invokeLater(() -> {
            QueueGUI gui = new QueueGUI();
            gui.setVisible(true);
        });

//        new Thread(() -> {
//            try {
//                SimulationManager test1 = new SimulationManager("Test1.txt");
//                test1.timeLimit = 60;
//                test1.minArrivalTime = 2;
//                test1.maxArrivalTime = 30;
//                test1.minProcessingTime = 2;
//                test1.maxProcessingTime = 4;
//                test1.numberOfServers = 2;
//                test1.numberOfClients = 4;
//
//                Thread t1 = new Thread(test1);
//                t1.start();
//                t1.join();
//                System.out.println("Test 1 finished!\n");
//
//                SimulationManager test2 = new SimulationManager("Test2.txt");
//                test2.timeLimit = 60;
//                test2.minArrivalTime = 2;
//                test2.maxArrivalTime = 40;
//                test2.minProcessingTime = 1;
//                test2.maxProcessingTime = 7;
//                test2.numberOfServers = 5;
//                test2.numberOfClients = 50;
//
//                Thread t2 = new Thread(test2);
//                t2.start();
//                t2.join();
//                System.out.println("Test 2 finished!\n");
//
//                SimulationManager test3 = new SimulationManager("Test3.txt");
//                test3.timeLimit = 200;
//                test3.minArrivalTime = 10;
//                test3.maxArrivalTime = 100;
//                test3.minProcessingTime = 3;
//                test3.maxProcessingTime = 9;
//                test3.numberOfServers = 20;
//                test3.numberOfClients = 1000;
//
//                Thread t3 = new Thread(test3);
//                t3.start();
//                t3.join();
//                System.out.println("Test 3 finished!\n");
//
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//        }).start();


    }
}
