import javax.swing.*;
import java.sql.*;

public class MyBookings extends JFrame {

    // Stores currently logged-in username
    String username;

    // Table to display booking data
    JTable table;

    // Constructor receives username from Dashboard
    public MyBookings(String username) {

        this.username = username;

        setTitle("My Bookings");
        setSize(800, 400);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel lblTitle = new JLabel("My Bookings");
        lblTitle.setBounds(350, 20, 150, 25);
        add(lblTitle);

        // Column headers for JTable
        String[] cols = {
            "Booking ID", "Train No", "Date",
            "Class", "Seats", "Preference", "Status"
        };

        // Fetch user-specific data
        Object[][] data = getData();

        table = new JTable(data, cols);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(30, 60, 720, 260);
        add(sp);

        // Back button returns to Dashboard
        JButton btnBack = new JButton("Back");
        btnBack.setBounds(350, 330, 100, 30);
        btnBack.addActionListener(e -> {
            new UserDashboard(username);
            dispose();
        });
        add(btnBack);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Fetch bookings belonging only to logged-in user
    private Object[][] getData() {

        try {
            Connection con = DBConnection.getConnection();

            // Query filters bookings by username
            PreparedStatement ps =
                con.prepareStatement(
                    "SELECT booking_id, train_no, journey_date, class, seat_count, seat_preference, status " +
                    "FROM bookings WHERE username = ?"
                );

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            // Move cursor to last row to count total records
            rs.last();
            int rows = rs.getRow();
            rs.beforeFirst();

            // If no records found, return empty table
            if (rows == 0) {
                con.close();
                return new Object[0][7];
            }

            Object[][] data = new Object[rows][7];

            int i = 0;

            // Store result set data into 2D array
            while (rs.next()) {
                data[i][0] = rs.getInt("booking_id");
                data[i][1] = rs.getInt("train_no");
                data[i][2] = rs.getString("journey_date");
                data[i][3] = rs.getString("class");
                data[i][4] = rs.getInt("seat_count");
                data[i][5] = rs.getString("seat_preference");
                data[i][6] = rs.getString("status");
                i++;
            }

            con.close();
            return data;

        } catch (Exception e) {
            // In case of any error, return empty table
            return new Object[0][7];
        }
    }
}
