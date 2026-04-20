package car;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class CarPanel extends JPanel {
    private JTextField txtRegNo, txtMake, txtModel;
    private JComboBox<String> cbAvailable;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete;

    public CarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Car Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Car Reg No:"), gbc);
        gbc.gridx = 1; txtRegNo = new JTextField(15); formPanel.add(txtRegNo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 1; txtMake = new JTextField(15); formPanel.add(txtMake, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Model:"), gbc);
        gbc.gridx = 1; txtModel = new JTextField(15); formPanel.add(txtModel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Available:"), gbc);
        gbc.gridx = 1; cbAvailable = new JComboBox<>(new String[]{"Yes", "No"}); formPanel.add(cbAvailable, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAdd = new JButton("Add");
        btnEdit = new JButton("Edit");
        btnDelete = new JButton("Delete");

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.WEST);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"ID", "Reg No", "Brand", "Model", "Available"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> addCar());
        btnEdit.addActionListener(e -> editCar());
        btnDelete.addActionListener(e -> deleteCar());
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtRegNo.setText(tableModel.getValueAt(row, 1).toString());
                txtMake.setText(tableModel.getValueAt(row, 2).toString());
                txtModel.setText(tableModel.getValueAt(row, 3).toString());
                cbAvailable.setSelectedItem(tableModel.getValueAt(row, 4).toString());
            }
        });

        loadData();
    }

    public void refresh() {
        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM car_reg");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("car_reg"));
                row.add(rs.getString("make"));
                row.add(rs.getString("model"));
                row.add(rs.getString("available"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addCar() {
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("INSERT INTO car_reg (car_reg, make, model, available) VALUES (?, ?, ?, ?)")) {
            pst.setString(1, txtRegNo.getText());
            pst.setString(2, txtMake.getText());
            pst.setString(3, txtModel.getText());
            pst.setString(4, cbAvailable.getSelectedItem().toString());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Car Added Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void editCar() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String id = tableModel.getValueAt(row, 0).toString();

        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("UPDATE car_reg SET car_reg=?, make=?, model=?, available=? WHERE id=?")) {
            pst.setString(1, txtRegNo.getText());
            pst.setString(2, txtMake.getText());
            pst.setString(3, txtModel.getText());
            pst.setString(4, cbAvailable.getSelectedItem().toString());
            pst.setString(5, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Car Updated Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteCar() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String id = tableModel.getValueAt(row, 0).toString();

        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("DELETE FROM car_reg WHERE id=?")) {
            pst.setString(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Car Deleted Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void clearFields() {
        txtRegNo.setText("");
        txtMake.setText("");
        txtModel.setText("");
        cbAvailable.setSelectedIndex(0);
    }
}
