# Review the design against the café

| Action | Portions | Finished cups | Result |
| --- | --- | --- | --- |
| Quote | 10 | — | €5.00 |
| Submit A, retry A | 8 | — | One ticket, PLACED in the asynchronous path |
| Start, mark 1 twice | 8 | 1 | PREPARING |
| Deliver | 8 | 1 | 409, still PREPARING |
| Mark 2 | 8 | 1 and 2 | READY |
| Deliver twice | 8 | 1 and 2 | DELIVERED |
| Replay start | 8 | 1 and 2 | Still DELIVERED |
| Reuse A with quantity 3 | 8 | 1 and 2 | 409, ID already used |

The counter handles requests. Orders checks ticket identity. Storage reserves ingredients and saves the ticket together. Preparation can start later. The ticket itself checks distinct cups before delivery. This makes a lost response recoverable with the same ID. It also creates a period in which staff can see an order waiting to start.

Compare the [three C4 diagrams](../architecture/c4-model.md) with your drawing. Find the arrow that starts preparation. Which failure disappears if preparation starts immediately? Which work now has to finish before the counter responds?

Keep one decision, its cost and a test. Try the [local example](../hands-on/local-development.md) or return to the [kata](README.md).
