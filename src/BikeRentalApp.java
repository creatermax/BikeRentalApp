import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BikeRentalApp {
    Connection conn;
    DefaultTableModel bikeModel, customerModel;

    public BikeRentalApp() {
        // 1️⃣ Connect to PostgreSQL
        try {
            conn = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/bike rental db",
                    "postgres",
                    "12345"); // <-- change this to your DB password
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database connection failed!");
            return;
        }

        // 2️⃣ JFrame setup
        JFrame frame = new JFrame("Bike Rental Shop");
        frame.setSize(1050, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        // 3️⃣ Bike Fields
        JLabel lblBikeName = new JLabel("Bike Name:");
        lblBikeName.setBounds(20, 20, 100, 25);
        JTextField txtBikeName = new JTextField();
        txtBikeName.setBounds(120, 20, 150, 25);

        JLabel lblBikeNumber = new JLabel("Bike Number:");
        lblBikeNumber.setBounds(20, 60, 100, 25);
        JTextField txtBikeNumber = new JTextField();
        txtBikeNumber.setBounds(120, 60, 150, 25);

        JLabel lblRate = new JLabel("Rate/hr:");
        lblRate.setBounds(20, 100, 100, 25);
        JTextField txtRate = new JTextField();
        txtRate.setBounds(120, 100, 150, 25);

        JButton btnAddBike = new JButton("Add Bike");
        btnAddBike.setBounds(300, 20, 120, 25);

        // 4️⃣ Customer Fields
        JLabel lblCustomerName = new JLabel("Customer Name:");
        lblCustomerName.setBounds(20, 150, 120, 25);
        JTextField txtCustomerName = new JTextField();
        txtCustomerName.setBounds(150, 150, 150, 25);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setBounds(20, 190, 100, 25);
        JTextField txtPhone = new JTextField();
        txtPhone.setBounds(150, 190, 150, 25);

        JButton btnAddCustomer = new JButton("Add Customer");
        btnAddCustomer.setBounds(320, 150, 150, 25);

        // 5️⃣ Buttons for Rent/Return
        JButton btnRentBike = new JButton("Rent Bike");
        btnRentBike.setBounds(500, 20, 120, 25);

        JButton btnReturnBike = new JButton("Return Bike");
        btnReturnBike.setBounds(500, 60, 120, 25);

        // 6️⃣ Bike Table
        String[] bikeColumns = {"Bike ID", "Bike Name", "Bike Number", "Rate/hr", "Status"};
        bikeModel = new DefaultTableModel(bikeColumns, 0);
        JTable bikeTable = new JTable(bikeModel);
        JScrollPane scrollBikes = new JScrollPane(bikeTable);
        scrollBikes.setBounds(20, 230, 500, 300);

        // 7️⃣ Customer Table
        String[] customerColumns = {"Customer ID", "Name", "Phone"};
        customerModel = new DefaultTableModel(customerColumns, 0);
        JTable customerTable = new JTable(customerModel);
        JScrollPane scrollCustomers = new JScrollPane(customerTable);
        scrollCustomers.setBounds(550, 230, 450, 300);

        // Add components
        frame.add(lblBikeName); frame.add(txtBikeName);
        frame.add(lblBikeNumber); frame.add(txtBikeNumber);
        frame.add(lblRate); frame.add(txtRate);
        frame.add(btnAddBike);

        frame.add(lblCustomerName); frame.add(txtCustomerName);
        frame.add(lblPhone); frame.add(txtPhone);
        frame.add(btnAddCustomer);

        frame.add(btnRentBike); frame.add(btnReturnBike);
        frame.add(scrollBikes); frame.add(scrollCustomers);

        // Load initial data
        loadBikes();
        loadCustomers();

        // Button actions
        btnAddBike.addActionListener(e -> addBike(txtBikeName, txtBikeNumber, txtRate));
        btnAddCustomer.addActionListener(e -> addCustomer(txtCustomerName, txtPhone));
        btnRentBike.addActionListener(e -> rentBike(bikeTable, customerTable));
        btnReturnBike.addActionListener(e -> returnBike(bikeTable));

        frame.setVisible(true);
    }

    // -------------------- Methods --------------------

    private void loadBikes() {
        try {
            bikeModel.setRowCount(0);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM bikes ORDER BY bike_id");
            while (rs.next()) {
                bikeModel.addRow(new Object[]{
                        rs.getInt("bike_id"),
                        rs.getString("bike_name"),
                        rs.getString("bike_number"),
                        rs.getDouble("rate_per_hour"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadCustomers() {
        try {
            customerModel.setRowCount(0);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM customers ORDER BY customer_id");
            while (rs.next()) {
                customerModel.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone_number")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void addBike(JTextField name, JTextField number, JTextField rate) {
        if (!name.getText().isEmpty() && !number.getText().isEmpty() && !rate.getText().isEmpty()) {
            try {
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO bikes (bike_name, bike_number, rate_per_hour) VALUES (?, ?, ?)");
                pst.setString(1, name.getText());
                pst.setString(2, number.getText());
                pst.setDouble(3, Double.parseDouble(rate.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Bike added!");
                name.setText(""); number.setText(""); rate.setText("");
                loadBikes();
            } catch (SQLException e) { e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(null, "Fill all bike fields!");
    }

    private void addCustomer(JTextField name, JTextField phone) {
        if (!name.getText().isEmpty()) {
            try {
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO customers (customer_name, phone_number) VALUES (?, ?)");
                pst.setString(1, name.getText());
                pst.setString(2, phone.getText());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Customer added!");
                name.setText(""); phone.setText("");
                loadCustomers();
            } catch (SQLException e) { e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(null, "Enter customer name!");
    }

    private void rentBike(JTable bikeTable, JTable custTable) {
        int bikeRow = bikeTable.getSelectedRow();
        int custRow = custTable.getSelectedRow();
        if (bikeRow != -1 && custRow != -1 && bikeModel.getValueAt(bikeRow, 4).equals("Available")) {
            try {
                int bikeId = (int) bikeModel.getValueAt(bikeRow, 0);
                int custId = (int) customerModel.getValueAt(custRow, 0);
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO rentals (bike_id, customer_id, rental_start) VALUES (?, ?, NOW())");
                pst.setInt(1, bikeId);
                pst.setInt(2, custId);
                pst.executeUpdate();
                pst = conn.prepareStatement("UPDATE bikes SET status='Rented' WHERE bike_id=?");
                pst.setInt(1, bikeId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Bike rented!");
                loadBikes();
            } catch (SQLException e) { e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(null, "Select available bike and customer!");
    }

    private void returnBike(JTable bikeTable) {
        int bikeRow = bikeTable.getSelectedRow();
        if (bikeRow != -1 && bikeModel.getValueAt(bikeRow, 4).equals("Rented")) {
            try {
                int bikeId = (int) bikeModel.getValueAt(bikeRow, 0);
                PreparedStatement pst = conn.prepareStatement(
                        "SELECT rental_id, rental_start FROM rentals WHERE bike_id=? AND rental_end IS NULL");
                pst.setInt(1, bikeId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    int rentalId = rs.getInt("rental_id");
                    Timestamp startTs = rs.getTimestamp("rental_start");
                    long hours = Math.max(1, Duration.between(startTs.toLocalDateTime(), LocalDateTime.now()).toHours());

                    double rate = 0;
                    pst = conn.prepareStatement("SELECT rate_per_hour FROM bikes WHERE bike_id=?");
                    pst.setInt(1, bikeId);
                    ResultSet rateRs = pst.executeQuery();
                    if (rateRs.next()) rate = rateRs.getDouble("rate_per_hour");

                    double totalCharge = hours * rate;

                    pst = conn.prepareStatement(
                            "UPDATE rentals SET rental_end=NOW(), hours_rented=?, total_charge=? WHERE rental_id=?");
                    pst.setLong(1, hours);
                    pst.setDouble(2, totalCharge);
                    pst.setInt(3, rentalId);
                    pst.executeUpdate();

                    pst = conn.prepareStatement("UPDATE bikes SET status='Available' WHERE bike_id=?");
                    pst.setInt(1, bikeId);
                    pst.executeUpdate();

                    pst = conn.prepareStatement(
                            "INSERT INTO payments (rental_id, amount, payment_method) VALUES (?, ?, ?)");
                    pst.setInt(1, rentalId);
                    pst.setDouble(2, totalCharge);
                    pst.setString(3, "Cash"); // you can add GUI input for method
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(null, "Bike returned! Total charge: " + totalCharge);
                    loadBikes();
                }
            } catch (SQLException e) { e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(null, "Select a rented bike!");
    }

    // -------------------- Main --------------------
    public static void main(String[] args) {
        new BikeRentalApp();
    }
}
