import javax.swing.*;
import java.awt.event.*;

public class UserDashboard extends JFrame implements ActionListener {

    String username;

    JButton btnSearch, btnMyBookings, btnLogout;

    public UserDashboard(String username) {

        this.username = username;

        setTitle("User Dashboard");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel lblWelcome = new JLabel("Welcome, " + username);
        lblWelcome.setBounds(120, 30, 200, 25);
        add(lblWelcome);

        btnSearch = new JButton("Search Trains");
        btnSearch.setBounds(110, 80, 160, 30);
        add(btnSearch);

        btnMyBookings = new JButton("My Bookings");
        btnMyBookings.setBounds(110, 130, 160, 30);
        add(btnMyBookings);

        btnLogout = new JButton("Logout");
        btnLogout.setBounds(110, 180, 160, 30);
        add(btnLogout);

        btnSearch.addActionListener(this);
        btnMyBookings.addActionListener(this);
        btnLogout.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnSearch) {
            new SearchTrain();   // ✅ NO USERNAME
            dispose();
        }

        if (e.getSource() == btnMyBookings) {
            new MyBookings(username);
            dispose();
        }

        if (e.getSource() == btnLogout) {
            new Login();
            dispose();
        }
    }
}
