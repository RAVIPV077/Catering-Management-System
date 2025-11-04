import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;

public class CateringManagementSystem extends Frame implements ActionListener {

    Label title, idLabel, nameLabel, eventLabel, guestsLabel, menuLabel, dateLabel, resultLabel;
    TextField idField, nameField, eventField, guestsField, dateField;
    CheckboxGroup menuGroup;
    Checkbox vegBox, nonVegBox, mixedBox;
    Button bookBtn, updateBtn, viewBtn, resetBtn, exitBtn;
    TextArea bookingsArea;

    public CateringManagementSystem() {
        setTitle("Catering Management System");
        setSize(850, 650);
        setLayout(null);
        setBackground(new Color(245, 245, 220));
        setVisible(true);

        // Title
        title = new Label("🍽 Catering Management System");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(220, 50, 450, 30);
        add(title);

        // Booking ID
        idLabel = new Label("Booking ID (for update):");
        idLabel.setBounds(100, 90, 160, 25);
        add(idLabel);

        idField = new TextField();
        idField.setBounds(270, 90, 100, 25);
        add(idField);

        // Customer Name
        nameLabel = new Label("Customer Name:");
        nameLabel.setBounds(100, 130, 150, 25);
        add(nameLabel);

        nameField = new TextField();
        nameField.setBounds(260, 130, 250, 25);
        add(nameField);

        // Event Type
        eventLabel = new Label("Event Type:");
        eventLabel.setBounds(100, 170, 150, 25);
        add(eventLabel);

        eventField = new TextField("Wedding / Party / Meeting");
        eventField.setBounds(260, 170, 250, 25);
        add(eventField);

        // Number of Guests
        guestsLabel = new Label("No. of Guests:");
        guestsLabel.setBounds(100, 210, 150, 25);
        add(guestsLabel);

        guestsField = new TextField();
        guestsField.setBounds(260, 210, 250, 25);
        add(guestsField);

        // Event Date
        dateLabel = new Label("Event Date (DD/MM/YYYY):");
        dateLabel.setBounds(100, 250, 200, 25);
        add(dateLabel);

        dateField = new TextField();
        dateField.setBounds(310, 250, 200, 25);
        add(dateField);

        // Menu Type
        menuLabel = new Label("Menu Type:");
        menuLabel.setBounds(100, 290, 150, 25);
        add(menuLabel);

        menuGroup = new CheckboxGroup();
        vegBox = new Checkbox("Veg", menuGroup, true);
        nonVegBox = new Checkbox("Non-Veg", menuGroup, false);
        mixedBox = new Checkbox("Mixed", menuGroup, false);
        vegBox.setBounds(260, 290, 70, 25);
        nonVegBox.setBounds(340, 290, 80, 25);
        mixedBox.setBounds(430, 290, 70, 25);
        add(vegBox);
        add(nonVegBox);
        add(mixedBox);

        // Buttons
        bookBtn = new Button("Book Order");
        bookBtn.setBounds(100, 340, 120, 30);
        bookBtn.setBackground(new Color(152, 251, 152));
        add(bookBtn);

        updateBtn = new Button("Update Booking");
        updateBtn.setBounds(240, 340, 120, 30);
        updateBtn.setBackground(new Color(255, 204, 153));
        add(updateBtn);

        viewBtn = new Button("View Bookings");
        viewBtn.setBounds(380, 340, 120, 30);
        viewBtn.setBackground(new Color(173, 216, 230));
        add(viewBtn);

        resetBtn = new Button("Reset");
        resetBtn.setBounds(520, 340, 100, 30);
        resetBtn.setBackground(new Color(255, 255, 153));
        add(resetBtn);

        exitBtn = new Button("Exit");
        exitBtn.setBounds(640, 340, 100, 30);
        exitBtn.setBackground(new Color(255, 102, 102));
        add(exitBtn);

        // Result Label
        resultLabel = new Label("");
        resultLabel.setBounds(100, 380, 600, 25);
        resultLabel.setForeground(Color.blue);
        add(resultLabel);

        // Bookings Area
        bookingsArea = new TextArea();
        bookingsArea.setBounds(100, 420, 640, 180);
        bookingsArea.setEditable(false);
        bookingsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(bookingsArea);

        // Add listeners
        bookBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        resetBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }

