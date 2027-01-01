package bcn;

import java.math.BigDecimal;
import java.util.Map;

/** One ticket contains identical drinks. Prices are in euro cents. */
public record Drink(Product product, Size size, Milk milk, boolean takeaway) {
    public enum Product {
        ESPRESSO(180), AMERICANO(250), LATTE(320), CAPPUCCINO(340);
        final int cents;
        Product(int cents) { this.cents = cents; }
    }
    public enum Size { STANDARD, LARGE }
    public enum Milk { NONE, DAIRY, OAT }
    static final Drink DEFAULT = new Drink(Product.AMERICANO, Size.STANDARD, Milk.NONE, false);

    public Drink {
        if (product == null || size == null || milk == null) throw new IllegalArgumentException();
        boolean needsMilk = product == Product.LATTE || product == Product.CAPPUCCINO;
        if (needsMilk != (milk != Milk.NONE)) throw new IllegalArgumentException("Invalid milk selection");
    }

    public BigDecimal getPrice() {
        return BigDecimal.valueOf(product.cents + (size == Size.LARGE ? 50 : 0) + (milk == Milk.OAT ? 30 : 0), 2);
    }

    Map<String, Integer> ingredients(int quantity) {
        if (milk == Milk.NONE) return Map.of("beans", quantity);
        return Map.of("beans", quantity, milk.name(), quantity);
    }
}
