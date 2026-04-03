package employee.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import net.proteanit.sql.DbUtils;

public class HRDashboard extends JFrame implements ActionListener {

    JTable leaveTable, resignTable;
    JButton refreshBtn, logoutBtn;
    JTabbedPane tabs;

    HRDashboard() {
        setTitle("HR Dashboard");
        setSize(1050, 650);
        setLocation(150, 80);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(new Color(27, 94, 32));
        JLabel title = new JLabel("HR Dashboard - Manage Requests");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Leave Requests",  buildLeaveTab());
        tabs.addTab("Resign Requests", buildResignTab());
        tabs.addTab("All Employees",   buildEmployeeTab());
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(30, 30, 50));

        refreshBtn = new JButton("REFRESH");
        refreshBtn.setBackground(new Color(27, 94, 32));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(this);
        bottom.add(refreshBtn);

        logoutBtn = new JButton("LOGOUT");
        logoutBtn.setBackground(Color.BLACK);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(this);
        bottom.add(logoutBtn);

        add(bottom, BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel buildLeaveTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 255, 240));

        leaveTable = new JTable();
        loadLeaveRequests();

        JScrollPane sp = new JScrollPane(leaveTable);
        panel.add(sp, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(new Color(240, 255, 240));

        JButton approveBtn = new JButton("APPROVE");
        approveBtn.setBackground(new Color(27, 94, 32));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFont(new Font("Arial", Font.BOLD, 13));

        JButton denyBtn = new JButton("DENY");
        denyBtn.setBackground(new Color(183, 28, 28));
        denyBtn.setForeground(Color.WHITE);
        denyBtn.setFont(new Font("Arial", Font.BOLD, 13));

        btnPanel.add(approveBtn);
        btnPanel.add(denyBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(ev -> {
            int row = leaveTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Please select a request first!");
                return;
            }
            int id = (int) leaveTable.getValueAt(row, 0);
            String status = leaveTable.getValueAt(row, 7).toString();
            if (!status.equalsIgnoreCase("PENDING")) {
                JOptionPane.showMessageDialog(null, "This request is already " + status);
                return;
            }
            try {
                conn c = new conn();
                c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 0");
                c.statement.executeUpdate(
                    "UPDATE leave_requests SET status='APPROVED', hr_remark='Leave Approved by HR' WHERE id=" + id);
                c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 1");
                JOptionPane.showMessageDialog(null, "Leave APPROVED successfully!");
                loadLeaveRequests();
            } catch (Exception e) { e.printStackTrace(); }
        });

        denyBtn.addActionListener(ev -> {
            int row = leaveTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Please select a request first!");
                return;
            }
            int id = (int) leaveTable.getValueAt(row, 0);
            String status = leaveTable.getValueAt(row, 7).toString();
            if (!status.equalsIgnoreCase("PENDING")) {
                JOptionPane.showMessageDialog(null, "This request is already " + status);
                return;
            }
            String hrReason = JOptionPane.showInputDialog(null,
                "Enter reason for DENIAL:", "Deny Leave", JOptionPane.WARNING_MESSAGE);
            if (hrReason != null && !hrReason.trim().isEmpty()) {
                try {
                    conn c = new conn();
                    c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 0");
                    c.statement.executeUpdate(
                        "UPDATE leave_requests SET status='DENIED', hr_remark='" +
                        hrReason.trim() + "' WHERE id=" + id);
                    c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 1");
                    JOptionPane.showMessageDialog(null, "Leave DENIED. Reason sent to employee.");
                    loadLeaveRequests();
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        return panel;
    }

    private void loadLeaveRequests() {
        try {
            conn c = new conn();
            ResultSet rs = c.statement.executeQuery(
                "SELECT id, empID, emp_name, leave_type, start_date, end_date, reason, status, hr_remark, applied_on FROM leave_requests ORDER BY applied_on DESC");
            leaveTable.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JPanel buildResignTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 240, 240));

        resignTable = new JTable();
        loadResignRequests();

        JScrollPane sp = new JScrollPane(resignTable);
        panel.add(sp, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(new Color(255, 240, 240));

        JButton acceptBtn = new JButton("ACCEPT RESIGNATION");
        acceptBtn.setBackground(new Color(27, 94, 32));
        acceptBtn.setForeground(Color.WHITE);
        acceptBtn.setFont(new Font("Arial", Font.BOLD, 13));

        JButton rejectBtn = new JButton("REJECT RESIGNATION");
        rejectBtn.setBackground(new Color(183, 28, 28));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFont(new Font("Arial", Font.BOLD, 13));

        btnPanel.add(acceptBtn);
        btnPanel.add(rejectBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        acceptBtn.addActionListener(ev -> {
            int row = resignTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Please select a request first!");
                return;
            }
            int id = (int) resignTable.getValueAt(row, 0);
            String status = resignTable.getValueAt(row, 4).toString();
            if (!status.equalsIgnoreCase("PENDING")) {
                JOptionPane.showMessageDialog(null, "Already processed: " + status);
                return;
            }
            try {
                conn c = new conn();
                c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 0");
                c.statement.executeUpdate(
                    "UPDATE resign_requests SET status='ACCEPTED', hr_remark='Resignation accepted by HR' WHERE id=" + id);
                c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 1");
                JOptionPane.showMessageDialog(null, "Resignation ACCEPTED.");
                loadResignRequests();
            } catch (Exception e) { e.printStackTrace(); }
        });

        rejectBtn.addActionListener(ev -> {
            int row = resignTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Please select a request first!");
                return;
            }
            int id = (int) resignTable.getValueAt(row, 0);
            String status = resignTable.getValueAt(row, 4).toString();
            if (!status.equalsIgnoreCase("PENDING")) {
                JOptionPane.showMessageDialog(null, "Already processed: " + status);
                return;
            }
            String hrReason = JOptionPane.showInputDialog(null,
                "Enter reason for REJECTION:", "Reject Resignation", JOptionPane.WARNING_MESSAGE);
            if (hrReason != null && !hrReason.trim().isEmpty()) {
                try {
                    conn c = new conn();
                    c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 0");
                    c.statement.executeUpdate(
                        "UPDATE resign_requests SET status='REJECTED', hr_remark='" +
                        hrReason.trim() + "' WHERE id=" + id);
                    c.statement.executeUpdate("SET SQL_SAFE_UPDATES = 1");
                    JOptionPane.showMessageDialog(null, "Resignation REJECTED. Reason sent to employee.");
                    loadResignRequests();
                } catch (Exception e) { e.printStackTrace(); }
            }
        });

        return panel;
    }

    private void loadResignRequests() {
        try {
            conn c = new conn();
            ResultSet rs = c.statement.executeQuery(
                "SELECT id, empID, emp_name, reason, status, hr_remark, applied_on FROM resign_requests ORDER BY applied_on DESC");
            resignTable.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JPanel buildEmployeeTab() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable empTable = new JTable();
        try {
            conn c = new conn();
            ResultSet rs = c.statement.executeQuery(
                "SELECT name,fname,dob,salary,address,phone,email,education,designation,empID FROM employee");
            empTable.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception e) { e.printStackTrace(); }
        panel.add(new JScrollPane(empTable), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == refreshBtn) {
            loadLeaveRequests();
            loadResignRequests();
            JOptionPane.showMessageDialog(null, "Refreshed!");
        } else if (e.getSource() == logoutBtn) {
            setVisible(false);
            new Login();
        }
    }

    public static void main(String[] args) {
        new HRDashboard();
    }
}