package bcn;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class Counter {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);

    record Purchase(String id, int table, int quantity) {}
    record Selection(String id, int table, int quantity, Drink drink) {}
    record Count(int expected, int quantity) {}

    private final Orders orders;
    private final Inventory inventory;
    private final IntFunction<BigDecimal> quote;

    public Counter(Orders orders, Store store, IntFunction<BigDecimal> quote) {
        this.orders = orders;
        this.inventory = new Inventory(store);
        this.quote = quote;
    }

    @RequestMapping(value = {"/inventory", "/inventory/**", "/menu", "/order", "/order/**", "/coffee", "/coffee/**", "/quote/**"},
            produces = "application/json")
    public ResponseEntity<String> http(HttpServletRequest request, @RequestBody(required = false) String body) {
        return dispatch(request.getMethod(), request.getRequestURI(), body);
    }

    private static ResponseEntity<String> result(int status, Object body) {
        try {
            return ResponseEntity.status(status).body(JSON.writeValueAsString(body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Serialization failed", e);
        }
    }

    ResponseEntity<String> dispatch(String method, String path, String body) {
        String[] parts = path.split("/", -1);
        try {
            return switch (method + " " + path) {
                case "GET /menu" -> result(200, java.util.Arrays.stream(Drink.Product.values())
                        .map(p -> Map.of("product", p.name(), "cents", p.cents)).toList());
                case "GET /coffee" ->
                    result(200, Map.of("name", "Americano", "price", quote.apply(1)));
                case String route when route.matches("GET /quote/[0-9]+") -> result(200, quote.apply(Integer.parseInt(parts[2])));
                case String route when route.matches("GET /inventory(/[^/]+)?") ->
                    result(200, inventory.count(parts.length == 2 ? "beans" : parts[2]));
                case String route when route.matches("PUT /inventory(/[^/]+)?") -> {
                    var count = JSON.readValue(body, Count.class);
                    if (count == null) throw new IllegalArgumentException();
                    yield result(200, inventory.adjust(parts.length == 2 ? "beans" : parts[2],
                            count.expected(), count.quantity()));
                }
                case "POST /order" -> {
                    var input = JSON.readTree(body);
                    if (input.has("drink")) {
                        var selection = JSON.treeToValue(input, Selection.class);
                        if (selection.drink() == null) throw new IllegalArgumentException();
                        yield result(201, orders.place(selection.id(), selection.table(),
                                selection.quantity(), selection.drink()));
                    }
                    var order = JSON.readValue(body, Purchase.class);
                    if (order == null) throw new IllegalArgumentException();
                    yield result(201, orders.place(order.id(), order.table(), order.quantity()));
                }
                case String route when route.matches("GET /order/[^/]+") -> result(200, orders.get(parts[2]));
                case String route when route.matches("PUT /coffee/[^/]+/[0-9]+") ->
                    result(200, orders.complete(parts[2], Integer.parseInt(parts[3])));
                case String route when route.matches("PUT /order/[^/]+/deliver") ->
                    result(200, orders.deliver(parts[2]));
                default -> result(404, "Unknown route");
            };
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return result(400, "Invalid request");
        } catch (NoSuchElementException e) {
            return result(404, e.getMessage());
        } catch (IllegalStateException e) {
            return result(409, e.getMessage());
        }
    }

    public static class Api implements RequestHandler<Map<String, Object>, Map<String, Object>> {
        private final Counter counter;

        public Api() { this(Cafe.runtime().getBean(Counter.class)); }
        Api(Counter counter) { this.counter = counter; }

        public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
            var request = (Map<?, ?>) event.get("requestContext");
            var http = (Map<?, ?>) request.get("http");
            var response = Boolean.TRUE.equals(event.get("isBase64Encoded"))
                    ? result(400, "Use JSON")
                    : counter.dispatch((String) http.get("method"), (String) event.get("rawPath"),
                            (String) event.get("body"));
            return Map.of("statusCode", response.getStatusCode().value(), "body", response.getBody(),
                    "headers", Map.of("Content-Type", "application/json"));
        }
    }

    public static class Preparation implements RequestHandler<Map<String, String>, String> {
        private final Orders orders = Cafe.runtime().getBean(Orders.class);

        public String handleRequest(Map<String, String> event, Context context) {
            return orders.start(event.get("id")).stage().name();
        }
    }
}
