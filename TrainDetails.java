import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class TrainDetails extends JFrame implements ActionListener {

    int trainNo;
    String journeyDate;
    String username;   // ADD USERNAME

    JLabel lblTitle;
    JLabel lblTrainNo, lblTrainName, lblFrom, lblTo;
    JLabel lblDeparture, lblArrival, lblType, lblDate;

    JButton btnCheckSeats;

    //  UPDATED CONSTRUCTOR
    public TrainDetails(int trainNo, String journeyDate, String username) {

        this.trainNo = trainNo;
        this.journeyDate = journeyDate;
        this.username = username;

        setTitle("Train Ticket Booking - Train Details");
        setSize(450, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("Train Details");
        lblTitle.setBounds(170, 20, 120, 25);
        add(lblTitle);

        lblTrainNo = new JLabel();
        lblTrainNo.setBounds(50, 60, 300, 25);
        add(lblTrainNo);

        lblTrainName = new JLabel();
        lblTrainName.setBounds(50, 90, 300, 25);
        add(lblTrainName);

        lblFrom = new JLabel();
        lblFrom.setBounds(50, 120, 300, 25);
        add(lblFrom);

        lblTo = new JLabel();
        lblTo.setBounds(50, 150, 300, 25);
        add(lblTo);

        lblDeparture = new JLabel();
        lblDeparture.setBounds(50, 180, 300, 25);
        add(lblDeparture);

        lblArrival = new JLabel();
        lblArrival.setBounds(50, 210, 300, 25);
        add(lblArrival);

        lblType = new JLabel();
        lblType.setBounds(50, 240, 300, 25);
        add(lblType);

        lblDate = new JLabel("Journey Date : " + journeyDate);
        lblDate.setBounds(50, 270, 300, 25);
        add(lblDate);

        btnCheckSeats = new JButton("Check Seat Availability");
        btnCheckSeats.setBounds(130, 300, 180, 30);
        add(btnCheckSeats);

        btnCheckSeats.addActionListener(this);

        loadTrainDetails();

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    void loadTrainDetails() {

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM trains WHERE train_no = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, trainNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                lblTrainNo.setText("Train Number : " + rs.getInt("train_no"));
                lblTrainName.setText("Train Name   : " + rs.getString("train_name"));
                lblFrom.setText("From         : " + rs.getString("source"));
                lblTo.setText("To           : " + rs.getString("destination"));
                lblDeparture.setText("Departure   : " + rs.getString("departure_time"));
                lblArrival.setText("Arrival     : " + rs.getString("arrival_time"));
                lblType.setText("Train Type  : " + rs.getString("train_type"));
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading train details");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        //  PASS USERNAME TO NEXT SCREEN
        new SeatAvailability(trainNo, journeyDate, username);
        dispose();
    }
}
