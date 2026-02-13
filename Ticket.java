import javax.swing.*;
import java.sql.*;

public class Ticket extends JFrame {

    int bookingId;

    JLabel lblTitle;
    JLabel lblBooking, lblTrain, lblDate, lblClass;
    JLabel lblSeats, lblPref, lblName, lblAge, lblGender, lblStatus;

    public Ticket(int bookingId) {

        this.bookingId = bookingId;

        setTitle("Ticket Details");
        setSize(450, 420);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("Ticket Confirmed");
        lblTitle.setBounds(160, 20, 200, 25);
        add(lblTitle);

        lblBooking = new JLabel();
        lblBooking.setBounds(40, 60, 300, 25);
        add(lblBooking);

        lblTrain = new JLabel();
        lblTrain.setBounds(40, 90, 300, 25);
        add(lblTrain);

        lblDate = new JLabel();
        lblDate.setBounds(40, 120, 300, 25);
        add(lblDate);

        lblClass = new JLabel();
        lblClass.setBounds(40, 150, 300, 25);
        add(lblClass);

        lblSeats = new JLabel();
        lblSeats.setBounds(40, 180, 300, 25);
        add(lblSeats);

        lblPref = new JLabel();
        lblPref.setBounds(40, 210, 300, 25);
        add(lblPref);

        lblName = new JLabel();
        lblName.setBounds(40, 240, 300, 25);
        add(lblName);

        lblAge = new JLabel();
        lblAge.setBounds(40, 270, 300, 25);
        add(lblAge);

        lblGender = new JLabel();
        lblGender.setBounds(40, 300, 300, 25);
        add(lblGender);

        lblStatus = new JLabel();
        lblStatus.setBounds(40, 330, 300, 25);
        add(lblStatus);

        JButton btnExit = new JButton("Exit");
        btnExit.setBounds(170, 360, 100, 30);
        btnExit.addActionListener(e -> System.exit(0));
        add(btnExit);

        loadTicketDetails();

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    void loadTicketDetails() {

        try {
            Connection con = DBConnection.getConnection();

            String sql =
                "SELECT * FROM bookings WHERE booking_id = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, bookingId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                lblBooking.setText("Booking ID : " + rs.getInt("booking_id"));
                lblTrain.setText("Train No : " + rs.getInt("train_no"));
                lblDate.setText("Journey Date : " + rs.getString("journey_date"));
                lblClass.setText("Class : " + rs.getString("class"));
                lblSeats.setText("Seats Booked : " + rs.getInt("seat_count"));
                lblPref.setText("Seat Preference : " + rs.getString("seat_preference"));

                lblName.setText("Passenger Name : " + rs.getString("passenger_name"));
                lblAge.setText("Age : " + rs.getInt("age"));
                lblGender.setText("Gender : " + rs.getString("gender"));

                lblStatus.setText("Status : " + rs.getString("status"));

            } else {
                JOptionPane.showMessageDialog(this, "No ticket found");
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading ticket details");
            e.printStackTrace();
        }
    }
}
