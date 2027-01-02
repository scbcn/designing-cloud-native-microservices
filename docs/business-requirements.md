# The café visit

A customer orders two standard Americanos at the counter for table 7. A barista prepares each cup. A waiter takes the drinks to the table. A friend joins the customer later. They talk, leave and the waiter clears the table.

| Find a café | Enter the café | Order for two | Sit at table 7 |
| --- | --- | --- | --- |
| ![Afternoon](img/coffee-shop-1.png) | ![Café](img/coffee-shop-2.png) | ![Counter](img/coffee-shop-3.png) | ![Seats](img/coffee-shop-4.png) |

| Prepare two drinks | Serve the table | Talk and leave |
| --- | --- | --- |
| ![Preparation](img/coffee-shop-5.png) | ![Delivery](img/coffee-shop-6.png) | ![Discussion](img/coffee-shop-7.png) |

The original AWS workshop credits these photos to Pixabay. Treat them as prompts. Which parts of the story can a picture alone establish?

| Question | EventStorming | Architecture kata and runnable example |
| --- | --- | --- |
| May drinks arrive separately? | Compare both policies | Deliver the whole ticket together |
| What does it cost? | €2.50 per Americano | Quote one to ten identical cups, reserve ingredients on acceptance |
| Who pays when? | Record the uncertainty | Payment and refunds are outside scope |
| Where does the exercise end? | Table cleared | Delivery confirmed |

The [original brief](Coffeeshop-requirements-en.md) has five tables, cash rules and other prices. Use it for extensions. Pick a difference and explain which rule would change before adopting it.

[Model the visit](eventstorming/README.md) · [Design the software](architecture-kata/README.md)
