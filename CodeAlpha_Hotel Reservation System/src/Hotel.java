import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Hotel implements Serializable {
    private String name;
    private String location;
    private List<Room> rooms;
    private List<Booking> bookings;

    public Hotel(String name, String location) {
        this.name = name;
        this.location = location;
        rooms = new ArrayList<>();
        bookings = new ArrayList<>();
    }

    // Add rooms
    public void addRoom(Room room) { rooms.add(room); }

    // Search available rooms
    public List<Room> searchRooms(String category) {
        List<Room> available = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getCategory().equalsIgnoreCase(category) && room.isAvailable()) {
                available.add(room);
            }
        }
        return available;
    }

    // Book a room
    public Booking bookRoom(String guestName, Room room, LocalDate checkIn, LocalDate checkOut) {
        Booking booking = new Booking(guestName, room, checkIn, checkOut);
        bookings.add(booking);
        saveData(); // Save to file
        return booking;
    }

    // Cancel booking
    public boolean cancelBooking(int bookingID) {
        for (Booking b : bookings) {
            if (b.getBookingID() == bookingID) {
                b.getRoom().setAvailable(true);
                bookings.remove(b);
                saveData();
                return true;
            }
        }
        return false;
    }

    public List<Booking> getBookings() { return bookings; }

    // Save and load data using File I/O
    public void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("hotel.dat"))) {
            oos.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Hotel loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("hotel.dat"))) {
            return (Hotel) ois.readObject();
        } catch (Exception e) {
            return new Hotel("Grand Hotel", "Amsterdam");
        }
    }
    public void initializeRooms() {
        if (!rooms.isEmpty()) return; // Avoid duplicates if rooms already exist

        // Standard Rooms 101-110
        for (int i = 101; i <= 110; i++) {
            rooms.add(new Room(i, "Standard", 100));
        }

        // Deluxe Rooms 201-205
        for (int i = 201; i <= 205; i++) {
            rooms.add(new Room(i, "Deluxe", 150));
        }

        // Suite Rooms 301-303
        for (int i = 301; i <= 303; i++) {
            rooms.add(new Room(i, "Suite", 250));
        }

        saveData(); // Save rooms to file
    }

}
