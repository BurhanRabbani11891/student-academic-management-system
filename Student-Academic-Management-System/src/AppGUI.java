
import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class AppGUI extends JFrame implements ActionListener {

    private final JLabel studentIdLabel, firstNameLabel, lastNameLabel,
            majorLabel, phoneLabel, gpaLabel, dobLabel;

    private final JTextField studentIdField, firstNameField, lastNameField,
            majorField, phoneField, gpaField, dobField;

    private final JButton addButton, displayButton, sortButton,
            searchButton, modifyButton;

    public AppGUI() {

        JFrame frame = new JFrame("Student Database");
        JPanel panel = new JPanel();

        // Initialize labels
        studentIdLabel = new JLabel("Student ID:");
        firstNameLabel = new JLabel("First Name:");
        lastNameLabel = new JLabel("Last Name:");
        majorLabel = new JLabel("Major:");
        phoneLabel = new JLabel("Phone:");
        gpaLabel = new JLabel("GPA:");
        dobLabel = new JLabel("Date of Birth (yyyy-mm-dd):");

        // Initialize text fields
        studentIdField = new JTextField(10);
        firstNameField = new JTextField(10);
        lastNameField = new JTextField(10);
        majorField = new JTextField(10);
        phoneField = new JTextField(10);
        gpaField = new JTextField(10);
        dobField = new JTextField(10);

        // Initialize buttons
        addButton = new JButton("Add");
        displayButton = new JButton("Display");
        sortButton = new JButton("Sort");
        searchButton = new JButton("Search");
        modifyButton = new JButton("Modify");

        // Add action listeners to buttons
        addButton.addActionListener(this);
        displayButton.addActionListener(this);
        sortButton.addActionListener(this);
        searchButton.addActionListener(this);
        modifyButton.addActionListener(this);

        // Add components to panel
        panel.add(studentIdLabel);
        panel.add(studentIdField);
        panel.add(firstNameLabel);
        panel.add(firstNameField);
        panel.add(lastNameLabel);
        panel.add(lastNameField);
        panel.add(majorLabel);
        panel.add(majorField);
        panel.add(phoneLabel);
        panel.add(phoneField);
        panel.add(gpaLabel);
        panel.add(gpaField);
        panel.add(dobLabel);
        panel.add(dobField);
        panel.add(addButton);
        panel.add(displayButton);
        panel.add(sortButton);
        panel.add(searchButton);
        panel.add(modifyButton);

        // Add panel to frame
        frame.add(panel);
        frame.pack();
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // REFACTORING: Extract Method
    // Each button operation is handled by a separate method.
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == addButton) {
            addStudent();

        } else if (e.getSource() == displayButton) {
            displayStudents();

        } else if (e.getSource() == sortButton) {
            sortStudents();

        } else if (e.getSource() == searchButton) {
            searchStudents();

        } else if (e.getSource() == modifyButton) {
            modifyStudent();
        }
    }

    // REFACTORING: Improved database handling
    // PreparedStatement prevents SQL injection.
    // Try-with-resources automatically closes database resources.
    private void addStudent() {

        String sql = "INSERT INTO sdata " +
                "(Student_ID, first_name, last_name, major, Phone, GPA, DOB) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = new dbConnect().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentIdField.getText());
            pstmt.setString(2, firstNameField.getText());
            pstmt.setString(3, lastNameField.getText());
            pstmt.setString(4, majorField.getText());
            pstmt.setString(5, phoneField.getText());
            pstmt.setString(6, gpaField.getText());
            pstmt.setString(7, dobField.getText());

            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(
                    null,
                    "Student added successfully."
            );

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Error adding student: " + ex.getMessage()
            );
        }
    }

    // REFACTORING: Improved resource management
    private void displayStudents() {

        String sql = "SELECT * FROM sdata";

        try (Connection conn = new dbConnect().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            showResults(rs);

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }

    // REFACTORING: Reusable sorting logic and resource management
    private void sortStudents() {

        String[] options = {"First Name", "Last Name", "Major"};

        int choice = JOptionPane.showOptionDialog(
                null,
                "Sort by:",
                "Sort",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        // Prevent execution if the user closes the dialog
        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        // REFACTORING: Whitelist allowed column names
        String[] columns = {
                "first_name",
                "last_name",
                "major"
        };

        String sql = "SELECT * FROM sdata ORDER BY " + columns[choice];

        try (Connection conn = new dbConnect().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            // REFACTORING: Reuse the common table-display method
            showResults(rs);

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }

    // REFACTORING: PreparedStatement prevents SQL injection.
    // Reuses showResults() to eliminate code duplication.
    private void searchStudents() {

        String[] options = {"Student ID", "Last Name", "Major"};

        int choice = JOptionPane.showOptionDialog(
                null,
                "Search by:",
                "Search",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        String column;

        switch (choice) {
            case 0 -> column = "Student_ID";
            case 1 -> column = "last_name";
            case 2 -> column = "major";
            default -> {
                return;
            }
        }

        String searchTerm = JOptionPane.showInputDialog(
                "Enter search term:"
        );

        if (searchTerm == null) {
            return;
        }

        String sql = "SELECT * FROM sdata WHERE " + column + " LIKE ?";

        try (Connection conn = new dbConnect().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + searchTerm + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                // REFACTORING: Reuse the common display method
                showResults(rs);
            }

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }

    // REFACTORING: Improved resource management
    // Uses PreparedStatement for parameterized database operations.
    private void modifyStudent() {

        String studentId = JOptionPane.showInputDialog(
                "Enter student ID:"
        );

        if (studentId == null || studentId.trim().isEmpty()) {
            return;
        }

        // Check whether the student exists
        String selectSQL =
                "SELECT Student_ID FROM sdata WHERE Student_ID = ?";

        try (Connection conn = new dbConnect().getConnection();
             PreparedStatement selectStmt =
                     conn.prepareStatement(selectSQL)) {

            selectStmt.setString(1, studentId);

            boolean studentExists;

            try (ResultSet rs = selectStmt.executeQuery()) {
                studentExists = rs.next();
            }

            if (!studentExists) {

                JOptionPane.showMessageDialog(
                        null,
                        "Student not found."
                );

                return;
            }

            String[] options = {
                    "First Name",
                    "Last Name",
                    "Major",
                    "Phone",
                    "GPA",
                    "Date of Birth"
            };

            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Select field to modify:",
                    "Modify",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            // REFACTORING: Whitelist allowed column names
            String[] columns = {
                    "first_name",
                    "last_name",
                    "major",
                    "Phone",
                    "GPA",
                    "DOB"
            };

            if (choice < 0 || choice >= columns.length) {
                return;
            }

            String newValue = JOptionPane.showInputDialog(
                    "Enter new value:"
            );

            if (newValue == null) {
                return;
            }

            String updateSQL =
                    "UPDATE sdata SET " + columns[choice] +
                    " = ? WHERE Student_ID = ?";

            try (PreparedStatement updateStmt =
                         conn.prepareStatement(updateSQL)) {

                updateStmt.setString(1, newValue);
                updateStmt.setString(2, studentId);

                updateStmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    null,
                    "Student data updated successfully."
            );

        } catch (SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Error modifying student: " + ex.getMessage()
            );
        }
    }

    // REFACTORING: Extract Method
    // One reusable method displays results for multiple operations.
    private void showResults(ResultSet rs) throws SQLException {

        Table tb = new Table();

        JTable table = new JTable(tb.buildTableModel(rs));

        JOptionPane.showMessageDialog(
                null,
                new JScrollPane(table)
        );
    }
}
