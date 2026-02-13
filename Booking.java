import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Booking extends JFrame implements ActionListener {

    // Booking details received from previous screen
    int trainNo, seatCount, fare;
    String journeyDate, travelClass, seatPreference, username;

    // UI Components
    JTextField txtName, txtAge;
    JRadioButton rbMale, rbFemale, rbOther;
    ButtonGroup genderGroup;
    JButton btnConfirm;

    // Constructor receives booking information and logged-in username
    public Booking(int trainNo, String journeyDate, String travelClass,
                   int seatCount, String seatPreference, int fare, String username) {

        this.trainNo = trainNo;
        this.journeyDate = journeyDate;
        this.travelClass = travelClass;
        this.seatCount = seatCount;
        this.seatPreference = seatPreference;
        this.fare = fare;
        this.username = username;

        setTitle("Booking");
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        // Passenger Name
        JLabel lblName = new JLabel("Passenger Name:");
        lblName.setBounds(40, 40, 120, 25);
        add(lblName);

        txtName = new JTextField();
        txtName.setBounds(180, 40, 150, 25);
        add(txtName);

        // Passenger Age
        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(40, 80, 120, 25);
        add(lblAge);

        txtAge = new JTextField();
        txtAge.setBounds(180, 80, 150, 25);
        add(txtAge);

        // Gender Selection
        JLabel lblGender = new JLabel("Gender:");
        lblGender.setBounds(40, 120, 120, 25);
        add(lblGender);

        rbMale = new JRadioButton("Male");
        rbFemale = new JRadioButton("Female");
        rbOther = new JRadioButton("Other");

        rbMale.setBounds(180, 120, 70, 25);
        rbFemale.setBounds(250, 120, 80, 25);
        rbOther.setBounds(330, 120, 80, 25);

        genderGroup = new ButtonGroup();
        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        genderGroup.add(rbOther);

        add(rbMale);
        add(rbFemale);
        add(rbOther);

        // Confirm Button
        btnConfirm = new JButton("Proceed to Payment");
        btnConfirm.setBounds(120, 200, 160, 30);
        add(btnConfirm);

        btnConfirm.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // Validate mandatory fields
        if (txtName.getText().isEmpty() || txtAge.getText().isEmpty()
                || genderGroup.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Fill all fields");
            return;
        }

        int age;

        // Validate age as numeric input
        try {
            age = Integer.parseInt(txtAge.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be numeric");
            return;
        }

        String gender =
            rbMale.isSelected() ? "Male" :
            rbFemale.isSelected() ? "Female" : "Other";

        try {
            Connection con = DBConnection.getConnection();

            // Insert booking with logged-in username
            String sql =
                "INSERT INTO bookings " +
                "(username, train_no, journey_date, class, seat_count, seat_preference, " +
                "passenger_name, age, gender, status) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, username);            
            ps.setInt(2, trainNo);
            ps.setString(3, journeyDate);
            ps.setString(4, travelClass);
            ps.setInt(5, seatCount);
            ps.setString(6, seatPreference);
            ps.setString(7, txtName.getText());
            ps.setInt(8, age);
            ps.setString(9, gender);
            ps.setString(10, "PENDING");

            ps.executeUpdate();

            // Retrieve generated booking ID
            ResultSet rs = ps.getGeneratedKeys();
            int bookingId = 0;
            if (rs.next()) {
                bookingId = rs.getInt(1);
            }

            con.close();

            // Proceed to payment screen
            new Payment(bookingId, seatCount * fare);
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Booking Failed");
        }
    }
}
