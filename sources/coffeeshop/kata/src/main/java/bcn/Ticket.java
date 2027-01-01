package bcn;

import java.math.BigDecimal;
import solid.humank.coffeeshop.coffee.policies.CoffeeMakePolicy;

public record Ticket(String id, int table, int quantity, BigDecimal total, Stage stage, @com.fasterxml.jackson.annotation.JsonIgnore int cups, Drink drink) {
    Ticket(String id, int table, int quantity, BigDecimal total, Stage stage, int cups) {
        this(id, table, quantity, total, stage, cups, Drink.DEFAULT);
    }
    public enum Stage { PLACED, PREPARING, READY, DELIVERED }

    Ticket start() {
        return stage == Stage.PLACED ? with(Stage.PREPARING, 0) : this;
    }

    Ticket complete(int cup) {
        if (stage == Stage.PLACED) throw new IllegalStateException("Preparation has not started");
        int next = CoffeeMakePolicy.complete(cups, cup, quantity);
        if (next == cups) return this;
        return with(Integer.bitCount(next) == quantity ? Stage.READY : Stage.PREPARING, next);
    }

    Ticket deliver() {
        if (stage == Stage.DELIVERED) return this;
        if (stage != Stage.READY) throw new IllegalStateException("Wait for all cups");
        return with(Stage.DELIVERED, cups);
    }

    private Ticket with(Stage next, int mask) {
        return new Ticket(id, table, quantity, total, next, mask, drink);
    }

    public int getReadyCount() {
        return Integer.bitCount(cups);
    }
}
