package solid.humank.inventories.policies;

public final class CoffeeInventoryPolicy {
    private CoffeeInventoryPolicy() {}

    public static int reserve(int available, int quantity) {
        if (quantity < 1 || quantity > available) throw new IllegalStateException("Insufficient stock");
        return available - quantity;
    }
}
