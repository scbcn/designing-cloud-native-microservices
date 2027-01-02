# Three C4 views of the café

C4 describes a system at four levels of detail. These are the first three views from the [kata slides](../../slides/kata.html). Follow the links into Java for code.

## Context · who uses it?

```mermaid
C4Context
Person(team, "Workshop team", "Plays the café roles")
System(cafe, "Café service", "Tracks stock and orders")
Rel(team, cafe, "Runs a ticket")
```

The workshop team acts as counter staff, barista and waiter. These are roles in the exercise. The API does not enforce separate permissions per role.

## Containers · what runs?

A C4 container is a running application or data store. Follow the main preparation path. The standalone quote Lambda is separate. The [deployment view](README.md) shows the entry points.

```mermaid
C4Container
Container(api, "Counter", "Lambda", "API Gateway entry")
ContainerDb(db, "Tickets and stock", "DynamoDB")
Container(events, "OrderCreated", "EventBridge", "Pipe and bus")
Container(prep, "Preparation", "Lambda")
Rel(api, db, "Reserves")
Rel(db, events, "Streams")
Rel(events, prep, "Starts")
Rel(prep, db, "Updates")
UpdateLayoutConfig($c4ShapeInRow="2", $c4BoundaryInRow="1")
```

## Components · who decides?

```mermaid
C4Component
Container_Boundary(fn, "Counter Lambda") {
Component(api, "Counter", "HTTP adapter")
Component(orders, "Orders", "Spring service")
Component(store, "DynamoStore", "Persistence")
Component(ticket, "Ticket", "Delivery rules")
}
Rel(api, orders, "Calls")
Rel(orders, store, "Saves")
Rel(orders, ticket, "Checks readiness")
UpdateLayoutConfig($c4ShapeInRow="2", $c4BoundaryInRow="1")
```

[Counter](../../sources/coffeeshop/kata/src/main/java/bcn/Counter.java) maps HTTP inputs to [Orders](../../sources/coffeeshop/kata/src/main/java/bcn/Orders.java). Orders asks [Ticket](../../sources/coffeeshop/kata/src/main/java/bcn/Ticket.java) to decide whether delivery is allowed. [DynamoStore](../../sources/coffeeshop/kata/src/main/java/bcn/DynamoStore.java) protects updates against competing writes. Read [the state changes](domain-model.md).
