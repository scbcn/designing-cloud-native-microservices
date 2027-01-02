# Printable challenge cards

Use one card per team after they draw their first model. Allow five minutes within the existing challenge slot, then compare how different teams respond to the same change.

## 1 · A missing table

The counter accepted a drink without a table number. Who can resolve it? Show how a takeaway order differs. Mark where you would validate the destination.

---

## 2 · The wrong drink

The waiter spots a latte instead of an Americano. Who authorises a remake? Decide whether to reverse the stock movement. Reveal the [risk board](../img/coffee-shop-risk-v2.png) after the exercise.

---

## 3 · The milk runs low

A supplier offers oat milk. Track its stock separately and notify staff below 30% capacity. What counts as a new alert if three more customers order before replenishment?

---

## 4 · The till times out

Two identical requests arrive with the same ticket ID. Prove that the café reserves stock once. Then change the second request to a different size. Which response should staff see?

---

## 5 · Cash and cancellation

A customer changes their mind after paying. Agree on the last point when a cancellation can release ingredients. Decide how to record a refund separately from a discarded drink.

## Specification by example

Given ten portions and no ticket A, when staff submit A for two Americanos twice, then eight portions remain. When cup 1 is marked twice, only one cup is ready. Delivery must fail until cup 2 is ready. Map each statement to [the tests](../../sources/coffeeshop/kata/src/test/java/bcn/WorkflowTest.java). Pick one card and add a failing example before changing the implementation.
