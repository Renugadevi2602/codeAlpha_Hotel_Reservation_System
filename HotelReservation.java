import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;

public class HotelReservation extends JFrame {

    // ---------- DARK THEME ----------
    private static final Color BG = new Color(12, 16, 25);
    private static final Color PANEL = new Color(24, 31, 45);
    private static final Color PANEL2 = new Color(34, 43, 60);
    private static final Color ACCENT = new Color(255, 193, 7);
    private static final Color TEXT = new Color(255, 255, 255);
    private static final Color MUTED = new Color(190, 201, 218);
    private static final String FILE_NAME = "bookings.txt";
    private static final String USERS_FILE = "users.txt";
    private final String loggedInUser;

    private final ArrayList<Room> rooms = new ArrayList<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();

    private JLabel totalRoomsValue, availableValue, bookedValue, bookingValue;
    private JTable availableTable, bookingTable, roomTable;
    private DefaultTableModel availableModel, bookingModel, roomModel;
    private JComboBox<String> categoryBox;
    private JTextField checkInField, checkOutField, customerField;
    private JTextField searchBookingField;
    private JSpinner guestSpinner;

    // ---------- OOP MODEL CLASSES ----------
    static class Room {
        int number;
        String category;
        double pricePerNight;

        Room(int number, String category, double pricePerNight) {
            this.number = number;
            this.category = category;
            this.pricePerNight = pricePerNight;
        }
    }

    static class Customer {
        String name;

        Customer(String name) {
            this.name = name;
        }
    }

    static class Payment {
        String paymentId;
        double amount;
        String status;

        Payment(double amount) {
            this.paymentId = "PAY-" + UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();
            this.amount = amount;
            this.status = "PAID (SIMULATED)";
        }
    }

    static class Booking {
        String bookingId;
        Customer customer;
        int roomNumber;
        String category;
        LocalDate checkIn;
        LocalDate checkOut;
        double amount;
        Payment payment;

        Booking(String bookingId, Customer customer, int roomNumber,
                String category, LocalDate checkIn, LocalDate checkOut,
                double amount, Payment payment) {
            this.bookingId = bookingId;
            this.customer = customer;
            this.roomNumber = roomNumber;
            this.category = category;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.amount = amount;
            this.payment = payment;
        }
    }

