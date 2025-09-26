import java.io.Serializable;

public class Room implements Serializable {
    private int roomNumber;
    private String category; // Standard, Deluxe, Suite
    private double price;
    private boolean isAvailable;

    public Room(int roomNumber, String category, double price) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isAvailable = true;
    }

    // Getters & Setters
    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    @Override
    public String toString() {
        return roomNumber + " - " + category + " - $" + price + " - " + (isAvailable ? "Available" : "Booked");
    }
}