    private boolean isValidDate(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            sdf.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidNumber(String guests) {
        try {
            int num = Integer.parseInt(guests);
            return num > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public void actionPerformed(ActionEvent e) {

        // BOOK ORDER
        if (e.getSource() == bookBtn) {
            String name = nameField.getText().trim();
            String event = eventField.getText().trim();
            String guests = guestsField.getText().trim();
            String date = dateField.getText().trim();
            String menu = menuGroup.getSelectedCheckbox().getLabel();

            if (name.isEmpty() || event.isEmpty() || guests.isEmpty() || date.isEmpty()) {
                resultLabel.setText("⚠ Please fill all fields!");
                resultLabel.setForeground(Color.red);
                return;
            }
            if (!isValidNumber(guests)) {
                resultLabel.setText("⚠ Invalid number of guests! Must be a positive number.");
                resultLabel.setForeground(Color.red);
                return;
            }
            if (!isValidDate(date)) {
                resultLabel.setText("⚠ Invalid date format! Use DD/MM/YYYY.");
                resultLabel.setForeground(Color.red);
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/catering_db", "root", "123Qweasd@#*");

                String query = "INSERT INTO bookings (customer_name, event_type, guests, event_date, menu_type) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                stmt.setString(1, name);
                stmt.setString(2, event);
                stmt.setInt(3, Integer.parseInt(guests));
                stmt.setString(4, date);
                stmt.setString(5, menu);

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    ResultSet rs = stmt.getGeneratedKeys();
                    if (rs.next()) {
                        int bookingId = rs.getInt(1);
                        resultLabel.setText("✅ Booking saved for " + name + " (" + event + ", " + menu + "). Your Booking ID is " + bookingId);
                        resultLabel.setForeground(Color.green.darker());

                        // Show popup with booking ID
                        JOptionPane.showMessageDialog(null,
                                "🎉 Booking Confirmed!\n\nCustomer: " + name +
                                        "\nEvent: " + event +
                                        "\nGuests: " + guests +
                                        "\nMenu: " + menu +
                                        "\nDate: " + date +
                                        "\n\nYour Booking ID is: " + bookingId,
                                "Booking Successful",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                    rs.close();
                }

                stmt.close();
                conn.close();
            } catch (Exception ex) {
                resultLabel.setText("❌ Database error: " + ex.getMessage());
                resultLabel.setForeground(Color.red);
            }
        }

        // UPDATE BOOKING
        if (e.getSource() == updateBtn) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String event = eventField.getText().trim();
            String guests = guestsField.getText().trim();
            String date = dateField.getText().trim();
            String menu = menuGroup.getSelectedCheckbox().getLabel();

            if (id.isEmpty()) {
                resultLabel.setText("⚠ Please enter Booking ID to update!");
                resultLabel.setForeground(Color.red);
                return;
            }
            if (!isValidNumber(guests)) {
                resultLabel.setText("⚠ Invalid guest number! Must be numeric and > 0.");
                resultLabel.setForeground(Color.red);
                return;
            }
            if (!isValidDate(date)) {
                resultLabel.setText("⚠ Invalid date format! Use DD/MM/YYYY.");
                resultLabel.setForeground(Color.red);
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/catering_db", "root", "123Qweasd@#*");

                String query = "UPDATE bookings SET customer_name=?, event_type=?, guests=?, event_date=?, menu_type=? WHERE id=?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, name);
                stmt.setString(2, event);
                stmt.setInt(3, Integer.parseInt(guests));
                stmt.setString(4, date);
                stmt.setString(5, menu);
                stmt.setInt(6, Integer.parseInt(id));

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    resultLabel.setText("✅ Booking ID " + id + " updated successfully!");
                    resultLabel.setForeground(Color.green.darker());
                    JOptionPane.showMessageDialog(null,
                            "✅ Booking ID " + id + " updated successfully!",
                            "Update Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    resultLabel.setText("⚠ Booking ID not found!");
                    resultLabel.setForeground(Color.red);
                }

                stmt.close();
                conn.close();
            } catch (Exception ex) {
                resultLabel.setText("❌ Error updating: " + ex.getMessage());
                resultLabel.setForeground(Color.red);
            }
        }

        // VIEW BOOKINGS
        if (e.getSource() == viewBtn) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/catering_db", "root", "123Qweasd@#*");

                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM bookings ORDER BY id ASC");

                StringBuilder data = new StringBuilder();
                data.append(String.format("%-5s %-20s %-15s %-10s %-15s %-10s%n",
                        "ID", "Customer Name", "Event Type", "Guests", "Event Date", "Menu"));
                data.append("=====================================================================================\n");

                while (rs.next()) {
                    data.append(String.format("%-5d %-20s %-15s %-10d %-15s %-10s%n",
                            rs.getInt("id"),
                            rs.getString("customer_name"),
                            rs.getString("event_type"),
                            rs.getInt("guests"),
                            rs.getString("event_date"),
                            rs.getString("menu_type")));
                }

                bookingsArea.setText(data.toString());
                stmt.close();
                conn.close();
                resultLabel.setText("✅ Bookings loaded successfully!");
                resultLabel.setForeground(Color.green.darker());
            } catch (Exception ex) {
                resultLabel.setText("❌ Error loading bookings: " + ex.getMessage());
                resultLabel.setForeground(Color.red);
            }
        }

        // RESET
        if (e.getSource() == resetBtn) {
            idField.setText("");
            nameField.setText("");
            eventField.setText("");
            guestsField.setText("");
            dateField.setText("");
            menuGroup.setSelectedCheckbox(vegBox);
            resultLabel.setText("");
        }

        // EXIT
        if (e.getSource() == exitBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new CateringManagementSystem();
    }
}