    // ---------- FILE STORAGE MANAGER ----------
    static class HotelManager {
        static void save(ArrayList<Booking> bookings) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
                for (Booking b : bookings) {
                    writer.println(
                        b.bookingId + "|" + clean(b.customer.name) + "|" +
                        b.roomNumber + "|" + b.category + "|" +
                        b.checkIn + "|" + b.checkOut + "|" +
                        b.amount + "|" + b.payment.paymentId + "|" +
                        b.payment.status
                    );
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                    "Could not save booking file:\n" + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        static void load(ArrayList<Booking> bookings) {
            File file = new File(FILE_NAME);
            if (!file.exists()) return;

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] d = line.split("\\|", -1);
                    if (d.length != 9) continue;

                    try {
                        Customer customer = new Customer(d[1]);
                        Payment payment = new Payment(Double.parseDouble(d[6]));
                        payment.paymentId = d[7];
                        payment.status = d[8];

                        bookings.add(new Booking(
                            d[0], customer, Integer.parseInt(d[2]), d[3],
                            LocalDate.parse(d[4]), LocalDate.parse(d[5]),
                            Double.parseDouble(d[6]), payment
                        ));
                    } catch (RuntimeException ignored) {
                        // Skip a damaged record and continue loading other bookings.
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                    "Could not load booking file:\n" + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private static String clean(String value) {
            return value.replace("|", " ").replace("\n", " ").trim();
        }
    }

    // ---------- APPLICATION ----------
    public HotelReservation(String username) {
        this.loggedInUser = username;
        setTitle("LUXE HOTEL | Reservation Management");
        setSize(1120, 720);
        setMinimumSize(new Dimension(950, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        loadRooms();
        HotelManager.load(bookings);
        buildInterface();
        refreshAll();
    }

    private void addDefaultRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(103, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(203, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
        rooms.add(new Room(303, "Suite", 4000));
    }

    private void buildInterface() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("LUXE HOTEL");
        title.setForeground(ACCENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel("SMART RESERVATION MANAGEMENT");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.add(title);
        brand.add(subtitle);
        header.add(brand, BorderLayout.WEST);

        JLabel status = new JLabel("WELCOME, " + loggedInUser.toUpperCase() + "   •   FILE STORAGE   •   DEMO PAYMENTS");
        status.setForeground(TEXT);
        status.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.add(status, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(BG);
        tabs.setForeground(TEXT);
        tabs.addTab("  Dashboard  ", buildDashboard());
        tabs.addTab("  Search & Book  ", buildSearchPanel());
        tabs.addTab("  Reservations  ", buildBookingsPanel());
        tabs.addTab("  Manage Rooms  ", buildRoomManagementPanel());

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(14, 18, 18, 18));
        body.add(tabs, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    // ---------- ROOM FILE STORAGE ----------
    private void loadRooms() {
        File file = new File("rooms.txt");
        if (!file.exists()) {
            addDefaultRooms();
            saveRooms();
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                if (data.length != 3) continue;
                try {
                    rooms.add(new Room(Integer.parseInt(data[0]), data[1],
                            Double.parseDouble(data[2])));
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not load rooms.txt: " + ex.getMessage());
        }

        if (rooms.isEmpty()) {
            addDefaultRooms();
            saveRooms();
        }
    }

    private void saveRooms() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("rooms.txt"))) {
            for (Room room : rooms) {
                writer.println(room.number + "|" + room.category + "|" + room.pricePerNight);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save room details: " + ex.getMessage());
        }
    }

    private JPanel buildRoomManagementPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(12, 14));
        panel.add(heading("Manage Hotel Rooms", "Add, edit or remove rooms. Total room count updates automatically."), BorderLayout.NORTH);

        roomModel = new DefaultTableModel(
            new String[]{"Room Number", "Category", "Price Per Night"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        roomTable = createTable(roomModel);
        JScrollPane scroll = new JScrollPane(roomTable);
        scroll.getViewport().setBackground(PANEL);
        scroll.setBackground(PANEL);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        actions.setBackground(PANEL);
        JButton add = goldButton("Add New Room");
        JButton edit = secondaryButton("Edit Selected Room");
        JButton remove = dangerButton("Remove Selected Room");
        JLabel count = label("Total rooms: " + rooms.size());
        actions.add(add);
        actions.add(edit);
        actions.add(remove);
        actions.add(count);

        add.addActionListener(e -> addRoom());
        edit.addActionListener(e -> editRoom());
        remove.addActionListener(e -> removeRoom());

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        refreshRoomTable();
        return panel;
    }

    private void refreshRoomTable() {
        if (roomModel == null) return;
        roomModel.setRowCount(0);
        for (Room room : rooms) {
            roomModel.addRow(new Object[]{room.number, room.category,
                    String.format("Rs. %.2f", room.pricePerNight)});
        }
        if (totalRoomsValue != null) totalRoomsValue.setText(String.valueOf(rooms.size()));
        if (availableValue != null) {
            int occupied = 0;
            LocalDate today = LocalDate.now();
            for (Booking b : bookings) {
                if (!today.isBefore(b.checkIn) && today.isBefore(b.checkOut)) occupied++;
            }
            availableValue.setText(String.valueOf(Math.max(0, rooms.size() - occupied)));
        }
    }

    private void addRoom() {
        JTextField numberField = new JTextField();
        JComboBox<String> categoryField = new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});
        JTextField priceField = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Room number:")); form.add(numberField);
        form.add(new JLabel("Category:")); form.add(categoryField);
        form.add(new JLabel("Price per night (Rs.):")); form.add(priceField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Room",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int number = Integer.parseInt(numberField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            if (number <= 0 || price <= 0) throw new NumberFormatException();
            for (Room room : rooms) {
                if (room.number == number) {
                    JOptionPane.showMessageDialog(this, "Room number already exists.");
                    return;
                }
            }
            rooms.add(new Room(number, categoryField.getSelectedItem().toString(), price));
            saveRooms();
            refreshRoomTable();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Room added successfully. Total rooms: " + rooms.size());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid room number and positive price.");
        }
    }

    private void editRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a room to edit.");
            return;
        }
        int roomNumber = Integer.parseInt(roomModel.getValueAt(row, 0).toString());
        Room selected = findRoom(roomNumber);
        if (selected == null) return;

        JTextField numberField = new JTextField(String.valueOf(selected.number));
        JComboBox<String> categoryField = new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});
        categoryField.setSelectedItem(selected.category);
        JTextField priceField = new JTextField(String.valueOf(selected.pricePerNight));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Room number:")); form.add(numberField);
        form.add(new JLabel("Category:")); form.add(categoryField);
        form.add(new JLabel("Price per night (Rs.):")); form.add(priceField);

