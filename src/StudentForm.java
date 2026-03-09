import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * ============================================================
 *  JDBC DEMONSTRATION — Student Management System
 *  Tool: Java Swing GUI + MySQL via JDBC
 *
 *  JDBC WORKFLOW (shown step-by-step in every DB method):
 *   1. Load the JDBC Driver
 *   2. Establish a Connection
 *   3. Create a PreparedStatement
 *   4. Execute the SQL Query
 *   5. Process the ResultSet (for SELECT)
 *   6. Close the Connection
 * ============================================================
 */
public class StudentForm extends JFrame implements ActionListener {

    // ── GUI Components ──────────────────────────────────────
    private JTextField tfName, tfRoll, tfDept;
    private JButton btnInsert, btnView, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;

    // ── Database Credentials ─────────────────────────────────
    // ✏️  Change these to match your MySQL setup
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/school_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "YOUR_PASSWORD";   // ← update this

    // ── Constructor: build the GUI ───────────────────────────
    public StudentForm() {
        setTitle("Student Management — JDBC Demo");
        setSize(750, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        add(buildFormPanel(),   BorderLayout.NORTH);
        add(buildTablePanel(),  BorderLayout.CENTER);
        add(buildStatusBar(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Form panel (fields + buttons) ────────────────────────
    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(245, 247, 250));
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));

        // Title
        JLabel title = new JLabel("Student Management System  |  JDBC Demo", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wrapper.add(title, BorderLayout.NORTH);

        // Fields
        JPanel fields = new JPanel(new GridLayout(3, 2, 10, 8));
        fields.setBackground(new Color(245, 247, 250));

        tfName = new JTextField();
        tfRoll = new JTextField();
        tfDept = new JTextField();

        fields.add(makeLabel("Name:"));       fields.add(tfName);
        fields.add(makeLabel("Roll Number:")); fields.add(tfRoll);
        fields.add(makeLabel("Department:")); fields.add(tfDept);
        wrapper.add(fields, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnInsert = makeButton("Insert",  new Color(34, 139, 34));
        btnView   = makeButton("View All",new Color(30, 100, 200));
        btnUpdate = makeButton("Update",  new Color(200, 130, 0));
        btnDelete = makeButton("Delete",  new Color(180, 30, 30));
        btnClear  = makeButton("Clear",   new Color(100, 100, 100));

        for (JButton b : new JButton[]{btnInsert, btnView, btnUpdate, btnDelete, btnClear})
            btnPanel.add(b);
        wrapper.add(btnPanel, BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{"Name", "Roll Number", "Department"}, 0);
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Clicking a row populates the form fields
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                tfName.setText((String) tableModel.getValueAt(row, 0));
                tfRoll.setText((String) tableModel.getValueAt(row, 1));
                tfDept.setText((String) tableModel.getValueAt(row, 2));
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 210)),
                "  Query Results  "));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 16, 4, 16),
                panel.getBorder()));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setBackground(new Color(220, 225, 235));
        statusLabel = new JLabel("Ready.");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bar.add(statusLabel);
        return bar;
    }

    // ── Helpers ──────────────────────────────────────────────
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text, JLabel.RIGHT);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(this);
        return b;
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
        System.out.println("[STATUS] " + msg);
    }

    private void clearFields() {
        tfName.setText(""); tfRoll.setText(""); tfDept.setText("");
    }

    // ── Button dispatcher ────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if      (src == btnInsert) insertStudent();
        else if (src == btnView)   viewStudents();
        else if (src == btnUpdate) updateStudent();
        else if (src == btnDelete) deleteStudent();
        else if (src == btnClear)  clearFields();
    }

    // ════════════════════════════════════════════════════════
    //  JDBC OPERATION 1 — INSERT
    // ════════════════════════════════════════════════════════
    private void insertStudent() {
        String name = tfName.getText().trim();
        String roll = tfRoll.getText().trim();
        String dept = tfDept.getText().trim();

        if (name.isEmpty() || roll.isEmpty() || dept.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        // ── JDBC STEP 1: Load the driver ─────────────────────
        System.out.println("\n[JDBC] ── INSERT OPERATION ──────────────────");
        System.out.println("[JDBC] Step 1: Loading MySQL JDBC Driver...");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[JDBC] Driver loaded successfully.");
        } catch (ClassNotFoundException ex) {
            showError("Driver not found: " + ex.getMessage()); return;
        }

        // ── JDBC STEP 2: Establish connection ─────────────────
        System.out.println("[JDBC] Step 2: Establishing connection to: " + DB_URL);
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            System.out.println("[JDBC] Connection established! " + con);

            // ── JDBC STEP 3: Create PreparedStatement ──────────
            String sql = "INSERT INTO students (name, rollno, department) VALUES (?, ?, ?)";
            System.out.println("[JDBC] Step 3: Creating PreparedStatement → " + sql);
            try (PreparedStatement ps = con.prepareStatement(sql)) {

                // Bind parameters (prevents SQL injection)
                ps.setString(1, name);
                ps.setString(2, roll);
                ps.setString(3, dept);
                System.out.println("[JDBC] Parameters bound → name=" + name
                        + ", rollno=" + roll + ", dept=" + dept);

                // ── JDBC STEP 4: Execute query ──────────────────
                System.out.println("[JDBC] Step 4: Executing INSERT query...");
                int rows = ps.executeUpdate();   // returns number of affected rows

                // ── JDBC STEP 5: Process result ─────────────────
                System.out.println("[JDBC] Step 5: Rows affected = " + rows);

                // ── JDBC STEP 6: Connection auto-closed by try-with-resources
                System.out.println("[JDBC] Step 6: Connection closed automatically.");

                if (rows > 0) {
                    setStatus("✔ Record inserted successfully.");
                    clearFields();
                    viewStudents();   // refresh table
                }
            }
        } catch (SQLException ex) {
            showError("SQL Error: " + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════
    //  JDBC OPERATION 2 — SELECT (View All)
    // ════════════════════════════════════════════════════════
    private void viewStudents() {
        System.out.println("\n[JDBC] ── SELECT OPERATION ──────────────────");

        // STEP 1 – Load driver
        System.out.println("[JDBC] Step 1: Loading MySQL JDBC Driver...");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException ex) { showError(ex.getMessage()); return; }

        // STEP 2 – Connect
        System.out.println("[JDBC] Step 2: Connecting to database...");
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            System.out.println("[JDBC] Connection established.");

            // STEP 3 – Statement
            String sql = "SELECT name, rollno, department FROM students ORDER BY rollno";
            System.out.println("[JDBC] Step 3: Creating PreparedStatement → " + sql);
            try (PreparedStatement ps = con.prepareStatement(sql)) {

                // STEP 4 – Execute
                System.out.println("[JDBC] Step 4: Executing SELECT query...");
                ResultSet rs = ps.executeQuery();   // returns a ResultSet cursor

                // STEP 5 – Process ResultSet
                System.out.println("[JDBC] Step 5: Processing ResultSet...");
                tableModel.setRowCount(0);   // clear previous rows in GUI table
                int count = 0;
                while (rs.next()) {          // move cursor row-by-row
                    String n = rs.getString("name");
                    String r = rs.getString("rollno");
                    String d = rs.getString("department");
                    tableModel.addRow(new Object[]{n, r, d});
                    System.out.println("  → Row " + (++count) + ": " + n + " | " + r + " | " + d);
                }

                // STEP 6 – Auto-close
                System.out.println("[JDBC] Step 6: Connection closed. Rows fetched: " + count);
                setStatus("✔ Showing " + count + " record(s).");
            }
        } catch (SQLException ex) {
            showError("SQL Error: " + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════
    //  JDBC OPERATION 3 — UPDATE
    // ════════════════════════════════════════════════════════
    private void updateStudent() {
        String name = tfName.getText().trim();
        String roll = tfRoll.getText().trim();
        String dept = tfDept.getText().trim();

        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Roll Number is required to identify the record.");
            return;
        }

        System.out.println("\n[JDBC] ── UPDATE OPERATION ──────────────────");
        System.out.println("[JDBC] Step 1: Loading driver...");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException ex) { showError(ex.getMessage()); return; }

        System.out.println("[JDBC] Step 2: Connecting...");
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            String sql = "UPDATE students SET name=?, department=? WHERE rollno=?";
            System.out.println("[JDBC] Step 3: PreparedStatement → " + sql);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, dept);
                ps.setString(3, roll);

                System.out.println("[JDBC] Step 4: Executing UPDATE...");
                int rows = ps.executeUpdate();

                System.out.println("[JDBC] Step 5: Rows updated = " + rows);
                System.out.println("[JDBC] Step 6: Connection closed.");

                if (rows > 0) {
                    setStatus("✔ Record updated for Roll No: " + roll);
                    clearFields();
                    viewStudents();
                } else {
                    setStatus("⚠ No record found with Roll No: " + roll);
                }
            }
        } catch (SQLException ex) {
            showError("SQL Error: " + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════
    //  JDBC OPERATION 4 — DELETE
    // ════════════════════════════════════════════════════════
    private void deleteStudent() {
        String roll = tfRoll.getText().trim();
        if (roll.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Roll Number to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete student with Roll No: " + roll + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        System.out.println("\n[JDBC] ── DELETE OPERATION ──────────────────");
        System.out.println("[JDBC] Step 1: Loading driver...");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException ex) { showError(ex.getMessage()); return; }

        System.out.println("[JDBC] Step 2: Connecting...");
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            String sql = "DELETE FROM students WHERE rollno=?";
            System.out.println("[JDBC] Step 3: PreparedStatement → " + sql);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, roll);

                System.out.println("[JDBC] Step 4: Executing DELETE...");
                int rows = ps.executeUpdate();

                System.out.println("[JDBC] Step 5: Rows deleted = " + rows);
                System.out.println("[JDBC] Step 6: Connection closed.");

                if (rows > 0) {
                    setStatus("✔ Record deleted for Roll No: " + roll);
                    clearFields();
                    viewStudents();
                } else {
                    setStatus("⚠ No record found with Roll No: " + roll);
                }
            }
        } catch (SQLException ex) {
            showError("SQL Error: " + ex.getMessage());
        }
    }

    // ── Error helper ─────────────────────────────────────────
    private void showError(String msg) {
        System.err.println("[ERROR] " + msg);
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("✘ Error — see console.");
    }

    // ── Entry point ──────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   JDBC Student Management — Demo     ║");
        System.out.println("║   Watch this console for JDBC steps  ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        SwingUtilities.invokeLater(StudentForm::new);
    }
}
