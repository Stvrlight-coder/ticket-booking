import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Register extends JFrame implements ActionListener {

    JLabel lblTitle, lblUser, lblPhone, lblPass, lblConfirm;
    JTextField txtUser, txtPhone;
    JPasswordField txtPass, txtConfirm;
    JButton btnRegister, btnLogin;

    public Register() {

        setTitle("Train Ticket Booking - Register");
        setSize(420, 360);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("User Registration");
        lblTitle.setBounds(150, 20, 150, 25);
        add(lblTitle);

        lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 60, 100, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(180, 60, 150, 25);
        add(txtUser);

        lblPhone = new JLabel("Phone No:");
        lblPhone.setBounds(50, 100, 100, 25);
        add(lblPhone);

        txtPhone = new JTextField();
        txtPhone.setBounds(180, 100, 150, 25);
        add(txtPhone);

        lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 140, 100, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(180, 140, 150, 25);
        add(txtPass);

        lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setBounds(50, 180, 120, 25);
        add(lblConfirm);

        txtConfirm = new JPasswordField();
        txtConfirm.setBounds(180, 180, 150, 25);
        add(txtConfirm);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(90, 240, 100, 30);
        add(btnRegister);

        btnLogin = new JButton("Go to Login");
        btnLogin.setBounds(210, 240, 120, 30);
        add(btnLogin);

        btnRegister.addActionListener(this);
        btnLogin.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void actionPerformed(ActionEvent e) {

        // LOGIN BUTTON
        if (e.getSource() == btnLogin) {
            new Login();
            this.dispose();
            return;
        }

        String username = txtUser.getText().trim();
        String phone = txtPhone.getText().trim();
        String password = new String(txtPass.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        // EMPTY FIELD CHECK
        if (username.isEmpty() || phone.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are mandatory");
            return;
        }

        // PASSWORD MATCH
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            // CHECK DUPLICATE USERNAME
            PreparedStatement ps1 =
                con.prepareStatement("SELECT * FROM users WHERE username=?");
            ps1.setString(1, username);
            ResultSet rs1 = ps1.executeQuery();

            if (rs1.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists");
                con.close();
                return;
            }

            // CHECK DUPLICATE PHONE
            PreparedStatement ps2 =
                con.prepareStatement("SELECT * FROM users WHERE phone=?");
            ps2.setString(1, phone);
            ResultSet rs2 = ps2.executeQuery();

            if (rs2.next()) {
                JOptionPane.showMessageDialog(this, "Phone number already registered");
                con.close();
                return;
            }

            // INSERT USER
            PreparedStatement ps3 =
                con.prepareStatement(
                    "INSERT INTO users(username, phone, password) VALUES (?, ?, ?)"
                );

            ps3.setString(1, username);
            ps3.setString(2, phone);
            ps3.setString(3, password);

            ps3.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registered Successfully");

            new Login();
            this.dispose();

            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Registration Failed");
        }
    }

    public static void main(String[] args) {
        new Register();
    }
}
