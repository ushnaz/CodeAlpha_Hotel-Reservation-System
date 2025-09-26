import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;


class HotelReservationEnhancedGUI {
    private Hotel hotel;

    public HotelReservationEnhancedGUI() {
        hotel = Hotel.loadData();
        hotel.initializeRooms();

        JFrame frame = new JFrame("Hotel Reservation System");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // Top Panel - Input
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField guestField = new JTextField();
        topPanel.add(new JLabel("Guest Name:"));
        topPanel.add(guestField);

        String[] categories = {"Standard", "Deluxe", "Suite"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        topPanel.add(new JLabel("Room Category:"));
        topPanel.add(categoryBox);

        JSpinner checkInSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner checkOutSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        topPanel.add(new JLabel("Check-In Date:"));
        topPanel.add(checkInSpinner);
        topPanel.add(new JLabel("Check-Out Date:"));
        topPanel.add(checkOutSpinner);

        frame.add(topPanel, BorderLayout.NORTH);

        // Center Panel - Tables
        DefaultTableModel roomModel = new DefaultTableModel(new String[]{"Room No", "Category", "Price", "Availability"}, 0);
        JTable roomTable = new JTable(roomModel);
        JScrollPane roomScroll = new JScrollPane(roomTable);
        roomScroll.setBorder(BorderFactory.createTitledBorder("Available Rooms"));

        DefaultTableModel bookingModel = new DefaultTableModel(new String[]{"ID", "Guest", "Room", "CheckIn", "CheckOut", "Paid"}, 0);
        JTable bookingTable = new JTable(bookingModel);
        JScrollPane bookingScroll = new JScrollPane(bookingTable);
        bookingScroll.setBorder(BorderFactory.createTitledBorder("Bookings"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, roomScroll, bookingScroll);
        splitPane.setDividerLocation(200);
        frame.add(splitPane, BorderLayout.CENTER);

        // Bottom Panel - Buttons
        JPanel bottomPanel = new JPanel();
        JButton searchBtn = new JButton("Search Rooms");
        JButton bookBtn = new JButton("Book Selected Room");
        JButton cancelBtn = new JButton("Cancel Booking");
        bottomPanel.add(searchBtn);
        bottomPanel.add(bookBtn);
        bottomPanel.add(cancelBtn);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // Actions
        searchBtn.addActionListener(e -> {
            roomModel.setRowCount(0); // Clear previous
            String category = (String) categoryBox.getSelectedItem();
            List<Room> available = hotel.searchRooms(category);
            if (available.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No rooms available in " + category);
            } else {
                for (Room r : available) {
                    roomModel.addRow(new Object[]{r.getRoomNumber(), r.getCategory(), r.getPrice(), r.isAvailable() ? "Yes" : "No"});
                }
            }
        });

        bookBtn.addActionListener(e -> {
            int selectedRow = roomTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Select a room first!");
                return;
            }
            String guestName = guestField.getText();
            int roomNo = (int) roomModel.getValueAt(selectedRow, 0);
            Room selectedRoom = null;
            for (Room r : hotel.searchRooms((String) categoryBox.getSelectedItem())) {
                if (r.getRoomNumber() == roomNo) selectedRoom = r;
            }
            if (selectedRoom == null) return;

            LocalDate checkIn = ((Date) checkInSpinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate checkOut = ((Date) checkOutSpinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if (Payment.processPayment(selectedRoom.getPrice())) {
                Booking booking = hotel.bookRoom(guestName, selectedRoom, checkIn, checkOut);
                bookingModel.addRow(new Object[]{booking.getBookingID(), booking.getGuestName(), booking.getRoom().getRoomNumber(),
                        checkIn, checkOut, booking.getAmountPaid()});
                roomModel.removeRow(selectedRow);
                JOptionPane.showMessageDialog(frame, "Room Booked! Booking ID: " + booking.getBookingID());
            }
        });

        cancelBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(frame, "Enter Booking ID to cancel:");
            try {
                int id = Integer.parseInt(input);
                if (hotel.cancelBooking(id)) {
                    JOptionPane.showMessageDialog(frame, "Booking Cancelled!");
                    // Refresh booking table
                    bookingModel.setRowCount(0);
                    for (Booking b : hotel.getBookings()) {
                        bookingModel.addRow(new Object[]{b.getBookingID(), b.getGuestName(), b.getRoom().getRoomNumber(),
                                b.getRoom().isAvailable() ? "Yes" : "No", "", b.getAmountPaid()});
                    }
                } else {
                    JOptionPane.showMessageDialog(frame, "Booking ID not found!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid ID!");
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HotelReservationEnhancedGUI::new);
    }
}
