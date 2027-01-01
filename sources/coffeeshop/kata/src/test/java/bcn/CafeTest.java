package bcn;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CafeTest {
    @Test
    void quoteTwoAndRejectEmptyOrder() {
        var handler = new Cafe.Handler();
        assertEquals(0, new BigDecimal("5.00").compareTo(handler.handleRequest(2, null)));
        assertThrows(IllegalArgumentException.class, () -> handler.handleRequest(0, null));
    }
}
