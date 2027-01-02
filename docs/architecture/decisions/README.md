# Design decisions visible in the code

These explanations are inferred from the implementation. Use them to review your own sketch.

| Pressure | Decision and evidence | Cost or limitation |
| --- | --- | --- |
| A response can get lost | [Orders](../../../sources/coffeeshop/kata/src/main/java/bcn/Orders.java) recognises an identical request by ID and rejects changed details | Clients must keep the original ID |
| The last portion can sell twice | [DynamoStore](../../../sources/coffeeshop/kata/src/main/java/bcn/DynamoStore.java) saves the ticket and reserves ingredients transactionally | Conflicting writes can require a refresh and retry |
| A cup can be marked twice | [Ticket](../../../sources/coffeeshop/kata/src/main/java/bcn/Ticket.java) tracks distinct numbered cups | Staff must distinguish cup 1 from cup 2 |
| Preparation may start later | [The pipe and rule](../../../terraform/events.tf) react to stored orders | A stalled route needs monitoring and recovery |
| Learners need a fast first run | [The local server](../../../sources/coffeeshop/kata/src/main/java/bcn/Cafe.java) defaults to memory | Restart loses state and bypasses the stream |

Pick a decision and write down what would break if you reversed it. [Architecture overview](../README.md)
