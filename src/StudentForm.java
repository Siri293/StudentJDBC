import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class StudentForm extends JFrame implements ActionListener {

    // Input Fields
    JTextField tfName = new JTextField(15);
    JTextField tfRoll = new JTextField(15);
    JTextField tfDept = new JTextField(15);
    JTextArea  taOutput = new JTextArea(10, 35);

    // DB Credentials
    static final String URL  = "jdbc:mysql://localhost:3306/school_db";
    static final String USER = "root";
    static final String PASS = "root293"; // change this

    // Build Window
    StudentForm() {
        setTitle("Student JDBC");
        setSize(450, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        add(new JLabel("Name:"));        add(tfName);
        add(new JLabel("Roll No:"));     add(tfRoll);
        add(new JLabel("Department:"));  add(tfDept);

        for (String s : new String[]{"Insert","View","Update","Delete"}) {
            JButton b = new JButton(s);
            b.addActionListener(this);
            add(b);
        }

        taOutput.setEditable(false);
        add(new JScrollPane(taOutput));
        setVisible(true);
    }

    // Button Click Handler
    public void actionPerformed(ActionEvent e) {
        String name = tfName.getText().trim();
        String roll = tfRoll.getText().trim();
        String dept = tfDept.getText().trim();

        switch (e.getActionCommand()) {
            case "Insert": insert(name, roll, dept); break;
            case "View":   view();                   break;
            case "Update": update(name, roll, dept); break;
            case "Delete": delete(roll);             break;
        }
    }

    // JDBC Step 1 & 2 — Load Driver + Connect
    Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");        // Step 1: Load Driver
        return DriverManager.getConnection(URL, USER, PASS); // Step 2: Connect
    }

    // INSERT
    void insert(String name, String roll, String dept) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(  // Step 3: Prepare
                "INSERT INTO students(name,rollno,department) VALUES(?,?,?)");
            ps.setString(1, name);
            ps.setString(2, roll);
            ps.setString(3, dept);
            int rows = ps.executeUpdate();                // Step 4: Execute
            taOutput.setText("✔ Inserted! Rows affected: " + rows); // Step 5
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }                                                     // Step 6: Auto Close

    // VIEW
    void view() {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(  // Step 3: Prepare
                "SELECT * FROM students");
            ResultSet rs = ps.executeQuery();             // Step 4: Execute
            StringBuilder sb = new StringBuilder("Name | Roll | Department\n");
            sb.append("-------------------------------\n");
            while (rs.next()) {                           // Step 5: Process
                sb.append(rs.getString("name"))
                  .append(" | ")
                  .append(rs.getString("rollno"))
                  .append(" | ")
                  .append(rs.getString("department"))
                  .append("\n");
            }
            taOutput.setText(sb.toString());
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }                                                     // Step 6: Auto Close

    // UPDATE
    void update(String name, String roll, String dept) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(  // Step 3: Prepare
                "UPDATE students SET name=?,department=? WHERE rollno=?");
            ps.setString(1, name);
            ps.setString(2, dept);
            ps.setString(3, roll);
            int rows = ps.executeUpdate();                // Step 4: Execute
            taOutput.setText(rows > 0 ? "✔ Updated!" : "⚠ Roll No not found."); // Step 5
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }                                                     // Step 6: Auto Close

    // DELETE
    void delete(String roll) {
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(  // Step 3: Prepare
                "DELETE FROM students WHERE rollno=?");
            ps.setString(1, roll);
            int rows = ps.executeUpdate();                // Step 4: Execute
            taOutput.setText(rows > 0 ? "✔ Deleted!" : "⚠ Roll No not found."); // Step 5
        } catch (Exception ex) {
            taOutput.setText("Error: " + ex.getMessage());
        }
    }                                                     // Step 6: Auto Close

    // Main
    public static void main(String[] args) {
        new StudentForm();
    }
}
