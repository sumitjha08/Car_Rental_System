package car;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class ReturnPanel extends JPanel {
    private JTextField txtCustId, txtDate, txtElapsed, txtFine;
    private JComboBox<String> cbCarId;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnReturn, btnSearch;

    public ReturnPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Return a Car"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Car ID:"), gbc);
        gbc.gridx = 1; cbCarId = new JComboBox<>(); formPanel.add(cbCarId, gbc);
        
        btnSearch = new JButton("Search");
        gbc.gridx = 2; formPanel.add(btnSearch, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Customer ID:"), gbc);
        gbc.gridx = 1; txtCustId = new JTextField(15); txtCustId.setEditable(false); formPanel.add(txtCustId, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Return Date:"), gbc);
        gbc.gridx = 1; txtDate = new JTextField(15); txtDate.setEditable(false); 
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        formPanel.add(txtDate, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Days Elapsed:"), gbc);
        gbc.gridx = 1; txtElapsed = new JTextField(15); txtElapsed.setEditable(false); formPanel.add(txtElapsed, gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Fine:"), gbc);
        gbc.gridx = 1; txtFine = new JTextField(15); txtFine.setEditable(false); formPanel.add(txtFine, gbc);

        btnReturn = new JButton("Process Return");
        btnReturn.setEnabled(false);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(btnReturn, gbc);

        add(formPanel, BorderLayout.WEST);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"ID", "Car ID", "Cust ID", "Return Date", "Elapsed", "Fine"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Events
        btnSearch.addActionListener(e -> searchCar());
        btnReturn.addActionListener(e -> returnCar());

        loadData();
    }

    public void refresh() {
        loadRentedCars();
        loadData();
    }

    private void loadRentedCars() {
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT car_id FROM rental");
             ResultSet rs = pst.executeQuery()) {
            cbCarId.removeAllItems();
            while (rs.next()) {
                cbCarId.addItem(rs.getString("car_id"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void searchCar() {
        if (cbCarId.getSelectedItem() == null) return;
        String carId = cbCarId.getSelectedItem().toString();

        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement(
                "SELECT cust_id, due, CAST((julianday(date('now')) - julianday(due)) AS INTEGER) as elap FROM rental WHERE car_id = ?")) {
            pst.setString(1, carId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtCustId.setText(rs.getString("cust_id"));
                int elapsed = rs.getInt("elap");
                
                if (elapsed > 0) {
                    txtElapsed.setText(String.valueOf(elapsed));
                    txtFine.setText(String.valueOf(elapsed * 100)); // 100 per day
                } else {
                    txtElapsed.setText("0");
                    txtFine.setText("0");
                }
                btnReturn.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(this, "Car not found in active rentals.");
                btnReturn.setEnabled(false);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM returncar");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("car_id"));
                row.add(rs.getString("cust_id"));
                row.add(rs.getString("return_date"));
                row.add(rs.getString("elp"));
                row.add(rs.getString("fine"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void returnCar() {
        if (cbCarId.getSelectedItem() == null) return;
        String carId = cbCarId.getSelectedItem().toString();
        
        try (Connection con = Database.getConnection()) {
            // Add to return table
            PreparedStatement pst = con.prepareStatement("INSERT INTO returncar (car_id, cust_id, return_date, elp, fine) VALUES (?, ?, ?, ?, ?)");
            pst.setString(1, carId);
            pst.setString(2, txtCustId.getText());
            pst.setString(3, txtDate.getText());
            pst.setString(4, txtElapsed.getText());
            pst.setString(5, txtFine.getText());
            pst.executeUpdate();

            // Update car availability
            PreparedStatement pstUpdate = con.prepareStatement("UPDATE car_reg SET available = 'Yes' WHERE car_reg = ?");
            pstUpdate.setString(1, carId);
            pstUpdate.executeUpdate();

            // Delete from rentals
            PreparedStatement pstDelete = con.prepareStatement("DELETE FROM rental WHERE car_id = ?");
            pstDelete.setString(1, carId);
            pstDelete.executeUpdate();

            JOptionPane.showMessageDialog(this, "Car Returned Successfully!");
            loadData();
            
            // Clear fields
            cbCarId.removeItem(carId);
            txtCustId.setText("");
            txtElapsed.setText("");
            txtFine.setText("");
            btnReturn.setEnabled(false);

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
