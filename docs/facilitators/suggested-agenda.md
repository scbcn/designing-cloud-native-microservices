# Two independent two-hour agendas

## Introduction to EventStorming

[Facilitator pack](README.md)

Runroom, Barcelona · 13 January 2027 · 18:30–20:30 CET

Provide a paper roll, markers, orange, blue and yellow notes for each team of 4–6. Everyone models the same visit. A customer orders two Americanos, a barista prepares them, a waiter delivers them to table 7, a friend joins the customer and the table is cleared after they leave. Leave payment timing open.

| Minutes | Activity |
| --- | --- |
| 0–6 | Welcome, community and agenda |
| 6–15 | Discover why people disagree about “ready”, how EventStorming works and where it came from |
| 15–25 | Form teams and agree on the scope of the [café visit](../business-requirements.md) |
| 25–55 | [Explore](../eventstorming/exercise.md) individually for 15 minutes, then build one timeline per team for 15 minutes |
| 55–85 | Explain requests and actors, then policies, in two 15-minute passes. Use the [note guide](../eventstorming/concepts.md) as needed |
| 85–100 | Test one-cup delivery for 10 minutes. Spend five minutes on another test or [optional boundaries](../eventstorming/advanced-concepts.md) |
| 100–120 | Compare boards for 15 minutes, then record a decision and a question in five minutes |

No laptop or AWS account required. Avoid showing the code before teams compare their models.

## 2 · Architecture kata

[Open the kata](https://softwarecrafters.barcelona/designing-cloud-native-microservices/kata.html). No prior session required. A customer orders two Americanos for table 7. The waiter must deliver both together. Teams design the journey from quote to delivery. The runnable example reserves stock, tracks individual cups and blocks partial delivery.

| Minutes | Activity |
| --- | --- |
| 0–6 | Meet the community |
| 6–11 | Define the kata and agree on the output |
| 11–20 | Read the challenge and name the first and last interactions |
| 20–30 | Write five functional requirements |
| 30–40 | Choose three measurable quality targets |
| 40–50 | Group responsibilities into components |
| 50–75 | Draw for 15 minutes, then exchange sketches and report decisions for 10 |
| 75–105 | Predict outcomes and compare with one implementation shown by the presenter |
| 105–120 | Compare three C4 views and record one trade-off and an untested target |

Use the [presenter runbook](kata-demo.md) for the showcase. Use Space for every slide, left/right for chapters and up/down for details. The six community slides are shared with EventStorming. The final chapter uses the Reveal.js Mermaid plugin to render C4 from the diagram text in [kata.html](../../slides/kata.html).

