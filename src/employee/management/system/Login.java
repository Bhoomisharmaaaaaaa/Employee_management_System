package employee.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;

class BackgroundPAnel extends JPanel {
    private Image BackgroundImage;

    BackgroundPAnel(Image image) {
        this.BackgroundImage = image;
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(BackgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
}

public class Login extends JFrame implements ActionListener {

    JTextField tusername;
    JPasswordField tpassword;
    JButton login, back, empBtn, adminBtn, hrBtn;
    JLabel username, password, imgg, chooseLabel, selectedLabel;
    String selectedRole = "";

    Login() {
        ImageIcon bgIcon = new ImageIcon(ClassLoader.getSystemResource("icons/LoginB.jpg"));
        Image bgImage = bgIcon.getImage();
        BackgroundPAnel bgPanel = new BackgroundPAnel(bgImage);
        setContentPane(bgPanel);

        JLabel title = new JLabel("Employee Management System");
        title.setBounds(130, 10, 320, 30);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        bgPanel.add(title);

        username = new JLabel("Username / EmpID");
        username.setBounds(40, 60, 150, 30);
        username.setForeground(Color.WHITE);
        bgPanel.add(username);

        tusername = new JTextField();
        tusername.setBounds(200, 60, 150, 30);
        bgPanel.add(tusername);

        password = new JLabel("Password");
        password.setBounds(40, 100, 100, 30);
        password.setForeground(Color.WHITE);
        bgPanel.add(password);

        tpassword = new JPasswordField();
        tpassword.setBounds(200, 100, 150, 30);
        bgPanel.add(tpassword);

        chooseLabel = new JLabel("Login As:");
        chooseLabel.setBounds(40, 145, 100, 30);
        chooseLabel.setForeground(Color.WHITE);
        bgPanel.add(chooseLabel);

        // 3 role buttons
        empBtn = new JButton("EMPLOYEE");
        empBtn.setBounds(40, 180, 110, 30);
        empBtn.setBackground(new Color(0, 100, 200));
        empBtn.setForeground(Color.WHITE);
        empBtn.addActionListener(this);
        bgPanel.add(empBtn);

        adminBtn = new JButton("ADMIN");
        adminBtn.setBounds(160, 180, 110, 30);
        adminBtn.setBackground(new Color(180, 0, 0));
        adminBtn.setForeground(Color.WHITE);
        adminBtn.addActionListener(this);
        bgPanel.add(adminBtn);

        hrBtn = new JButton("HR");
        hrBtn.setBounds(280, 180, 110, 30);
        hrBtn.setBackground(new Color(0, 150, 0));
        hrBtn.setForeground(Color.WHITE);
        hrBtn.addActionListener(this);
        bgPanel.add(hrBtn);

        selectedLabel = new JLabel("No role selected");
        selectedLabel.setBounds(40, 215, 300, 25);
        selectedLabel.setForeground(Color.YELLOW);
        bgPanel.add(selectedLabel);

        login = new JButton("LOGIN");
        login.setBounds(150, 250, 150, 30);
        login.setBackground(Color.BLACK);
        login.setForeground(Color.WHITE);
        login.addActionListener(this);
        bgPanel.add(login);

        back = new JButton("BACK");
        back.setBounds(150, 290, 150, 30);
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.addActionListener(this);
        bgPanel.add(back);

        ImageIcon i11 = new ImageIcon(ClassLoader.getSystemResource("icons/second.jpg"));
        Image i22 = i11.getImage().getScaledInstance(250, 300, Image.SCALE_DEFAULT);
        imgg = new JLabel(new ImageIcon(i22));
        imgg.setBounds(420, 10, 250, 300);
        bgPanel.add(imgg);

        setSize(700, 400);
        setLocation(400, 200);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == empBtn) {
            selectedRole = "EMPLOYEE";
            empBtn.setBackground(new Color(0, 60, 150));
            adminBtn.setBackground(new Color(180, 0, 0));
            hrBtn.setBackground(new Color(0, 150, 0));
            selectedLabel.setText("Selected: EMPLOYEE  (use your EmpID as username & password)");

        } else if (e.getSource() == adminBtn) {
            selectedRole = "ADMIN";
            adminBtn.setBackground(new Color(120, 0, 0));
            empBtn.setBackground(new Color(0, 100, 200));
            hrBtn.setBackground(new Color(0, 150, 0));
            selectedLabel.setText("Selected: ADMIN");

        } else if (e.getSource() == hrBtn) {
            selectedRole = "HR";
            hrBtn.setBackground(new Color(0, 100, 0));
            empBtn.setBackground(new Color(0, 100, 200));
            adminBtn.setBackground(new Color(180, 0, 0));
            selectedLabel.setText("Selected: HR");

        } else if (e.getSource() == login) {

            if (selectedRole.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select a role first!");
                return;
            }

            try {
                String uname = tusername.getText();
                String pword = tpassword.getText();
                conn conn = new conn();

                if (selectedRole.equals("EMPLOYEE")) {
                    //  Employee logs in via employee table using empID
                    String query = "SELECT * FROM employee WHERE empID='" + uname + "' AND password='" + pword + "'";
                    ResultSet rs = conn.statement.executeQuery(query);

                    if (rs.next()) {
                        String empName = rs.getString("name");
                        // log it
                        conn.statement.executeUpdate("INSERT INTO login_log (username, role) VALUES ('" + uname + "', 'EMPLOYEE')");
                        setVisible(false);
                        new EmployeeDashboard(uname, empName);
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid Employee ID or Password!\nHint: Default password is your Employee ID");
                    }

                } else {
                    // ✅ ADMIN or HR logs in via login table
                    String query = "SELECT * FROM login WHERE username='" + uname + "' AND password='" + pword + "' AND role='" + selectedRole + "'";
                    ResultSet rs = conn.statement.executeQuery(query);

                    if (rs.next()) {
                        conn.statement.executeUpdate("INSERT INTO login_log (username, role) VALUES ('" + uname + "', '" + selectedRole + "')");
                        setVisible(false);

                        if (selectedRole.equals("ADMIN")) {
                            new Main_class();
                        } else {
                            new HRDashboard();
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid credentials for " + selectedRole + "!");
                    }
                }

            } catch (Exception E) {
                E.printStackTrace();
            }

        } else if (e.getSource() == back) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}