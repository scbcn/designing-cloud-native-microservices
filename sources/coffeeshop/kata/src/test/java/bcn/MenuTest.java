package bcn;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuTest {
    @Test
    void oatLatte() {
        var store = new MemoryStore();
        check(store, new Orders(store, new Cafe().quote()));
    }

    @Test
    void lastPortionHasOnlyOneWinner() throws Exception {
        var store = new MemoryStore();
        store.setStock(0, 1);
        var orders = new Orders(store, new Cafe().quote());
        try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var start = new java.util.concurrent.CyclicBarrier(2);
            var results = new java.util.ArrayList<java.util.concurrent.Future<Integer>>();
            for (String id : java.util.List.of("one", "two")) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        orders.place(id, 7, 1);
                        return 1;
                    } catch (IllegalStateException unavailable) {
                        return 0;
                    }
                }));
            }
            assertEquals(1, results.getFirst().get() + results.getLast().get());
            assertEquals(0, store.stock());
        }
    }

    static void check(Store store, Orders orders) {
        var drink = new Drink(Drink.Product.LATTE, Drink.Size.LARGE, Drink.Milk.OAT, true);
        store.setStock(0, 3);
        assertThrows(IllegalStateException.class, () -> orders.place("oat", 0, 2, drink));
        assertEquals(3, store.stock());
        store.setStock("OAT", 0, 31);
        orders.place("oat", 0, 2, drink);
        assertEquals(drink, orders.get("oat").drink());
        assertEquals(0, new BigDecimal("8.00").compareTo(orders.place("oat", 0, 2, drink).total()));
        assertEquals(29, store.stock("OAT"));
        assertEquals(true, new Inventory(store).count("OAT").get("low"));
        assertEquals(1, store.stock());
        assertThrows(IllegalArgumentException.class, () -> orders.place("wrong", 7, 1, drink));
        assertThrows(IllegalArgumentException.class, () ->
                new Drink(Drink.Product.ESPRESSO, Drink.Size.LARGE, Drink.Milk.OAT, false));
        store.setStock(1, 0);
    }
}
