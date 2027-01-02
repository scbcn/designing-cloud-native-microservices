# Four notes for telling a story

| Label | Question | Example |
| --- | --- | --- |
| Event · orange | What already happened? | Table cleared |
| Command · blue | What did someone ask to do? | Clear table |
| Actor · name beside a command | Who made the request? | Waiter |
| Policy · yellow | Under what conditions should we act? | When guests leave, if cups remain, clear the table |

Mark unresolved questions with a large **?**. These are called hot spots. For example, who knows that everyone has left? Keep disagreements visible until someone with the right experience can answer.

Try classifying “Serve drinks” and “Drinks served”. A waiter can refuse the first if the table number is missing. The second records a fact. This distinction helps uncover rules.

## Read the full legend

![EventStorming elements. Orange domain event, blue command, gear for aggregate, yellow policy, green read model, oval external system and pink user interface.](../img/event-storming-legends.png)

**First pass** Read the orange, blue and yellow notes above. A *domain event* is a fact that matters to people in this business. “Cup 1 brewed” matters to the waiter. Write the actor’s name beside the blue request.

[Start the exercise](exercise.md) with those notes. Come back to the remaining symbols after you test delivery.

**Second pass** Ask how the waiter knows when to leave.

| Symbol | What it means | Café example |
| --- | --- | --- |
| Gear · aggregate | Information checked together to enforce a rule | The ticket and its cup marks tell us whether every drink is ready |
| Green · read model | A view of the facts needed for a decision | “Table 7 · 1 of 2 ready” |
| Pink · user interface (UI) | Where someone sees information or acts | The counter screen with a delivery button |
| Oval · external system | Another system the team relies on but does not control | A payment provider would qualify if we added card payments |

Which symbol tells you what the waiter sees? Which one protects the delivery rule if the screen is out of date? [Explore the boundaries](advanced-concepts.md).
