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

    private String stockKey(String ingredient) {
        return ingredient.equals("beans") ? "stock" : "stock#" + ingredient;
    }

    public int stock(String ingredient) {
        return Integer.parseInt(read(stockKey(ingredient)).getOrDefault("available", number(0)).n());
    }

    public void setStock(String ingredient, int expected, int quantity) {
        try {
            db.updateItem(r -> r.tableName(table).key(key(stockKey(ingredient)))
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
                Integer.parseInt(row.get("cups").n()),
                row.containsKey("product") ? new Drink(Drink.Product.valueOf(row.get("product").s()),
                        Drink.Size.valueOf(row.get("size").s()), Drink.Milk.valueOf(row.get("milk").s()),
                        row.get("takeaway").bool()) : Drink.DEFAULT);
    }

    private Map<String, AttributeValue> item(Ticket t) {
        var row = new java.util.HashMap<>(Map.of("pk", text("order#" + t.id()), "orderId", text(t.id()),
                "seat", number(t.table()), "qty", number(t.quantity()), "price", number(t.total()),
                "stage", text(t.stage().name()), "cups", number(t.cups())));
        row.put("product", text(t.drink().product().name()));
        row.put("size", text(t.drink().size().name()));
        row.put("milk", text(t.drink().milk().name()));
        row.put("takeaway", AttributeValue.fromBool(t.drink().takeaway()));
        return row;
    }

    private TransactWriteItem reserve(String ingredient, int quantity) {
        return TransactWriteItem.builder().update(u -> u.tableName(table).key(key(stockKey(ingredient)))
                .conditionExpression("#a >= :q").updateExpression("SET #a = #a - :q")
                .expressionAttributeNames(Map.of("#a", "available"))
                .expressionAttributeValues(Map.of(":q", number(quantity)))).build();
    }

    public Ticket insert(Ticket ticket) {
        var writes = new java.util.ArrayList<TransactWriteItem>();
        ticket.drink().ingredients(ticket.quantity()).forEach((key, count) -> writes.add(reserve(key, count)));
        var create = TransactWriteItem.builder().put(p -> p.tableName(table).item(item(ticket))
                .conditionExpression("attribute_not_exists(pk)")).build();
        try {
            writes.add(create);
            db.transactWriteItems(r -> r.transactItems(writes));
            return ticket;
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
