package solid.humank.coffeeshop.coffee.policies;

public final class CoffeeMakePolicy {
    private CoffeeMakePolicy() {}

    // Cup numbers are stable, so retrying the same completion cannot count twice.
    public static int complete(int mask, int cup, int quantity) {
        if (cup < 1 || cup > quantity) throw new IllegalArgumentException("Unknown cup");
        return mask | (1 << (cup - 1));
    }
}
