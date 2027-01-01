package bcn;

import java.util.HashMap;
import java.util.Map;
import solid.humank.inventories.policies.CoffeeInventoryPolicy;

interface Store {
    int stock();
    void setStock(int expected, int quantity);
    Ticket find(String id);
    void insert(Ticket ticket);
    void replace(Ticket before, Ticket after);
}

final class MemoryStore implements Store {
    private final Map<String, Ticket> tickets = new HashMap<>();
    private int stock;

    public synchronized int stock() { return stock; }

    public synchronized void setStock(int expected, int quantity) {
        if (expected != stock) throw new IllegalStateException("Stock changed");
        stock = quantity;
    }

    public synchronized Ticket find(String id) { return tickets.get(id); }

    public synchronized void insert(Ticket ticket) {
        if (tickets.containsKey(ticket.id())) throw new IllegalStateException("Retry order");
        stock = CoffeeInventoryPolicy.reserve(stock, ticket.quantity());
        tickets.put(ticket.id(), ticket);
    }

    public synchronized void replace(Ticket before, Ticket after) {
        if (!tickets.replace(before.id(), before, after)) throw new IllegalStateException("Retry update");
    }
}
