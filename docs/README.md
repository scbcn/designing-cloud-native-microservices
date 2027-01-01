# Café facilitator pack

Use one card per team after they draw their first model. Allow five minutes within the existing challenge slot, then compare how different teams respond to the same change.

## Warm-up

On your own, write down three things that happened between waking up and arriving here. Use past tense and one orange note per fact. Put them in order. Ask someone else to retell your morning, then reveal [a sample timeline](img/timelineformorning.png). Compare the [original legend](img/event-storming-legends.png) with our orange events, blue commands and lilac rules.

## The shared story

| Find a café | Meet a friend | Order for two | Sit at table 7 |
| --- | --- | --- | --- |
| ![Afternoon](img/coffee-shop-1.png) | ![Café](img/coffee-shop-2.png) | ![Counter](img/coffee-shop-3.png) | ![Seats](img/coffee-shop-4.png) |

| Prepare two drinks | Deliver together | Talk and leave |
| --- | --- | --- |
| ![Preparation](img/coffee-shop-5.png) | ![Delivery](img/coffee-shop-6.png) | ![Discussion](img/coffee-shop-7.png) |

The seven photos come from the original AWS workshop, credited there to Pixabay. Read the [original business brief](Coffeeshop-requirements-en.md) as a backlog. Its five tables, cash rules, prices and sizes differ from the Barcelona exercise. For the shared run use table 7 and two standard Americanos at €2.50 each.

## Printable challenge cards

### 1 · A missing table

The counter accepted a drink without a table number. Who can resolve it? Show how a takeaway order differs. Mark where you would validate the destination.

---

### 2 · The wrong drink

The waiter spots a latte instead of an Americano. Who authorises a remake? Decide whether to reverse the stock movement. Reveal the [risk board](img/coffee-shop-risk-v2.png) after the exercise.

---

### 3 · The milk runs low

A supplier offers oat milk. Track its stock separately and notify staff below 30% capacity. What counts as a new alert if three more customers order before replenishment?

---

### 4 · The till times out

Two identical requests arrive with the same ticket ID. Prove that the café reserves stock once. Then change the second request to a different size. Which response should staff see?

---

### 5 · Cash and cancellation

A customer changes their mind after paying. Agree on the last point when a cancellation can release ingredients. Decide how to record a refund separately from a discarded drink.

## Specification by example

Given ten portions and no ticket A, when staff submit A for two Americanos twice, then eight portions remain. When cup 1 is marked twice, only one cup is ready. Delivery must fail until cup 2 is ready. Map each statement to [the tests](../sources/coffeeshop/kata/src/test/java/bcn/WorkflowTest.java). Pick one card and add a failing example before changing the implementation.
