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
