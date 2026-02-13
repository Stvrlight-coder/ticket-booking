import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class SeatAvailability extends JFrame implements ActionListener {

    int trainNo;
    String journeyDate;
    String username;   

    JLabel lblTitle, lblTrain, lblDate, lblSeats, lblFare;
    JComboBox<String> cbClass;
    JComboBox<Integer> cbSeatCount;

    JRadioButton rbLower, rbMiddle, rbUpper, rbSideLower, rbSideUpper;
    ButtonGroup seatGroup;

    JButton btnBook;

    int availableSeats = 0;
    int fare = 0;

    //  UPDATED CONSTRUCTOR
    public SeatAvailability(int trainNo, String journeyDate, String username) {

        this.trainNo = trainNo;
        this.journeyDate = journeyDate;
        this.username = username;

        setTitle("Seat Availability");
        setSize(500, 450);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("Seat Availability");
        lblTitle.setBounds(190, 20, 150, 25);
        add(lblTitle);

        lblTrain = new JLabel("Train No : " + trainNo);
        lblTrain.setBounds(40, 60, 300, 25);
        add(lblTrain);

        lblDate = new JLabel("Journey Date : " + journeyDate);
        lblDate.setBounds(40, 90, 300, 25);
        add(lblDate);

        JLabel lblClass = new JLabel("Select Class:");
        lblClass.setBounds(40, 130, 120, 25);
        add(lblClass);

        cbClass = new JComboBox<>();
        cbClass.addItem("Sleeper");
        cbClass.addItem("General");
        cbClass.addItem("3A");
        cbClass.addItem("2A");
        cbClass.setBounds(160, 130, 120, 25);
        add(cbClass);

        lblSeats = new JLabel("Available Seats : ");
        lblSeats.setBounds(40, 170, 300, 25);
        add(lblSeats);

        lblFare = new JLabel("Fare per Seat : ");
        lblFare.setBounds(40, 200, 300, 25);
        add(lblFare);

        JLabel lblPref = new JLabel("Seat Preference:");
        lblPref.setBounds(40, 240, 200, 25);
        add(lblPref);

        rbLower = new JRadioButton("Lower");
        rbMiddle = new JRadioButton("Middle");
        rbUpper = new JRadioButton("Upper");
        rbSideLower = new JRadioButton("Side Lower");
        rbSideUpper = new JRadioButton("Side Upper");

        rbLower.setBounds(40, 270, 100, 25);
        rbMiddle.setBounds(150, 270, 100, 25);
        rbUpper.setBounds(260, 270, 100, 25);
        rbSideLower.setBounds(40, 300, 120, 25);
        rbSideUpper.setBounds(170, 300, 120, 25);

        seatGroup = new ButtonGroup();
        seatGroup.add(rbLower);
        seatGroup.add(rbMiddle);
        seatGroup.add(rbUpper);
        seatGroup.add(rbSideLower);
        seatGroup.add(rbSideUpper);

        add(rbLower); add(rbMiddle); add(rbUpper);
        add(rbSideLower); add(rbSideUpper);

        JLabel lblCount = new JLabel("Number of Seats:");
        lblCount.setBounds(40, 330, 150, 25);
        add(lblCount);

        cbSeatCount = new JComboBox<>();
        for (int i = 1; i <= 5; i++) cbSeatCount.addItem(i);
        cbSeatCount.setBounds(190, 330, 60, 25);
        add(cbSeatCount);

        btnBook = new JButton("Proceed to Booking");
        btnBook.setBounds(150, 370, 200, 30);
        add(btnBook);

        btnBook.addActionListener(this);
        cbClass.addActionListener(this);

        loadSeatData();

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    void loadSeatData() {
        try {
            Connection con = DBConnection.getConnection();

            String sql =
                "SELECT available_seats, price FROM seats " +
                "WHERE train_no=? AND class=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, trainNo);
            ps.setString(2, cbClass.getSelectedItem().toString());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                availableSeats = rs.getInt("available_seats");
                fare = rs.getInt("price");

                lblSeats.setText("Available Seats : " + availableSeats);
                lblFare.setText("Fare per Seat : ₹ " + fare);
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading seat data");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == cbClass) {
            loadSeatData();
            return;
        }

        if (seatGroup.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Select seat preference");
            return;
        }

        int seatCount = (int) cbSeatCount.getSelectedItem();

        if (seatCount > availableSeats) {
            JOptionPane.showMessageDialog(this, "Not enough seats");
            return;
        }

        String preference =
            rbLower.isSelected() ? "Lower" :
            rbMiddle.isSelected() ? "Middle" :
            rbUpper.isSelected() ? "Upper" :
            rbSideLower.isSelected() ? "Side Lower" :
            "Side Upper";

        // PASS USERNAME TO BOOKING
        new Booking(
            trainNo,
            journeyDate,
            cbClass.getSelectedItem().toString(),
            seatCount,
            preference,
            fare,
            username
        );
        dispose();
    }
}
