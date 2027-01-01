package solid.humank.coffeeshop.order.models;

import lombok.AccessLevel;
import lombok.Setter;
import solid.humank.ddd.commons.baseclasses.EntityId;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class OrderId extends EntityId {

    public OrderId() {
        super();
        this.abbr = "ord";
    }

    public OrderId(long seqNo, OffsetDateTime createdDate) {
        super(seqNo, createdDate);
        this.abbr = "ord";
    }

    public static OrderId fromString(String transRequest) {
        String[] idString = transRequest.split("-");
        String dateString = idString[1];

        OffsetDateTime createdDate = java.time.LocalDateTime.parse(dateString,
                DateTimeFormatter.ofPattern("uuuuMMddHHmmss")).atOffset(java.time.ZoneOffset.UTC);
        
        return new OrderId(Long.parseLong(idString[2]), createdDate);
    }

    public OffsetDateTime getCreatedDate() {
        return super.getOccurredDate();
    }
}
