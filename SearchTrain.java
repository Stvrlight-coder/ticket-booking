import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class SearchTrain extends JFrame implements ActionListener {

    String username;

    JLabel lblFrom, lblTo, lblDate, lblResult;
    JTextField txtFrom, txtTo, txtDate;
    JButton btnSearch, btnNext;

    DefaultListModel<String> trainModel;
    JList<String> trainList;
    JScrollPane scrollPane;

    // Constructor with username
    public SearchTrain(String username) {
        this.username = username;
        initUI();
    }

    // Default constructor
    public SearchTrain() {
        initUI();
    }

    private void initUI() {

        setTitle("Train Ticket Booking - Search Trains");
        setSize(500, 420);
        setLayout(null);
        setLocationRelativeTo(null);

        lblFrom = new JLabel("From:");
        lblFrom.setBounds(50, 40, 100, 25);
        add(lblFrom);

        txtFrom = new JTextField();
        txtFrom.setBounds(150, 40, 200, 25);
        add(txtFrom);

        lblTo = new JLabel("To:");
        lblTo.setBounds(50, 80, 100, 25);
        add(lblTo);

        txtTo = new JTextField();
        txtTo.setBounds(150, 80, 200, 25);
        add(txtTo);

        lblDate = new JLabel("Journey Date:");
        lblDate.setBounds(50, 120, 120, 25);
        add(lblDate);

        txtDate = new JTextField("YYYY-MM-DD");
        txtDate.setBounds(150, 120, 200, 25);
        add(txtDate);

        btnSearch = new JButton("Search Trains");
        btnSearch.setBounds(170, 160, 140, 30);
        add(btnSearch);

        lblResult = new JLabel("Available Trains:");
        lblResult.setBounds(50, 210, 150, 25);
        add(lblResult);

        trainModel = new DefaultListModel<>();
        trainList = new JList<>(trainModel);
        scrollPane = new JScrollPane(trainList);
        scrollPane.setBounds(50, 240, 380, 80);
        add(scrollPane);

        btnNext = new JButton("Next");
        btnNext.setBounds(190, 330, 100, 30);
        add(btnNext);

        btnSearch.addActionListener(this);
        btnNext.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnSearch) {

            trainModel.clear();

            String from = txtFrom.getText().trim();
            String to = txtTo.getText().trim();
            String date = txtDate.getText().trim();

            if (from.isEmpty() || to.isEmpty() || date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required");
                return;
            }

            try {
                Connection con = DBConnection.getConnection();

                String sql =
                    "SELECT t.train_no, t.train_name " +
                    "FROM trains t " +
                    "JOIN train_availability a ON t.train_no = a.train_no " +
                    "WHERE LOWER(t.source) = LOWER(?) " +
                    "AND LOWER(t.destination) = LOWER(?) " +
                    "AND a.journey_date = ? " +
                    "AND a.available_seats > 0";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, from);
                ps.setString(2, to);
                ps.setString(3, date);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    trainModel.addElement(
                        rs.getInt("train_no") + " - " + rs.getString("train_name")
                    );
                }

                if (trainModel.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No trains available");
                }

                con.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error fetching trains");
            }
        }

        if (e.getSource() == btnNext) {

            String selected = trainList.getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a train");
                return;
            }

            int trainNo = Integer.parseInt(selected.split(" - ")[0]);
            String journeyDate = txtDate.getText().trim();

            //  PASS USERNAME
            new TrainDetails(trainNo, journeyDate, username);
            dispose();
        }
    }
}
