package bcn;

import java.util.HashMap;
import java.util.Map;
import solid.humank.inventories.policies.CoffeeInventoryPolicy;

interface Store {
    default int stock() { return stock("beans"); }
    default void setStock(int expected, int quantity) { setStock("beans", expected, quantity); }
    int stock(String ingredient);
    void setStock(String ingredient, int expected, int quantity);
    Ticket find(String id);
    Ticket insert(Ticket ticket);
    void replace(Ticket before, Ticket after);
}

final class MemoryStore implements Store {
    private final boolean inline;
    MemoryStore() { this(true); }
    MemoryStore(boolean inline) { this.inline = inline; }
    private final Map<String, Ticket> tickets = new HashMap<>();
    private final Map<String, Integer> portions = new HashMap<>();

    public synchronized int stock(String ingredient) { return portions.getOrDefault(ingredient, 0); }

    public synchronized void setStock(String ingredient, int expected, int quantity) {
        if (expected != stock(ingredient)) throw new IllegalStateException("Stock changed");
        portions.put(ingredient, quantity);
    }

    public synchronized Ticket find(String id) { return tickets.get(id); }

    public synchronized Ticket insert(Ticket ticket) {
        if (tickets.containsKey(ticket.id())) throw new IllegalStateException("Retry order");
        var next = new HashMap<>(portions);
        ticket.drink().ingredients(ticket.quantity()).forEach((key, count) ->
                next.put(key, CoffeeInventoryPolicy.reserve(stock(key), count)));
        portions.putAll(next);
        var started = inline ? ticket.start() : ticket;
        tickets.put(ticket.id(), started);
        return started;
    }

    public synchronized void replace(Ticket before, Ticket after) {
        if (!tickets.replace(before.id(), before, after)) throw new IllegalStateException("Retry update");
    }
}
