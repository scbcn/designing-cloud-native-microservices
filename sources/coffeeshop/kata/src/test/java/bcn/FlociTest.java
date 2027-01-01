package bcn;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

class FlociTest {
    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_FLOCI", matches = "true")
    void transactionsAndConditionalUpdates() {
        try (var floci = new GenericContainer<>("floci/floci:2.8.0")
                .withExposedPorts(4566).waitingFor(Wait.forListeningPort())) {
            floci.start();
            DynamoTest.verify(URI.create("http://" + floci.getHost() + ":" + floci.getMappedPort(4566)));
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_FLOCI_NATIVE", matches = "true")
    void nativeEmulator() {
        DynamoTest.verify(URI.create("http://127.0.0.1:4566"));
    }
}
