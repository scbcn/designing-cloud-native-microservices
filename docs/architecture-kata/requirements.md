# Turn promises into tests

A **functional requirement** describes what the system must do in a particular situation. Spend 10 minutes writing five “Given …, when …, then …” examples. Include a refusal. Hint — compare zero, two and eleven cups.

A **non-functional requirement** describes how well the system should operate or a constraint on its operation. Spend 10 minutes choosing three qualities. Name a workload, an observable measure and a threshold. Hint — how would you detect a duplicate reservation? What would a slow counter feel like?

<details>
<summary>Compare after writing</summary>

* Given two Americanos, quoting returns €5.00 without changing stock. Zero or eleven must be rejected.
* Given ten portions, submitting the same two-cup ticket twice leaves eight.
* Given only cup 1, attempting delivery returns a conflict. After cup 2, the waiter can deliver.
* Given one finished cup, tapping it again leaves one distinct cup ready.
* Given a delivered ticket, confirming delivery again leaves the ticket delivered.
* Recovery target for practice — after a 30-second interruption, all ten accepted tickets are visible within one minute of reconnection.
* Reliability target for practice — on 100 sequential retries of the same ticket, zero extra portions are consumed.
* Performance target for practice — with five staff making 100 quotes each, at least 95% finish within two seconds. Record times at the client. This target has not been benchmarked.

</details>

**Self-check** Can someone disprove each sentence by observing a result? Replace “fast” or “reliable” with a check. [Assign responsibilities](components.md).
