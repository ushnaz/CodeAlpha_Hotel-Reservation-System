import java.io.Serializable;
import java.time.LocalDate;

public class Booking implements Serializable {
    private static int counter = 1000;
    private int bookingID;
    private String guestName;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double amountPaid;

    public Booking(String guestName, Room room, LocalDate checkIn, LocalDate checkOut) {
        this.bookingID = counter++;
        this.guestName = guestName;
        this.room = room;
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
        this.amountPaid = room.getPrice() * (checkOut.toEpochDay() - checkIn.toEpochDay());
        room.setAvailable(false); // Mark room as booked
    }

    public int getBookingID() { return bookingID; }
    public String getGuestName() { return guestName; }
    public Room getRoom() { return room; }
    public double getAmountPaid() { return amountPaid; }

    public void viewBookingDetails() {
        System.out.println("Booking ID: " + bookingID);
        System.out.println("Guest: " + guestName);
        System.out.println("Room: " + room);
        System.out.println("Amount Paid: $" + amountPaid);
    }
}
