package bcn;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowTest {
    private final Store store = new MemoryStore();
    private final Orders orders = new Orders(store, new Cafe().quote());

    @Test
    void reserveOnceAndWaitForEveryCup() {
        store.setStock(0, 3);
        var order = orders.place("a", 7, 2);
        assertEquals(order, orders.place("a", 7, 2));
        assertEquals(1, store.stock());
        assertThrows(IllegalStateException.class, () -> orders.place("a", 8, 2));
        assertThrows(IllegalStateException.class, () -> orders.place("b", 7, 2));
        assertNull(store.find("b"));
        assertThrows(IllegalStateException.class, () -> store.setStock(3, 5));
        assertThrows(IllegalArgumentException.class, () -> orders.complete("a", 3));
        orders.complete("a", 2);
        assertEquals(1, orders.complete("a", 2).getReadyCount());
        assertThrows(IllegalStateException.class, () -> orders.deliver("a"));
        assertEquals(Ticket.Stage.READY, orders.complete("a", 1).stage());
        var delivered = orders.deliver("a");
        assertEquals(Ticket.Stage.DELIVERED, delivered.stage());
        assertEquals(delivered, orders.start("a"));
        assertEquals(delivered, orders.deliver("a"));
    }

    @Test
    void insertionEventStartsPreparationExactlyOnce() {
        var store = new MemoryStore(false);
        var orders = new Orders(store, new Cafe().quote());
        store.setStock(0, 2);
        var ticket = new Ticket("ticket", 7, 2, new java.math.BigDecimal("5.00"), Ticket.Stage.PLACED, 0);
        store.insert(ticket);
        assertThrows(IllegalStateException.class, () -> orders.complete("ticket", 1));
        assertEquals(Ticket.Stage.PREPARING, orders.start("ticket").stage());
        var partial = orders.complete("ticket", 1);
        assertEquals(partial, orders.start("ticket"));
        assertThrows(IllegalStateException.class, () -> store.replace(ticket, ticket.start()));
    }

    @Test
    void gatewayRequestsUseTheSameWorkflow() {
        var api = new Counter.Api(new Counter(orders, store, new Cafe().quote()));
        assertEquals(400, send(api, "PUT", "/inventory", "{}").get("statusCode"));
        assertEquals(200, send(api, "PUT", "/inventory", """
            {"expected":0,"quantity":2}""").get("statusCode"));
        assertEquals(201, send(api, "POST", "/order", """
            {"id":"test","table":7,"quantity":2}""").get("statusCode"));
        assertEquals(409, send(api, "PUT", "/order/test/deliver", "").get("statusCode"));
        assertEquals(200, send(api, "PUT", "/coffee/test/1", "").get("statusCode"));
        assertEquals(200, send(api, "PUT", "/coffee/test/2", "").get("statusCode"));
        assertTrue(send(api, "PUT", "/order/test/deliver", "").get("body").toString().contains("DELIVERED"));
    }

    private Map<String, Object> send(Counter.Api api, String method, String path, String body) {
        return api.handleRequest(Map.of("requestContext", Map.of("http", Map.of("method", method)),
                "rawPath", path, "body", body), null);
    }
}
