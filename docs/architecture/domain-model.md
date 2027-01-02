# A ticket remembers which cups are ready

```mermaid
classDiagram
  Orders --> Store : reads and writes
  Orders --> Ticket : asks to deliver
  Ticket --> Drink : one selection
  Ticket --> CoffeeMakePolicy : checks cup number
  MemoryStore ..|> Store
  DynamoStore ..|> Store
  class Ticket {
    String id
    int table
    int quantity
    BigDecimal total
    Stage stage
    int cups
    complete(cup)
    deliver()
  }
```

A [drink](../../sources/coffeeshop/kata/src/main/java/bcn/Drink.java) specifies product, size, milk and takeaway. One ticket repeats that selection. The two-cup example uses the default Americano. [Cafe.quote](../../sources/coffeeshop/kata/src/main/java/bcn/Cafe.java) uses the order domain to calculate its price. Other selections use the drink price. The ticket tracks workflow separately from the pricing model.

```mermaid
stateDiagram-v2
  [*] --> PLACED : save and reserve
  PLACED --> PREPARING : start
  PREPARING --> PREPARING : cup still missing
  PREPARING --> READY : all distinct cups marked
  READY --> DELIVERED : confirm delivery
  DELIVERED --> DELIVERED : repeat delivery
```

[Ticket.complete](../../sources/coffeeshop/kata/src/main/java/bcn/Ticket.java) stores one bit per cup. For two drinks, 00 becomes 01 after cup 1, stays 01 on a repeat and becomes 11 after cup 2. Counting set bits gives readyCount. A delivery attempt at 01 raises a conflict. The [HTTP adapter](../../sources/coffeeshop/kata/src/main/java/bcn/Counter.java) returns 409. [Try the sequence](../hands-on/api-examples.md).
