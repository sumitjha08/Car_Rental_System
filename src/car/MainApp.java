package car;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {

    public MainApp() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Car Rental Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        CarPanel carPanel = new CarPanel();
        CustomerPanel customerPanel = new CustomerPanel();
        RentalPanel rentalPanel = new RentalPanel();
        ReturnPanel returnPanel = new ReturnPanel();

        tabbedPane.addTab("Cars", carPanel);
        tabbedPane.addTab("Customers", customerPanel);
        tabbedPane.addTab("Rental", rentalPanel);
        tabbedPane.addTab("Return", returnPanel);

        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            if (index == 0) carPanel.refresh();
            else if (index == 1) customerPanel.refresh();
            else if (index == 2) rentalPanel.refresh();
            else if (index == 3) returnPanel.refresh();
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}
