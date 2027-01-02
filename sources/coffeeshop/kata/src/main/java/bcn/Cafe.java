package bcn;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import solid.humank.coffeeshop.order.commands.CreateOrder;
import solid.humank.coffeeshop.order.exceptions.AggregateException;
import solid.humank.coffeeshop.order.models.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.function.IntFunction;

@SpringBootApplication
public class Cafe {
    @Bean
    IntFunction<BigDecimal> quote() {
        return quantity -> {
            if (quantity < 1 || quantity > 10) {
                throw new IllegalArgumentException("Choose 1 to 10 Americanos");
            }
            var item = new OrderItem("Americano", quantity, new BigDecimal("2.50"));
            var command = new CreateOrder(new OrderId(1, OffsetDateTime.now()), "7",
                    OrderStatus.INITIAL, List.of(item));
            try {
                return Order.create(command).totalFee();
            } catch (AggregateException e) {
                throw new IllegalArgumentException("Invalid order", e);
            }
        };
    }

    public static class Handler implements RequestHandler<Integer, BigDecimal> {
        private final IntFunction<?> quote = runtime()
                .getBean("quote", IntFunction.class);

        public BigDecimal handleRequest(Integer quantity, Context context) {
            return (BigDecimal) quote.apply(quantity);
        }
    }

    @Bean
    Store store() {
        String table = System.getenv("CAFE_TABLE");
        return table == null ? new MemoryStore() : new DynamoStore(DynamoDbClient.create(), table);
    }

    static ConfigurableApplicationContext runtime() {
        return new SpringApplicationBuilder(Cafe.class).web(WebApplicationType.NONE).run();
    }

    public static void main(String[] args) {
        if (args.length == 0 || args[0].startsWith("--")) {
            new SpringApplicationBuilder(Cafe.class).properties("server.address=127.0.0.1").run(args);
            return;
        }
        System.out.println(new Handler().handleRequest(Integer.valueOf(args[0]), null));
    }
}
