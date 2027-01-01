package bcn;

import java.math.BigDecimal;
import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

final class DynamoStore implements Store {
    private final DynamoDbClient db;
    private final String table;

    DynamoStore(DynamoDbClient db, String table) {
        this.db = db;
        this.table = table;
    }

    private static AttributeValue text(String value) { return AttributeValue.fromS(value); }
    private static AttributeValue number(Number value) { return AttributeValue.fromN(value.toString()); }
    private static Map<String, AttributeValue> key(String id) { return Map.of("pk", text(id)); }

    private Map<String, AttributeValue> read(String id) {
        return db.getItem(r -> r.tableName(table).key(key(id)).consistentRead(true)).item();
    }

    public int stock() {
        return Integer.parseInt(read("stock").getOrDefault("available", number(0)).n());
    }

    public void setStock(int expected, int quantity) {
        try {
            db.updateItem(r -> r.tableName(table).key(key("stock"))
                    .updateExpression("SET #a = :new")
                    .conditionExpression(expected == 0 ? "attribute_not_exists(pk) OR #a = :old" : "#a = :old")
                    .expressionAttributeNames(Map.of("#a", "available"))
                    .expressionAttributeValues(Map.of(":new", number(quantity), ":old", number(expected))));
        } catch (ConditionalCheckFailedException e) {
            throw new IllegalStateException("Stock changed", e);
        }
    }

    public Ticket find(String id) {
        var row = read("order#" + id);
        if (row.isEmpty()) return null;
        return new Ticket(id, Integer.parseInt(row.get("seat").n()), Integer.parseInt(row.get("qty").n()),
                new BigDecimal(row.get("price").n()), Ticket.Stage.valueOf(row.get("stage").s()),
                Integer.parseInt(row.get("cups").n()));
    }

    private Map<String, AttributeValue> item(Ticket t) {
        return Map.of("pk", text("order#" + t.id()), "orderId", text(t.id()),
                "seat", number(t.table()), "qty", number(t.quantity()), "price", number(t.total()),
                "stage", text(t.stage().name()), "cups", number(t.cups()));
    }

    public void insert(Ticket ticket) {
        var reserve = TransactWriteItem.builder().update(u -> u.tableName(table).key(key("stock"))
                .conditionExpression("#a >= :q").updateExpression("SET #a = #a - :q")
                .expressionAttributeNames(Map.of("#a", "available"))
                .expressionAttributeValues(Map.of(":q", number(ticket.quantity())))).build();
        var create = TransactWriteItem.builder().put(p -> p.tableName(table).item(item(ticket))
                .conditionExpression("attribute_not_exists(pk)")).build();
        try {
            db.transactWriteItems(r -> r.transactItems(reserve, create));
        } catch (TransactionCanceledException e) {
            if (e.cancellationReasons().stream().noneMatch(r -> "ConditionalCheckFailed".equals(r.code())
                    || "TransactionConflict".equals(r.code()))) throw e;
            throw new IllegalStateException("Check stock or retry order", e);
        }
    }

    public void replace(Ticket before, Ticket after) {
        try {
            db.putItem(r -> r.tableName(table).item(item(after))
                    .conditionExpression("#s = :s AND #c = :c")
                    .expressionAttributeNames(Map.of("#s", "stage", "#c", "cups"))
                    .expressionAttributeValues(Map.of(":s", text(before.stage().name()), ":c", number(before.cups()))));
        } catch (ConditionalCheckFailedException e) {
            throw new IllegalStateException("Retry update", e);
        }
    }
}
