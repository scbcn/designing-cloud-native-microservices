# One possible board

**Pass one** Customer arrived → Order placed → Cup 1 brewed → Cup 2 brewed → Drinks delivered → Friend arrived → Guests left → Table cleared. The cups could finish in either order.

**Pass two** The customer asks to place the order. The barista marks each cup. The waiter asks to deliver. Each request can fail. The team chooses to wait for both cups.

```mermaid
flowchart TD
  A[Customer asks to place order] --> B[Order placed]
  B --> C[Cup 1 brewed]
  B --> D[Cup 2 brewed]
  C --> E{Both distinct cups ready?}
  D --> E
  E -->|No| F[Wait for remaining cup]
  E -->|Yes| G[Waiter requests delivery]
  G --> H[Drinks delivered]
  H --> I[Friend arrived]
  I --> J[Guests left]
  J --> K[Waiter clears table]
  K --> L[Table cleared]
  classDef fact fill:#ffd19b,color:#222
  classDef request fill:#bce1ff,color:#222
  classDef rule fill:#ffea91,color:#222
  class B,C,D,H,I,J,L fact
  class A,G,K request
  class E,F rule
```

**Pass three** “When a cup is marked, if every ordered cup is ready, release the ticket for delivery.” Marking cup 1 twice still leaves cup 2 outstanding. A different café might deliver each immediately. That version needs to track which cup reached the table and whether a second trip is due.

**Compare** Find one event your board splits, one rule you assumed and one missing perspective. Ask a waiter how often the first drink gets cold. Record what observation would change your policy. Leave payment timing open.

[Return to the workshop](README.md) · [Try the architecture kata](../architecture-kata/README.md)
