# One ticket over HTTP

Start a [fresh local counter](local-development.md). In a second terminal, predict the response before each call. The first update assumes empty stock.

```bash
url=http://127.0.0.1:8080
curl -i "$url/quote/2"
curl -i -X PUT "$url/inventory" -H 'Content-Type: application/json' -d '{"expected":0,"quantity":10}'
for attempt in 1 2; do
  curl -i "$url/order" -H 'Content-Type: application/json' -d '{"id":"A","table":7,"quantity":2}'
done
curl -i "$url/inventory"
curl -i -X PUT "$url/coffee/A/1"
curl -i -X PUT "$url/order/A/deliver"
curl -i -X PUT "$url/coffee/A/2"
curl -i -X PUT "$url/order/A/deliver"
```

Expect €5.00, two 201 responses for A, eight portions left, one ready cup, 409, READY, then DELIVERED. Repeat cup 1 before cup 2. Why does the waiter still have to wait? [Check the rule](../architecture/domain-model.md).

## HTTP contract

| Method and path | Request or result |
| --- | --- |
| GET /coffee | Americano at €2.50 |
| GET /quote/2 | Total for 1–10 drinks, without reserving stock |
| GET /inventory | Remaining portions |
| PUT /inventory | Set a count with `{"expected":0,"quantity":10}`. A stale count returns 409 |
| POST /order | `{"id":"table7-001","table":7,"quantity":2}`. Reuse the same ID and payload to retry |
| GET /order/{id} | Stage, price, table, quantity and readyCount |
| PUT /coffee/{id}/{cup} | Mark cup 1 through quantity ready. Repeating a cup is safe |
| PUT /order/{id}/deliver | Deliver a READY order. Repeating delivery is safe |

Use a unique ID per order (1–48 letters, digits, underscores or hyphens). Refresh after a conflict. An order cannot be changed by reusing its ID. Each ticket covers one to ten identical drinks. Payments and cancellations remain discussion cards. GET /menu lists the four base prices in euro cents. POST /order accepts an optional drink selection.

```json
{"id":"oat-1","table":0,"quantity":2,"drink":{"product":"LATTE","size":"LARGE","milk":"OAT","takeaway":true}}
```

Dine-in uses tables 1–999. Takeaway uses 0. STANDARD or LARGE adds €0 or €0.50 per drink. LATTE and CAPPUCCINO require DAIRY or OAT (+€0.30 for oat). ESPRESSO and AMERICANO use NONE. Each cup reserves one bean portion and, when needed, one milk portion in the same transaction. Use GET or PUT /inventory/beans, /inventory/OAT and /inventory/DAIRY. Each holds 100 portions and displays a low-stock warning below 30. The original /inventory route still addresses beans.
