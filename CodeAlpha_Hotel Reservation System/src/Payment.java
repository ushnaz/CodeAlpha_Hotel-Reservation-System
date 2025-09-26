import javax.swing.JOptionPane;

public class Payment {
    public static boolean processPayment(double amount) {
        // Simulate payment success/failure
        int confirm = JOptionPane.showConfirmDialog(null,
                "Total Amount: $" + amount + "\nConfirm Payment?", "Payment",
                JOptionPane.YES_NO_OPTION);
        return confirm == JOptionPane.YES_OPTION;
    }
}
