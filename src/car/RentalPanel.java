package car;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class RentalPanel extends JPanel {
    private JComboBox<String> cbCarId;
    private JTextField txtCustId, txtFee, txtAvailable;
    private JDateChooser dateStart, dateDue;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnRent;

    public RentalPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Rent a Car"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Car ID:"), gbc);
        gbc.gridx = 1; cbCarId = new JComboBox<>(); formPanel.add(cbCarId, gbc);
        
        gbc.gridx = 2; gbc.gridy = 0; formPanel.add(new JLabel("Available:"), gbc);
        gbc.gridx = 3; txtAvailable = new JTextField(10); txtAvailable.setEditable(false); formPanel.add(txtAvailable, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Customer ID:"), gbc);
        gbc.gridx = 1; txtCustId = new JTextField(15); formPanel.add(txtCustId, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Rental Fee:"), gbc);
        gbc.gridx = 1; txtFee = new JTextField(15); formPanel.add(txtFee, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Date:"), gbc);
        gbc.gridx = 1; dateStart = new JDateChooser(); dateStart.setDateFormatString("yyyy-MM-dd"); formPanel.add(dateStart, gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Due Date:"), gbc);
        gbc.gridx = 1; dateDue = new JDateChooser(); dateDue.setDateFormatString("yyyy-MM-dd"); formPanel.add(dateDue, gbc);

        btnRent = new JButton("Rent Car");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(btnRent, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"ID", "Car ID", "Cust ID", "Fee", "Date", "Due"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Events
        cbCarId.addActionListener(e -> checkAvailability());
        btnRent.addActionListener(e -> rentCar());

        loadCars();
        loadData();
    }

    public void refresh() {
        loadCars();
        loadData();
    }

    private void loadCars() {
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM car_reg");
             ResultSet rs = pst.executeQuery()) {
            cbCarId.removeAllItems();
            while (rs.next()) {
                cbCarId.addItem(rs.getString("car_reg"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void checkAvailability() {
        if (cbCarId.getSelectedItem() == null) return;
        String carId = cbCarId.getSelectedItem().toString();
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT available FROM car_reg WHERE car_reg = ?")) {
            pst.setString(1, carId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                txtAvailable.setText(rs.getString("available"));
                boolean isAvail = rs.getString("available").equals("Yes");
                btnRent.setEnabled(isAvail);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM rental");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("car_id"));
                row.add(rs.getString("cust_id"));
                row.add(rs.getString("fee"));
                row.add(rs.getString("date"));
                row.add(rs.getString("due"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void rentCar() {
        if (dateStart.getDate() == null || dateDue.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Please select dates!");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(dateStart.getDate());
        String dueStr = sdf.format(dateDue.getDate());

        try (Connection con = Database.getConnection()) {
            PreparedStatement pst = con.prepareStatement("INSERT INTO rental (car_id, cust_id, fee, date, due) VALUES (?, ?, ?, ?, ?)");
            pst.setString(1, cbCarId.getSelectedItem().toString());
            pst.setString(2, txtCustId.getText());
            pst.setString(3, txtFee.getText());
            pst.setString(4, dateStr);
            pst.setString(5, dueStr);
            pst.executeUpdate();

            PreparedStatement pstUpdate = con.prepareStatement("UPDATE car_reg SET available = 'No' WHERE car_reg = ?");
            pstUpdate.setString(1, cbCarId.getSelectedItem().toString());
            pstUpdate.executeUpdate();

            JOptionPane.showMessageDialog(this, "Car Rented Successfully!");
            loadData();
            checkAvailability();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
