import java.util.ArrayList;
import java.util.List;

public class Cart {
    private List<Product> items = new ArrayList<>();

    public void addToCart(Product p) {
        items.add(p);
        System.out.println("\n✓ " + p.getName() + " added to cart!");
    }

    public void removeFromCart(int id) {
        items.removeIf(p -> p.getId() == id);
        System.out.println("\n✓ Item removed from cart.");
    }

    public void displayCart() {
        if (items.isEmpty()) {
            System.out.println("\nYour cart is empty.");
            return;
        }
        System.out.println("\n--- Your Cart ---");
        for (Product p : items) {
            System.out.println(p);
        }
    }

    public double calculateTotal() {
        return items.stream().mapToDouble(Product::getPrice).sum();
    }

    public void clearCart() {
        items.clear();
        System.out.println("\n✓ Cart cleared.");
    }
}