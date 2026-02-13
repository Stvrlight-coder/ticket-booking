import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends JFrame implements ActionListener {

    // UI Components
    JLabel lblTitle, lblUser, lblPass;
    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin;

    // Constructor: Builds the login UI
    public Login() {

        setTitle("Train Ticket Booking - Login");
        setSize(400, 260);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("User Login");
        lblTitle.setBounds(160, 20, 120, 25);
        add(lblTitle);

        lblUser = new JLabel("Username / Phone:");
        lblUser.setBounds(40, 70, 120, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(170, 70, 150, 25);
        add(txtUser);

        lblPass = new JLabel("Password:");
        lblPass.setBounds(40, 110, 100, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(170, 110, 150, 25);
        add(txtPass);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(150, 160, 100, 30);
        add(btnLogin);

        // Register button click event
        btnLogin.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Handles login button click
    public void actionPerformed(ActionEvent e) {

        String userInput = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        // Validate empty fields
        if (userInput.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required");
            return;
        }

        try {
            // Establish database connection
            Connection con = DBConnection.getConnection();

            // Query checks login using username OR phone number
            String sql =
                "SELECT * FROM users WHERE (username=? OR phone=?) AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, userInput);
            ps.setString(2, userInput);
            ps.setString(3, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                JOptionPane.showMessageDialog(this, "Login Successful");

                // Always fetch actual username from database
                // This ensures correct mapping for dashboard and bookings
                String username = rs.getString("username");

                // Open dashboard with correct username
                new UserDashboard(username);
                this.dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid login details");
            }

            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Login Error");
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}
