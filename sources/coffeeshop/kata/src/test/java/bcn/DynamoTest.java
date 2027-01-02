package bcn;

import java.net.URI;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import static org.junit.jupiter.api.Assertions.*;

class DynamoTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_DYNAMO_LOCAL", matches = "true")
    void conditionalPersistenceAndReplayedEvents() {
        verify(URI.create("http://127.0.0.1:8000"));
    }

    static void verify(URI endpoint) {
        try (var db = DynamoDbClient.builder().region(Region.EU_WEST_1)
                .endpointOverride(endpoint)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
                .build()) {
            String name = "test-" + UUID.randomUUID();
            db.createTable(t -> t.tableName(name).billingMode(BillingMode.PAY_PER_REQUEST)
                    .attributeDefinitions(AttributeDefinition.builder().attributeName("pk")
                            .attributeType(ScalarAttributeType.S).build())
                    .keySchema(KeySchemaElement.builder().attributeName("pk").keyType(KeyType.HASH).build()));
            try {
                var store = new DynamoStore(db, name);
                var orders = new Orders(store, new Cafe().quote());
                MenuTest.check(store, orders);
                store.setStock(0, 3);
                var ticket = orders.place("abc", 7, 2);
                assertEquals(Ticket.Stage.PLACED, ticket.stage());
                assertEquals(1, store.stock());
                assertThrows(IllegalStateException.class, () -> store.insert(ticket));
                assertThrows(IllegalStateException.class, () -> orders.place("another", 7, 2));
                assertNull(store.find("another"));
                assertEquals(1, store.stock());
                orders.start("abc");
                orders.complete("abc", 1);
                assertEquals(1, orders.start("abc").getReadyCount());
                assertThrows(IllegalStateException.class, () -> store.replace(ticket, ticket.start()));
                orders.complete("abc", 2);
                orders.deliver("abc");
                assertEquals(Ticket.Stage.DELIVERED, new DynamoStore(db, name).find("abc").stage());
            } finally {
                db.deleteTable(t -> t.tableName(name));
            }
        }
    }
}
