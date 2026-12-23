
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class StudentRecordManagement extends JFrame {

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField idField, nameField, deptField, emailField;

    private static final String FILE = "students.csv";

    public StudentRecordManagement() {
        setTitle("Student Record Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JLabel heading = new JLabel("STUDENT RECORD MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 10, 5));
        add(heading, BorderLayout.NORTH);

        idField = new JTextField();
        nameField = new JTextField();
        deptField = new JTextField();
        emailField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));

        form.add(new JLabel("Student ID:"));
        form.add(idField);
        form.add(new JLabel("Student Name:"));
        form.add(nameField);
        form.add(new JLabel("Department:"));
        form.add(deptField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Department", "Email"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        center.add(form, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(searchButton);
        buttons.add(clearButton);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        searchButton.addActionListener(e -> searchStudent());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                deptField.setText(model.getValueAt(row, 2).toString());
                emailField.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadStudents();
    }

    private void addStudent() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String dept = deptField.getText().trim();
        String email = emailField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Student ID and Name are required.");
            return;
        }

        if (findStudent(id) != -1) {
            JOptionPane.showMessageDialog(this,
                "Student ID already exists.");
            return;
        }

        model.addRow(new Object[]{id, name, dept, email});
        saveStudents();
        clearFields();
    }

    private void updateStudent() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        String id = idField.getText().trim();
        int existing = findStudent(id);

        if (id.isEmpty() || (existing != -1 && existing != row)) {
            JOptionPane.showMessageDialog(this, "Invalid or duplicate ID.");
            return;
        }

        model.setValueAt(id, row, 0);
        model.setValueAt(nameField.getText().trim(), row, 1);
        model.setValueAt(deptField.getText().trim(), row, 2);
        model.setValueAt(emailField.getText().trim(), row, 3);

        saveStudents();
        clearFields();
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this student?", "Confirm",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            saveStudents();
            clearFields();
        }
    }

    private void searchStudent() {
        String id = idField.getText().trim();
        int row = findStudent(id);

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Student not found.");
        } else {
            table.setRowSelectionInterval(row, row);
        }
    }

    private int findStudent(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return -1;
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        deptField.setText("");
        emailField.setText("");
        table.clearSelection();
    }

    private void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < 4; j++) {
                    String value = model.getValueAt(i, j).toString()
                        .replace("\"", "\"\"");
                    writer.print("\"" + value + "\"");
                    if (j < 3) writer.print(",");
                }
                writer.println();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving records: " + ex.getMessage());
        }
    }

    private void loadStudents() {
        File file = new File(FILE);

        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] values = line.split(
                    ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].replaceAll("^\"|\"$", "")
                        .replace("\"\"", "\"");
                }

                if (values.length == 4) model.addRow(values);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error loading records: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentRecordManagement().setVisible(true);
        });
    }
}
