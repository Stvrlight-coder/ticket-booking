import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Payment extends JFrame implements ActionListener {

    int bookingId;
    int amount;

    JLabel lblTitle, lblBooking, lblAmount;
    JRadioButton rbUPI, rbDebit, rbCredit, rbNet;
    ButtonGroup paymentGroup;
    JButton btnPay;

    public Payment(int bookingId, int amount) {

        this.bookingId = bookingId;
        this.amount = amount;

        setTitle("Payment");
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);

        lblTitle = new JLabel("Payment");
        lblTitle.setBounds(170, 20, 100, 25);
        add(lblTitle);

        lblBooking = new JLabel("Booking ID : " + bookingId);
        lblBooking.setBounds(50, 70, 250, 25);
        add(lblBooking);

        lblAmount = new JLabel("Amount Payable : ₹ " + amount);
        lblAmount.setBounds(50, 100, 250, 25);
        add(lblAmount);

        JLabel lblMethod = new JLabel("Select Payment Method:");
        lblMethod.setBounds(50, 140, 200, 25);
        add(lblMethod);

        rbUPI = new JRadioButton("UPI");
        rbDebit = new JRadioButton("Debit Card");
        rbCredit = new JRadioButton("Credit Card");
        rbNet = new JRadioButton("Net Banking");

        rbUPI.setBounds(50, 170, 100, 25);
        rbDebit.setBounds(150, 170, 120, 25);
        rbCredit.setBounds(50, 200, 120, 25);
        rbNet.setBounds(150, 200, 120, 25);

        paymentGroup = new ButtonGroup();
        paymentGroup.add(rbUPI);
        paymentGroup.add(rbDebit);
        paymentGroup.add(rbCredit);
        paymentGroup.add(rbNet);

        add(rbUPI);
        add(rbDebit);
        add(rbCredit);
        add(rbNet);

        btnPay = new JButton("Pay Now");
        btnPay.setBounds(130, 250, 120, 30);
        add(btnPay);

        btnPay.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void actionPerformed(ActionEvent e) {

        if (paymentGroup.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Please select payment method");
            return;
        }

        String method =
            rbUPI.isSelected() ? "UPI" :
            rbDebit.isSelected() ? "Debit Card" :
            rbCredit.isSelected() ? "Credit Card" :
            "Net Banking";

        try {
            Connection con = DBConnection.getConnection();

            // Save payment
            String paySql =
                "INSERT INTO payments (booking_id, amount, payment_method, payment_status) " +
                "VALUES (?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(paySql);
            ps.setInt(1, bookingId);
            ps.setInt(2, amount);
            ps.setString(3, method);
            ps.setString(4, "SUCCESS");
            ps.executeUpdate();

            // Update booking status
            String updateSql =
                "UPDATE bookings SET status = ? WHERE booking_id = ?";

            PreparedStatement ps2 = con.prepareStatement(updateSql);
            ps2.setString(1, "CONFIRMED");
            ps2.setInt(2, bookingId);
            ps2.executeUpdate();

            con.close();

            JOptionPane.showMessageDialog(this, "Payment Successful");

            // Open Ticket screen
            new Ticket(bookingId);
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Payment Failed");
        }
    }
}
