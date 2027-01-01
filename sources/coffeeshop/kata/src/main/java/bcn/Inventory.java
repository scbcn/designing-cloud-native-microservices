package bcn;

import java.util.Map;
import java.util.Set;


final class Inventory {
    private final Store store;
    Inventory(Store store) { this.store = store; }

    Map<String, Object> count(String ingredient) {
        if (!Set.of("beans", "OAT", "DAIRY").contains(ingredient)) throw new IllegalArgumentException();
        int remaining = store.stock(ingredient);
        return Map.of("quantity", remaining, "low", remaining < 30, "capacity", 100);
    }

    Map<String, Object> adjust(String ingredient, int expected, int quantity) {
        if (quantity < 0 || quantity > 100) throw new IllegalArgumentException();
        count(ingredient);
        store.setStock(ingredient, expected, quantity);
        return count(ingredient);
    }
}
