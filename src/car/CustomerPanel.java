package car;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class CustomerPanel extends JPanel {
    private JTextField txtCustId, txtName, txtMobile;
    private JTextArea txtAddress;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete;

    public CustomerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Customer ID:"), gbc);
        gbc.gridx = 1; txtCustId = new JTextField(15); formPanel.add(txtCustId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; txtName = new JTextField(15); formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; 
        txtAddress = new JTextArea(3, 15); 
        formPanel.add(new JScrollPane(txtAddress), gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Mobile:"), gbc);
        gbc.gridx = 1; txtMobile = new JTextField(15); formPanel.add(txtMobile, gbc);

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
        tableModel = new DefaultTableModel(new String[]{"ID", "Cust ID", "Name", "Address", "Mobile"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> addCustomer());
        btnEdit.addActionListener(e -> editCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtCustId.setText(tableModel.getValueAt(row, 1).toString());
                txtName.setText(tableModel.getValueAt(row, 2).toString());
                txtAddress.setText(tableModel.getValueAt(row, 3).toString());
                txtMobile.setText(tableModel.getValueAt(row, 4).toString());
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
             PreparedStatement pst = con.prepareStatement("SELECT * FROM customer");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("cust_id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("address"));
                row.add(rs.getString("mobile"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addCustomer() {
        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("INSERT INTO customer (cust_id, name, address, mobile) VALUES (?, ?, ?, ?)")) {
            pst.setString(1, txtCustId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, txtAddress.getText());
            pst.setString(4, txtMobile.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Added Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void editCustomer() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String id = tableModel.getValueAt(row, 0).toString();

        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("UPDATE customer SET cust_id=?, name=?, address=?, mobile=? WHERE id=?")) {
            pst.setString(1, txtCustId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, txtAddress.getText());
            pst.setString(4, txtMobile.getText());
            pst.setString(5, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Updated Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String id = tableModel.getValueAt(row, 0).toString();

        try (Connection con = Database.getConnection();
             PreparedStatement pst = con.prepareStatement("DELETE FROM customer WHERE id=?")) {
            pst.setString(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Deleted Successfully!");
            loadData();
            clearFields();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void clearFields() {
        txtCustId.setText("");
        txtName.setText("");
        txtAddress.setText("");
        txtMobile.setText("");
    }
}