        int result = JOptionPane.showConfirmDialog(this, form, "Edit Room",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int newNumber = Integer.parseInt(numberField.getText().trim());
            double newPrice = Double.parseDouble(priceField.getText().trim());
            if (newNumber <= 0 || newPrice <= 0) throw new NumberFormatException();
            for (Room room : rooms) {
                if (room.number == newNumber && room != selected) {
                    JOptionPane.showMessageDialog(this, "That room number is already in use.");
                    return;
                }
            }
            // Do not change room identity/category while existing reservations refer to it.
            if (hasAnyBooking(selected.number) &&
                    (newNumber != selected.number || !categoryField.getSelectedItem().equals(selected.category))) {
                JOptionPane.showMessageDialog(this,
                    "This room has booking history. Room number/category cannot be changed. You can update its price.");
                return;
            }
            selected.number = newNumber;
            selected.category = categoryField.getSelectedItem().toString();
            selected.pricePerNight = newPrice;
            saveRooms();
            refreshRoomTable();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Room details updated successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid room number and positive price.");
        }
    }

    private void removeRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a room to remove.");
            return;
        }
        int number = Integer.parseInt(roomModel.getValueAt(row, 0).toString());
        if (hasAnyBooking(number)) {
            JOptionPane.showMessageDialog(this, "Cannot remove this room because it has booking history.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove room " + number + "?", "Confirm Remove", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Room room = findRoom(number);
            if (room != null) rooms.remove(room);
            saveRooms();
            refreshRoomTable();
            refreshAll();
            if (availableModel != null) availableModel.setRowCount(0);
        }
    }

    private Room findRoom(int number) {
        for (Room room : rooms) if (room.number == number) return room;
        return null;
    }

    private boolean hasAnyBooking(int roomNumber) {
        for (Booking booking : bookings) if (booking.roomNumber == roomNumber) return true;
        return false;
    }

    private JPanel buildDashboard() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(12, 18));

        JPanel heading = heading("Overview", "Hotel room and reservation summary");
        panel.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 14));
        cards.setOpaque(false);
        totalRoomsValue = addStatCard(cards, "TOTAL ROOMS");
        availableValue = addStatCard(cards, "AVAILABLE NOW");
        bookedValue = addStatCard(cards, "OCCUPIED NOW");
        bookingValue = addStatCard(cards, "ACTIVE BOOKINGS");

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
            "WELCOME TO SMART HOTEL\n\n" +
            "Manage room reservations from one place.\n" +
            "• Search rooms by category and stay dates.\n" +
            "• Create reservations and simulate payment.\n" +
            "• View booking details and cancel reservations.\n" +
            "• Booking records are saved in bookings.txt.\n\n" +
            "Room rates per night:\n" +
            "Standard  - Rs. 1,500\n" +
            "Deluxe    - Rs. 2,500\n" +
            "Suite     - Rs. 4,000\n\n" +
            "Note: Payments are simulated only. No real money is collected."
        );
        info.setEditable(false);
        info.setFocusable(false);
        info.setBackground(PANEL);
        info.setForeground(TEXT);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        info.setBorder(new EmptyBorder(22, 24, 22, 24));
        center.add(info, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JLabel addStatCard(JPanel parent, String label) {
        JPanel card = new JPanel(new BorderLayout(5, 12));
        card.setBackground(PANEL2);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(65, 75, 92), 1, true),
            new EmptyBorder(18, 16, 18, 16)
        ));
        JLabel name = new JLabel(label);
        name.setForeground(MUTED);
        name.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel value = new JLabel("0");
        value.setForeground(ACCENT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        parent.add(card);
        return value;
    }

    private JPanel buildSearchPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(12, 14));
        panel.add(heading("Find Your Room", "Enter dates, room category and guest count to find matching available rooms"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(PANEL);
        controls.setBorder(new EmptyBorder(16, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 7, 5, 7);
        g.fill = GridBagConstraints.HORIZONTAL;

        categoryBox = new JComboBox<>(new String[]{"All Categories", "Standard", "Deluxe", "Suite"});
        categoryBox.setBackground(PANEL2);
        categoryBox.setForeground(TEXT);
        categoryBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        categoryBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBackground(isSelected ? new Color(79, 88, 108) : PANEL2);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(6, 8, 6, 8));
                return label;
            }
        });
        checkInField = new JTextField(LocalDate.now().toString(), 11);
        checkOutField = new JTextField(LocalDate.now().plusDays(1).toString(), 11);
        guestSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
        guestSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        addField(controls, g, 0, "Room category", categoryBox);
        addField(controls, g, 1, "Check-in (YYYY-MM-DD)", checkInField);
        addField(controls, g, 2, "Check-out (YYYY-MM-DD)", checkOutField);
        addField(controls, g, 3, "Guests (1-6)", guestSpinner);

        JButton search = goldButton("Search Availability");
        g.gridx = 8; g.gridy = 0; g.gridheight = 2; g.weightx = 0.7;
        controls.add(search, g);
        search.addActionListener(e -> searchRooms());

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(controls, BorderLayout.NORTH);

        availableModel = new DefaultTableModel(
            new String[]{"Room No.", "Category", "Price / Night", "Total for Stay"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        availableTable = createTable(availableModel);
        JScrollPane availableScroll = new JScrollPane(availableTable);
        availableScroll.getViewport().setBackground(PANEL);
        availableScroll.setBackground(PANEL);
        top.add(availableScroll, BorderLayout.CENTER);

        JPanel bookingBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bookingBar.setBackground(PANEL);
        customerField = new JTextField(18);
        styleField(customerField);
        bookingBar.add(label("Customer name"));
        bookingBar.add(customerField);
        JButton book = goldButton("Book Selected Room");
        bookingBar.add(book);
        book.addActionListener(e -> createBooking());

        panel.add(top, BorderLayout.CENTER);
        panel.add(bookingBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBookingsPanel() {
        JPanel panel = basePanel();
        panel.setLayout(new BorderLayout(12, 14));
        panel.add(heading("Reservations", "Review, search and cancel saved bookings"), BorderLayout.NORTH);

        bookingModel = new DefaultTableModel(
            new String[]{"Booking ID", "Customer", "Room", "Category", "Check-in", "Check-out", "Amount", "Payment"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        bookingTable = createTable(bookingModel);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(PANEL);
        searchBookingField = new JTextField(20);
        styleField(searchBookingField);
        searchBar.add(label("Search Booking ID / Customer"));
        searchBar.add(searchBookingField);
        JButton find = goldButton("Search");
        JButton showAll = secondaryButton("Show All");
        JButton cancel = dangerButton("Cancel Selected");
        JButton details = secondaryButton("View Receipt");
        searchBar.add(find);
        searchBar.add(showAll);
        searchBar.add(details);
        searchBar.add(cancel);

        find.addActionListener(e -> filterBookings());
        showAll.addActionListener(e -> refreshBookingTable(""));
        cancel.addActionListener(e -> cancelSelectedBooking());
        details.addActionListener(e -> showSelectedReceipt());

        panel.add(searchBar, BorderLayout.NORTH);
        JScrollPane bookingScroll = new JScrollPane(bookingTable);
        bookingScroll.getViewport().setBackground(PANEL);
        bookingScroll.setBackground(PANEL);
        panel.add(bookingScroll, BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, int x, String name, JComponent field) {
        g.gridx = x * 2; g.gridy = 0; g.gridheight = 1; g.weightx = 0;
        panel.add(label(name), g);
        g.gridx = x * 2 + 1; g.weightx = 1;
        if (field instanceof JTextField) styleField((JTextField) field);
        panel.add(field, g);
    }

    private JPanel basePanel() {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        return p;
    }

    private JPanel heading(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(TEXT);
        t.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel s = new JLabel(subtitle);
        s.setForeground(MUTED);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return l;
    }

    private void styleField(JTextField field) {
        field.setOpaque(true);
        field.setBackground(PANEL2);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(75, 86, 105), 1, true),
            new EmptyBorder(8, 9, 8, 9)
        ));
    }

    private JButton goldButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBackground(ACCENT);
        b.setForeground(new Color(25, 27, 32));
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBackground(PANEL2);
        b.setForeground(TEXT);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBackground(new Color(150, 57, 65));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        return b;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setOpaque(true);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setGridColor(new Color(58, 67, 83));
        table.setSelectionBackground(new Color(79, 88, 108));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setBackground(PANEL2);
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        return table;
    }

    // ---------- BOOKING LOGIC ----------
    private LocalDate[] readDates() {
        try {
            LocalDate in = LocalDate.parse(checkInField.getText().trim());
            LocalDate out = LocalDate.parse(checkOutField.getText().trim());
            if (!out.isAfter(in)) throw new IllegalArgumentException();
            return new LocalDate[]{in, out};
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter valid dates. Use YYYY-MM-DD and check-out must be after check-in.",
                "Invalid Dates", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private boolean isAvailable(int roomNumber, LocalDate in, LocalDate out) {
        for (Booking b : bookings) {
            boolean sameRoom = b.roomNumber == roomNumber;
            boolean overlaps = in.isBefore(b.checkOut) && out.isAfter(b.checkIn);
            if (sameRoom && overlaps) return false;
        }
        return true;
    }

    private int roomCapacity(String category) {
        if ("Standard".equals(category)) return 2;
        if ("Deluxe".equals(category)) return 4;
        return 6; // Suite
    }

    private void searchRooms() {
        LocalDate[] dates = readDates();
        if (dates == null) return;

        String category = (String) categoryBox.getSelectedItem();
        int guests = (Integer) guestSpinner.getValue();
        long nights = ChronoUnit.DAYS.between(dates[0], dates[1]);
        availableModel.setRowCount(0);

        for (Room room : rooms) {
            boolean categoryMatches = "All Categories".equals(category)
                    || room.category.equals(category);
            if (categoryMatches && guests <= roomCapacity(room.category)
                    && isAvailable(room.number, dates[0], dates[1])) {
                availableModel.addRow(new Object[]{
                    room.number, room.category,
                    String.format("Rs. %.2f", room.pricePerNight),
                    String.format("Rs. %.2f", room.pricePerNight * nights)
                });
            }
        }

        if (availableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No rooms available for these dates.");
        }
    }

    private void createBooking() {
        int row = availableTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Search and select an available room first.");
            return;
        }

        String customerName = customerField.getText().trim();
        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter customer name.");
            return;
        }

        LocalDate[] dates = readDates();
        if (dates == null) return;

        int roomNumber = Integer.parseInt(availableModel.getValueAt(row, 0).toString());
        Room selected = null;
        for (Room r : rooms) if (r.number == roomNumber) selected = r;

        if (selected == null || !isAvailable(roomNumber, dates[0], dates[1])) {
            JOptionPane.showMessageDialog(this, "This room is no longer available. Search again.");
            searchRooms();
            return;
        }

        long nights = ChronoUnit.DAYS.between(dates[0], dates[1]);
        double amount = selected.pricePerNight * nights;

        int confirm = JOptionPane.showConfirmDialog(this,
            "CUSTOMER: " + customerName +
            "\nROOM: " + selected.number + " (" + selected.category + ")" +
            "\nCHECK-IN: " + dates[0] +
            "\nCHECK-OUT: " + dates[1] +
            "\nNIGHTS: " + nights +
            "\nTOTAL: Rs. " + String.format("%.2f", amount) +
            "\n\nSimulate payment and confirm booking?",
            "Payment Simulation", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        Customer customer = new Customer(customerName);
        Payment payment = new Payment(amount);
        String id = "BK-" + UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        Booking booking = new Booking(id, customer, selected.number,
            selected.category, dates[0], dates[1], amount, payment);

        bookings.add(booking);
        HotelManager.save(bookings);
        refreshAll();
        searchRooms();

        JOptionPane.showMessageDialog(this,
            "BOOKING CONFIRMED!\n\n" + receiptText(booking),
            "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
        customerField.setText("");
    }

    private void cancelSelectedBooking() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking to cancel.");
            return;
        }

        String id = bookingModel.getValueAt(row, 0).toString();
        Booking target = null;
        for (Booking b : bookings) if (b.bookingId.equals(id)) target = b;
        if (target == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
            "Cancel booking " + id + " for " + target.customer.name + "?",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            bookings.remove(target);
            HotelManager.save(bookings);
            refreshAll();
            JOptionPane.showMessageDialog(this,
                "Booking cancelled. The room is available again for those dates.");
        }
    }

    private void showSelectedReceipt() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking first.");
            return;
        }
        String id = bookingModel.getValueAt(row, 0).toString();
        for (Booking b : bookings) {
            if (b.bookingId.equals(id)) {
                JOptionPane.showMessageDialog(this, receiptText(b),
                    "Booking Receipt", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
    }

    private String receiptText(Booking b) {
        return "BOOKING RECEIPT\n" +
            "--------------------------------\n" +
            "Booking ID : " + b.bookingId + "\n" +
            "Customer   : " + b.customer.name + "\n" +
            "Room       : " + b.roomNumber + "\n" +
            "Category   : " + b.category + "\n" +
            "Check-in   : " + b.checkIn + "\n" +
            "Check-out  : " + b.checkOut + "\n" +
            "Amount     : Rs. " + String.format("%.2f", b.amount) + "\n" +
            "Payment ID : " + b.payment.paymentId + "\n" +
            "Status     : " + b.payment.status + "\n" +
            "--------------------------------\n" +
            "Payment is simulated. No real transaction was made.";
    }

    private void filterBookings() {
        refreshBookingTable(searchBookingField.getText().trim().toLowerCase());
    }

    private void refreshBookingTable(String filter) {
        bookingModel.setRowCount(0);
        for (Booking b : bookings) {
            String combined = (b.bookingId + " " + b.customer.name).toLowerCase();
            if (combined.contains(filter)) {
                bookingModel.addRow(new Object[]{
                    b.bookingId, b.customer.name, b.roomNumber, b.category,
                    b.checkIn, b.checkOut,
                    String.format("Rs. %.2f", b.amount), b.payment.status
                });
            }
        }
    }

    private void refreshAll() {
        if (bookingModel != null) refreshBookingTable("");
        if (roomModel != null) refreshRoomTable();
        if (totalRoomsValue != null) {
            int activeNow = 0;
            LocalDate today = LocalDate.now();
            for (Booking b : bookings) {
                if (!today.isBefore(b.checkIn) && today.isBefore(b.checkOut)) activeNow++;
            }
            totalRoomsValue.setText(String.valueOf(rooms.size()));
            bookedValue.setText(String.valueOf(activeNow));
            availableValue.setText(String.valueOf(rooms.size() - activeNow));
            bookingValue.setText(String.valueOf(bookings.size()));
        }
    }

    private static String passwordHash(String password) {
        try {
            java.security.MessageDigest md =
                java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) result.append(String.format("%02x", b));
            return result.toString();
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean registerUser(String username, String password) {
        if (username.contains("|") || username.contains("\\n") ||
                password.contains("|") || password.length() < 4) return false;

        File file = new File(USERS_FILE);
        try {
            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] data = line.split("\\|", -1);
                        if (data.length == 2 && data[0].equalsIgnoreCase(username)) return false;
                    }
                }
            }
            try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
                writer.println(username + "|" + passwordHash(password));
            }
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static boolean authenticateUser(String username, String password) {
        File file = new File(USERS_FILE);
        if (!file.exists()) return false;
        String expected = passwordHash(password);
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                if (data.length == 2 && data[0].equalsIgnoreCase(username)
                        && data[1].equals(expected)) return true;
            }
        } catch (IOException ignored) { }
        return false;
    }

    private static void showLogin() {
        while (true) {
            JTextField usernameField = new JTextField(18);
            JPasswordField passwordField = new JPasswordField(18);

            JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
            form.setBackground(PANEL);
            form.setBorder(new EmptyBorder(18, 22, 18, 22));
            JLabel brand = new JLabel("LUXE HOTEL");
            brand.setForeground(ACCENT);
            brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
            JLabel welcome = new JLabel("Sign in or create your customer account");
            welcome.setForeground(MUTED);
            welcome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            form.add(brand);
            form.add(welcome);
            JLabel userLabel = new JLabel("Username");
            userLabel.setForeground(TEXT);
            JLabel passLabel = new JLabel("Password");
            passLabel.setForeground(TEXT);
            usernameField.setBackground(PANEL2);
            usernameField.setForeground(TEXT);
            usernameField.setCaretColor(TEXT);
            usernameField.setBorder(new CompoundBorder(
                new LineBorder(ACCENT, 1, true), new EmptyBorder(8, 9, 8, 9)));
            passwordField.setBackground(PANEL2);
            passwordField.setForeground(TEXT);
            passwordField.setCaretColor(TEXT);
            passwordField.setBorder(new CompoundBorder(
                new LineBorder(ACCENT, 1, true), new EmptyBorder(8, 9, 8, 9)));
            form.add(userLabel);
            form.add(usernameField);
            form.add(passLabel);
            form.add(passwordField);

            Object[] options = {"Login", "Create Account", "Exit"};
            int choice = JOptionPane.showOptionDialog(null, form,
                "SMART HOTEL - USER LOGIN", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

            if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) return;

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter both username and password.");
                continue;
            }

            if (choice == 1) {
                if (registerUser(username, password)) {
                    JOptionPane.showMessageDialog(null,
                        "Account created. Please login.");
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Account could not be created. Username may already exist, or password is too short.");
                }
            } else if (choice == 0) {
                if (authenticateUser(username, password)) {
                    new HotelReservation(username).setVisible(true);
                    return;
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid username or password.");
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("Panel.background", PANEL);
                UIManager.put("OptionPane.background", PANEL);
                UIManager.put("OptionPane.messageForeground", TEXT);
                UIManager.put("OptionPane.foreground", TEXT);
                UIManager.put("OptionPane.border", new LineBorder(ACCENT, 2));
                UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));
                UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 12));
                UIManager.put("Button.border", new EmptyBorder(8, 14, 8, 14));
                UIManager.put("Button.focus", PANEL2);
                UIManager.put("TextField.caretForeground", TEXT);
                UIManager.put("PasswordField.caretForeground", TEXT);
                UIManager.put("ComboBox.background", PANEL2);
                UIManager.put("ComboBox.foreground", TEXT);
                UIManager.put("Spinner.background", PANEL2);
                UIManager.put("Spinner.foreground", TEXT);
                UIManager.put("Button.background", ACCENT);
                UIManager.put("Button.foreground", new Color(20, 20, 20));
                UIManager.put("TextField.background", PANEL2);
                UIManager.put("TextField.foreground", TEXT);
                UIManager.put("PasswordField.background", PANEL2);
                UIManager.put("PasswordField.foreground", TEXT);
                UIManager.put("TabbedPane.background", PANEL);
                UIManager.put("TabbedPane.foreground", TEXT);
                UIManager.put("TabbedPane.selected", PANEL2);
                UIManager.put("Table.background", PANEL);
                UIManager.put("Table.foreground", TEXT);
                UIManager.put("TableHeader.background", PANEL2);
                UIManager.put("TableHeader.foreground", ACCENT);
                UIManager.put("ScrollPane.background", PANEL);
                UIManager.put("Viewport.background", PANEL);
            } catch (Exception ignored) { }
            showLogin();
        });
    }
}