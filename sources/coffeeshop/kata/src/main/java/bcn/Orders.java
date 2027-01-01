package bcn;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;

@Service
final class Orders {
    private final Store store;
    private final IntFunction<BigDecimal> quote;

    Orders(Store store, IntFunction<BigDecimal> quote) {
        this.store = store;
        this.quote = quote;
    }

    static String id(String value) {
        if (value == null || !value.matches("[a-zA-Z0-9_-]{1,48}"))
            throw new IllegalArgumentException("Invalid ticket ID");
        return value;
    }

    Ticket place(String id, int table, int quantity) {
        if (table < 1 || table > 999) throw new IllegalArgumentException("Invalid table");
        Ticket previous = store.find(id(id));
        if (previous != null) {
            if (previous.table() != table || previous.quantity() != quantity)
                throw new IllegalStateException("Ticket ID already used");
            return previous;
        }
        Ticket ticket = new Ticket(id, table, quantity, quote.apply(quantity), Ticket.Stage.PLACED, 0);
        store.insert(ticket);
        // In the sandbox DynamoDB Streams and EventBridge deliver the insertion.
        return store instanceof MemoryStore ? start(id) : ticket;
    }

    Ticket get(String id) {
        Ticket ticket = store.find(id(id));
        if (ticket == null) throw new NoSuchElementException("Unknown order");
        return ticket;
    }

    Ticket start(String id) { return change(id, Ticket::start); }
    Ticket complete(String id, int cup) { return change(id, t -> t.complete(cup)); }
    Ticket deliver(String id) { return change(id, Ticket::deliver); }

    private Ticket change(String id, UnaryOperator<Ticket> action) {
        var before = get(id);
        var after = action.apply(before);
        if (after != before) store.replace(before, after);
        return after;
    }
}
