package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SwingView extends JFrame {

    private final HospitalController controller;

    // Patient input fields
    private JTextField idField, nameField, ageField;
    private JTextField phoneField, ailmentField, bloodField;

    // Patient table
    private JTable patientTable;
    private DefaultTableModel tableModel;

    public SwingView(HospitalController controller) {

        this.controller = controller;

        setTitle("Hospital Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // HEADER
        JLabel heading = new JLabel(
            "HOSPITAL MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(30, 70, 120));
        heading.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        mainPanel.add(heading, BorderLayout.NORTH);

        // TABS
        JTabbedPane tabs = new JTabbedPane();

        JPanel dashboard = createDashboard();
        JPanel patients = createPatientPanel();
        JPanel doctors = new JPanel();

        doctors.add(new JLabel("Doctor Management - Coming Soon"));

        tabs.addTab("Dashboard", dashboard);
        tabs.addTab("Patients", patients);
        tabs.addTab("Doctors", doctors);

        mainPanel.add(tabs, BorderLayout.CENTER);

        add(mainPanel);

        refreshPatientTable();
    }

    // DASHBOARD
    private JPanel createDashboard() {

        JPanel panel = new JPanel(new GridBagLayout());

        JLabel welcome = new JLabel(
            "Welcome to Hospital Management System"
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(welcome);

        return panel;
    }

    // PATIENT MANAGEMENT PANEL
    private JPanel createPatientPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));

        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        phoneField = new JTextField();
        ailmentField = new JTextField();
        bloodField = new JTextField();

        formPanel.add(new JLabel("Patient ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Ailment:"));
        formPanel.add(ailmentField);

        formPanel.add(new JLabel("Blood Group:"));
        formPanel.add(bloodField);

        // BUTTONS
        JButton addButton = new JButton("Add Patient");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);

        // TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "ID", "Name", "Age", "Phone",
                "Ailment", "Blood Group"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        patientTable = new JTable(tableModel);

        patientTable.setRowHeight(25);
        patientTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(patientTable);

        // TOP SECTION
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addPatient());

        updateButton.addActionListener(e -> updatePatient());

        deleteButton.addActionListener(e -> deletePatient());

        searchButton.addActionListener(e -> searchPatient());

        refreshButton.addActionListener(e -> refreshPatientTable());

        clearButton.addActionListener(e -> clearFields());

        // TABLE ROW SELECTION
        patientTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = patientTable.getSelectedRow();

                if (row >= 0) {

                    idField.setText(
                        tableModel.getValueAt(row, 0).toString()
                    );

                    nameField.setText(
                        tableModel.getValueAt(row, 1).toString()
                    );

                    ageField.setText(
                        tableModel.getValueAt(row, 2).toString()
                    );

                    phoneField.setText(
                        tableModel.getValueAt(row, 3).toString()
                    );

                    ailmentField.setText(
                        tableModel.getValueAt(row, 4).toString()
                    );

                    bloodField.setText(
                        tableModel.getValueAt(row, 5).toString()
                    );
                }
            }
        });

        return panel;
    }

    // ADD PATIENT
    private void addPatient() {

        try {

            Patient patient = getPatientFromFields();

            controller.addPatient(patient);

            JOptionPane.showMessageDialog(
                this,
                "Patient added successfully!"
            );

            refreshPatientTable();
            clearFields();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // UPDATE PATIENT
    private void updatePatient() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            Patient patient = getPatientFromFields();

            controller.updatePatient(id, patient);

            JOptionPane.showMessageDialog(
                this,
                "Patient updated successfully!"
            );

            refreshPatientTable();
            clearFields();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // DELETE PATIENT
    private void deletePatient() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this patient?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                controller.deletePatient(id);

                JOptionPane.showMessageDialog(
                    this,
                    "Patient deleted successfully!"
                );

                refreshPatientTable();
                clearFields();
            }

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // SEARCH PATIENT
    private void searchPatient() {

        try {

            String input = JOptionPane.showInputDialog(
                this,
                "Enter Patient ID:"
            );

            if (input == null) {
                return;
            }

            int id = Integer.parseInt(input.trim());

            Patient patient = controller.getPatient(id);

            idField.setText(String.valueOf(patient.getId()));
            nameField.setText(patient.getName());
            ageField.setText(String.valueOf(patient.getAge()));
            phoneField.setText(patient.getPhone());
            ailmentField.setText(patient.getAilment());
            bloodField.setText(patient.getBloodGroup());

            JOptionPane.showMessageDialog(
                this,
                "Patient found successfully!"
            );

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // GET PATIENT OBJECT FROM INPUT FIELDS
    private Patient getPatientFromFields() {

        int id = Integer.parseInt(idField.getText().trim());

        String name = nameField.getText().trim();

        int age = Integer.parseInt(ageField.getText().trim());

        String phone = phoneField.getText().trim();

        String ailment = ailmentField.getText().trim();

        String bloodGroup = bloodField.getText().trim();

        return new Patient(
            id, name, age, phone, ailment, bloodGroup
        );
    }

    // REFRESH PATIENT TABLE
    private void refreshPatientTable() {

        try {

            tableModel.setRowCount(0);

            for (Patient p : controller.getPatients()) {

                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getAge(),
                    p.getPhone(),
                    p.getAilment(),
                    p.getBloodGroup()
                });
            }

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // CLEAR INPUT FIELDS
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        ailmentField.setText("");
        bloodField.setText("");

        patientTable.clearSelection();
    }

    // DISPLAY ERROR
    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}