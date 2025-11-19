package org.GUI;

import org.BusinessLogic.SimulationManager;
import org.BusinessLogic.SelectionPolicy;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class QueueGUI extends JFrame {

    private JTextField txtClients;
    private JTextField txtServers;
    private JTextField txtTimeLimit;
    private JTextField txtMinArrival;
    private JTextField txtMaxArrival;
    private JTextField txtMinService;
    private JTextField txtMaxService;
    private JComboBox<String> comboStrategy;
    private JTextArea outputArea;
    private JButton btnStart;
    private JButton btnExit;

    public QueueGUI() {
        setTitle("Queue Simulation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(8, 2, 5, 5));

        txtClients = new JTextField();
        txtServers = new JTextField();
        txtTimeLimit = new JTextField();
        txtMinArrival = new JTextField();
        txtMaxArrival = new JTextField();
        txtMinService = new JTextField();
        txtMaxService = new JTextField();
        comboStrategy = new JComboBox<>(new String[]{"SHORTEST_QUEUE", "SHORTEST_TIME"});

        inputPanel.add(new JLabel("Number of Clients:"));
        inputPanel.add(txtClients);
        inputPanel.add(new JLabel("Number of Servers:"));
        inputPanel.add(txtServers);
        inputPanel.add(new JLabel("Time Limit:"));
        inputPanel.add(txtTimeLimit);
        inputPanel.add(new JLabel("Min Arrival Time:"));
        inputPanel.add(txtMinArrival);
        inputPanel.add(new JLabel("Max Arrival Time:"));
        inputPanel.add(txtMaxArrival);
        inputPanel.add(new JLabel("Min Service Time:"));
        inputPanel.add(txtMinService);
        inputPanel.add(new JLabel("Max Service Time:"));
        inputPanel.add(txtMaxService);
        inputPanel.add(new JLabel("Strategy:"));
        inputPanel.add(comboStrategy);

        add(inputPanel, BorderLayout.NORTH);
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        btnStart = new JButton("Start");
        btnExit = new JButton("Exit");
        buttonPanel.add(btnStart);
        buttonPanel.add(btnExit);

        add(buttonPanel, BorderLayout.SOUTH);

        btnStart.addActionListener(new StartAction());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private class StartAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                outputArea.setText("");

                int numClients = Integer.parseInt(txtClients.getText().trim());
                int numServers = Integer.parseInt(txtServers.getText().trim());
                int timeLimit = Integer.parseInt(txtTimeLimit.getText().trim());
                int minArrival = Integer.parseInt(txtMinArrival.getText().trim());
                int maxArrival = Integer.parseInt(txtMaxArrival.getText().trim());
                int minService = Integer.parseInt(txtMinService.getText().trim());
                int maxService = Integer.parseInt(txtMaxService.getText().trim());
                SelectionPolicy policy = SelectionPolicy.valueOf(comboStrategy.getSelectedItem().toString());

                SimulationManager simManager = new SimulationManager(null);
                simManager.setParams(numClients, numServers, timeLimit, minArrival, maxArrival, minService, maxService, policy);
                simManager.setOutputArea(outputArea);

                Thread simulationThread = new Thread(simManager);
                simulationThread.start();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(QueueGUI.this,
                        "Invalid input: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


}
