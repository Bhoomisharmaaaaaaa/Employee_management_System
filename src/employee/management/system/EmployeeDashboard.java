package employee.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EmployeeDashboard extends JFrame implements ActionListener {

    String empID, empName;
    JButton leaveBtn, resignBtn, logoutBtn, viewStatusBtn;
    JTabbedPane tabs;

    EmployeeDashboard(String empID, String empName) {
        this.empID   = empID;
        this.empName = empName;

        setTitle("Employee Dashboard — " + empName);
        setSize(800, 600);
        setLocation(250, 80);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ── Top Header ──
        JPanel header = new JPanel();
        header.setBackground(new Color(13, 71, 161));
        header.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 12));

        JLabel title = new JLabel("Welcome, " + empName + "   |   ID: " + empID);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ── Tabs ──
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));

        tabs.addTab("My Details",    buildDetailsPanel());
        tabs.addTab("Apply Leave",   buildLeavePanel());
        tabs.addTab("Apply Resign",  buildResignPanel());
        tabs.addTab("My Requests",   buildStatusPanel());

        add(tabs, BorderLayout.CENTER);

        // ── Bottom logout ──
        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(30, 30, 50));
        logoutBtn = new JButton("LOGOUT");
        logoutBtn.setBackground(Color.BLACK);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(this);
        bottom.add(logoutBtn);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ══════════════════════════════════════════
    //  TAB 1 — My Details
    // ══════════════════════════════════════════
    private JPanel buildDetailsPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(220, 235, 255));

        String[] labels = {"Name","Father's Name","DOB","Salary","Address",
                           "Phone","Email","Education","Designation","Aadhar"};
        String[] fields = {"name","fname","dob","salary","address",
                           "phone","email","education","designation","aadhar"};
        try {
            conn c = new conn();
            ResultSet rs = c.statement.executeQuery(
                "SELECT * FROM employee WHERE empID='" + empID + "'");
            if (rs.next()) {
                for (int i = 0; i < labels.length; i++) {
                    JLabel lbl = new JLabel(labels[i] + ":");
                    lbl.setBounds(60, 30 + i * 45, 160, 30);
                    lbl.setFont(new Font("Arial", Font.BOLD, 13));
                    panel.add(lbl);

                    JLabel val = new JLabel(rs.getString(fields[i]));
                    val.setBounds(240, 30 + i * 45, 300, 30);
                    val.setFont(new Font("Arial", Font.PLAIN, 13));
                    panel.add(val);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }

        return panel;
    }

    // ══════════════════════════════════════════
    //  TAB 2 — Apply Leave
    // ══════════════════════════════════════════
    private JPanel buildLeavePanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(220, 255, 220));

        JLabel heading = new JLabel("Leave Application Form");
        heading.setBounds(200, 20, 300, 35);
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(heading);

        // Leave Type
        JLabel lblType = new JLabel("Leave Type:");
        lblType.setBounds(60, 80, 130, 30);
        lblType.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(lblType);

        String[] types = {"Sick Leave", "Casual Leave", "Earned Leave",
                          "Maternity Leave", "Emergency Leave"};
        JComboBox<String> leaveType = new JComboBox<>(types);
        leaveType.setBounds(200, 80, 200, 30);
        panel.add(leaveType);

        // Start Date
        JLabel lblStart = new JLabel("Start Date:");
        lblStart.setBounds(60, 130, 130, 30);
        lblStart.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(lblStart);

        JTextField startDate = new JTextField("DD/MM/YYYY");
        startDate.setBounds(200, 130, 200, 30);
        startDate.setForeground(Color.GRAY);
        startDate.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (startDate.getText().equals("DD/MM/YYYY")) {
                    startDate.setText("");
                    startDate.setForeground(Color.BLACK);
                }
            }
        });
        panel.add(startDate);

        // End Date
        JLabel lblEnd = new JLabel("End Date:");
        lblEnd.setBounds(60, 180, 130, 30);
        lblEnd.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(lblEnd);

        JTextField endDate = new JTextField("DD/MM/YYYY");
        endDate.setBounds(200, 180, 200, 30);
        endDate.setForeground(Color.GRAY);
        endDate.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (endDate.getText().equals("DD/MM/YYYY")) {
                    endDate.setText("");
                    endDate.setForeground(Color.BLACK);
                }
            }
        });
        panel.add(endDate);

        // Reason
        JLabel lblReason = new JLabel("Reason:");
        lblReason.setBounds(60, 230, 130, 30);
        lblReason.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(lblReason);

        JTextArea reason = new JTextArea();
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(reason);
        sp.setBounds(200, 230, 350, 100);
        panel.add(sp);

        // Submit Button
        JButton submit = new JButton("SUBMIT LEAVE REQUEST");
        submit.setBounds(200, 360, 250, 40);
        submit.setBackground(new Color(13, 71, 161));
        submit.setForeground(Color.WHITE);
        submit.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(submit);

        submit.addActionListener(ev -> {
            String type  = (String) leaveType.getSelectedItem();
            String start = startDate.getText().trim();
            String end   = endDate.getText().trim();
            String rsn   = reason.getText().trim();

            if (start.isEmpty() || end.isEmpty() || rsn.isEmpty()
                    || start.equals("DD/MM/YYYY") || end.equals("DD/MM/YYYY")) {
                JOptionPane.showMessageDialog(null, "Please fill all fields!");
                return;
            }

            try {
                conn c = new conn();
                String query = "INSERT INTO leave_requests " +
                    "(empID, emp_name, leave_type, start_date, end_date, reason) VALUES ('" +
                    empID + "','" + empName + "','" + type + "','" +
                    start + "','" + end + "','" + rsn + "')";
                c.statement.executeUpdate(query);
                JOptionPane.showMessageDialog(null,
                    "Leave request submitted!\nHR will review it shortly.");
                // clear fields
                startDate.setText("DD/MM/YYYY");
                startDate.setForeground(Color.GRAY);
                endDate.setText("DD/MM/YYYY");
                endDate.setForeground(Color.GRAY);
                reason.setText("");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        return panel;
    }

    // ══════════════════════════════════════════
    //  TAB 3 — Apply Resign
    // ══════════════════════════════════════════
    private JPanel buildResignPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(255, 220, 220));

        JLabel heading = new JLabel("Resignation Request");
        heading.setBounds(200, 30, 300, 35);
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setForeground(new Color(150, 0, 0));
        panel.add(heading);

        JLabel warn = new JLabel("⚠ This will be sent to HR for approval.");
        warn.setBounds(150, 70, 400, 25);
        warn.setFont(new Font("Arial", Font.ITALIC, 13));
        warn.setForeground(Color.DARK_GRAY);
        panel.add(warn);

        JLabel lblReason = new JLabel("Reason for Resign:");
        lblReason.setBounds(60, 130, 180, 30);
        lblReason.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(lblReason);

        JTextArea reason = new JTextArea();
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(reason);
        sp.setBounds(60, 170, 500, 130);
        panel.add(sp);

        JButton submit = new JButton("SUBMIT RESIGNATION");
        submit.setBounds(200, 330, 220, 40);
        submit.setBackground(new Color(183, 28, 28));
        submit.setForeground(Color.WHITE);
        submit.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(submit);

        submit.addActionListener(ev -> {
            String rsn = reason.getText().trim();
            if (rsn.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter a reason!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(null,
                "Are you sure you want to resign?\nThis will be sent to HR.",
                "Confirm Resignation", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    conn c = new conn();
                    String query = "INSERT INTO resign_requests " +
                        "(empID, emp_name, reason) VALUES ('" +
                        empID + "','" + empName + "','" + rsn + "')";
                    c.statement.executeUpdate(query);
                    JOptionPane.showMessageDialog(null,
                        "Resignation submitted!\nHR will contact you.");
                    reason.setText("");
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        return panel;
    }

    // ══════════════════════════════════════════
    //  TAB 4 — My Request Status
    // ══════════════════════════════════════════
    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 240, 255));

        JLabel heading = new JLabel("My Leave & Resign Request Status");
        heading.setBounds(150, 15, 400, 30);
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(heading);

        JTextArea statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusArea.setBackground(new Color(245, 245, 255));
        JScrollPane sp = new JScrollPane(statusArea);
        sp.setBounds(30, 60, 700, 400);
        panel.add(sp);

        // Load status
        StringBuilder sb = new StringBuilder();
        try {
            conn c = new conn();

            // Leave requests
            sb.append("══════════ LEAVE REQUESTS ══════════\n\n");
            ResultSet rs = c.statement.executeQuery(
                "SELECT * FROM leave_requests WHERE empID='" + empID + "' ORDER BY applied_on DESC");
            boolean found = false;
            while (rs.next()) {
                found = true;
                sb.append("Type    : ").append(rs.getString("leave_type")).append("\n");
                sb.append("From    : ").append(rs.getString("start_date"))
                  .append("  To: ").append(rs.getString("end_date")).append("\n");
                sb.append("Reason  : ").append(rs.getString("reason")).append("\n");
                sb.append("Status  : ").append(rs.getString("status")).append("\n");
                if (!rs.getString("status").equals("PENDING")) {
                    sb.append("HR Note : ").append(rs.getString("hr_remark")).append("\n");
                }
                sb.append("Applied : ").append(rs.getString("applied_on")).append("\n");
                sb.append("────────────────────────────────────\n\n");
            }
            if (!found) sb.append("No leave requests found.\n\n");

            // Resign requests
            sb.append("\n══════════ RESIGN REQUESTS ══════════\n\n");
            rs = c.statement.executeQuery(
                "SELECT * FROM resign_requests WHERE empID='" + empID + "' ORDER BY applied_on DESC");
            found = false;
            while (rs.next()) {
                found = true;
                sb.append("Reason  : ").append(rs.getString("reason")).append("\n");
                sb.append("Status  : ").append(rs.getString("status")).append("\n");
                if (!rs.getString("status").equals("PENDING")) {
                    sb.append("HR Note : ").append(rs.getString("hr_remark")).append("\n");
                }
                sb.append("Applied : ").append(rs.getString("applied_on")).append("\n");
                sb.append("────────────────────────────────────\n\n");
            }
            if (!found) sb.append("No resign requests found.\n");

        } catch (Exception e) { e.printStackTrace(); }

        statusArea.setText(sb.toString());
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutBtn) {
            setVisible(false);
            new Login();
        }
    }

    public static void main(String[] args) {
        new EmployeeDashboard("EMP001", "Test Employee");
    }
}