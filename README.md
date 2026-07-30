# Event Ticket Booking Engine (Java track)

This is the Java/Gradle edition of the Event Ticket Booking Engine hiring challenge.

## Problem Statement

This module manages seat reservations and bookings for an event ticketing platform.

The system supports multiple events, each containing multiple seats. Users can reserve
seats, complete bookings, cancel bookings, and release reserved seats.

The project already contains a core implementation, but it is **intentionally incomplete
and contains several defects**.

**Your task is to identify and fix all issues so that as many tests as possible pass.**

The project contains various kinds of issues, including (but not limited to):

- Logical bugs
- Incorrect business rules
- Missing implementations
- Invalid state transitions
- Race conditions
- Performance issues
- Algorithmic mistakes
- Exception handling bugs

Each test has a different score weight. Your final score is the weighted sum of all
passing tests. Some tests are tagged `baseline` — they already pass on the untouched
starter code and are worth **0 points**; they exist as a sanity check, not as something
you need to "solve."

## Setup

### 1. Install a JDK

You need JDK 17 or newer.

**macOS:**
```bash
brew install openjdk@17
```

**Linux (Debian/Ubuntu):**
```bash
sudo apt-get install openjdk-17-jdk
```

**Windows:** install [Temurin 17](https://adoptium.net/) or use your package manager of
choice.

Verify:
```bash
java -version
```

### 2. Confirm it works

No separate Gradle install needed — this project ships the Gradle wrapper. From the
repository root:

```bash
./gradlew test
```

(Windows: `gradlew.bat test`)

The wrapper downloads the pinned Gradle version on first run. You should see a mix of
passing and failing tests, plus a `weighted score: X/Y` line near the end of the output.
That's your starting point.

## Repository Structure

```
build.gradle
settings.gradle
src/
  main/java/com/manthhan/booking/
    exceptions/
    models/
    repositories/
      DataStore.java
    services/
      EventService.java
      ReservationService.java
      BookingService.java
      PaymentService.java
      paymentmethods/
        PaymentMethod.java
        PaymentResult.java
        CardPayment.java
        UPIPayment.java
        NetBankingPayment.java
    workers/
      ReservationExpiryWorker.java
  test/java/com/manthhan/booking/
    EventServiceTest.java
    ReservationServiceTest.java
    BookingServiceTest.java
    PaymentServiceTest.java
    PaymentMethodsTest.java
    ConcurrencyTest.java
    PerformanceTest.java
    WeightedScoreListener.java
```

## Domain

### Event

`DRAFT` → `PUBLISHED` → `COMPLETED` / `CANCELLED`

### Seat

`AVAILABLE` → `RESERVED` → `BOOKED`

### Reservation

`ACTIVE` → `EXPIRED` / `CANCELLED`. Reservations automatically expire after a configurable
duration.

### Booking

`PENDING` → `CONFIRMED` → `CANCELLED`

## Understanding the Codebase

Read the tests before you read the code — they're the specification. Each `*Test.java`
file describes, in executable form, what the corresponding class is supposed to
guarantee. If a test fails, that's telling you a rule the code isn't honoring yet.

Below is what each piece is *responsible for* — the job of each class, not how to do that
job.

**`models/`** — plain data holders for `Event`, `Seat`, `Reservation`, and `Booking`,
each with a status enum matching the state diagrams above. These are largely complete;
you're unlikely to need to change them.

**`repositories/DataStore.java`** — the in-memory store everything else reads and
writes through. It owns lookups by id. Look at how it's queried elsewhere before
assuming its current approach is the right one at scale.

**`services/EventService.java`** — owns the event lifecycle: creating an event (with
its seats), moving it through `DRAFT → PUBLISHED → CANCELLED`, and answering "does this
event exist / what state is it in." Read `EventServiceTest.java` for what counts as a
valid transition, what counts as invalid input, and what should happen to an event's
seats and reservations when it's cancelled.

**`services/ReservationService.java`** — owns temporary seat holds: creating a
reservation, cancelling one, and expiring reservations whose hold has timed out. Read
`ReservationServiceTest.java` for which seat states a reservation can legally be created
against, what a cancelled/expired reservation should leave behind, and
`ConcurrencyTest.java` for what must hold true when multiple requests hit the same seat
at once.

**`services/BookingService.java`** — turns an active reservation into a confirmed
purchase, and handles cancelling a booking afterward. Read `BookingServiceTest.java` for
which reservations are eligible to be booked, who's allowed to book them, and what a
failed payment or a cancellation should leave behind. `ConcurrencyTest.java` also covers
what must hold true if the same reservation is booked from two places at once.

**`services/PaymentService.java`** — charges and refunds a booking. Read
`PaymentServiceTest.java` for what should happen on a mismatched amount, a missing
booking, or a refund attempted twice.

**`services/paymentmethods/`** — a small strategy-pattern layer: a common
`PaymentMethod` interface with one fully working implementation (`CardPayment`) and two
unimplemented ones (`UPIPayment`, `NetBankingPayment`). Each unimplemented class has a
Javadoc comment stating the exact rule it needs to enforce and the shape of a successful
vs. failed result — `CardPayment` in the same package is your reference for how that
contract should be fulfilled. Read `PaymentMethodsTest.java` to see it exercised.

**`workers/ReservationExpiryWorker.java`** — a background loop that periodically expires
reservations. Think about what could go wrong if this runs at the same moment someone is
booking the reservation it's about to expire.

You are not expected to add new files, introduce new abstractions, or restructure the
service layer. Every fix lives inside the existing methods.

## Candidate Objective

- The project builds successfully.
- Most methods already exist — you are not expected to redesign the architecture.
- Your objective is to make as many tests pass as possible.
- You may modify any production code under `src/main/java`.
- **You must not modify the provided tests under `src/test/java`.**

## Categories of Issues

| Category | Weight |
|---|---|
| Basic correctness | 1 |
| Validation | 2 |
| Business logic | 3 |
| State management | 4 |
| Concurrency | 5 |
| Performance | 5 |

## Running Tests

Run everything:
```bash
./gradlew test
```

Run a single test class:
```bash
./gradlew test --tests ReservationServiceTest
```

Run a single test method:
```bash
./gradlew test --tests ReservationServiceTest.testCancelReservationReleasesSeat
```

Run by category tag:
```bash
./gradlew test -Ptags=concurrency
./gradlew test -Ptags=performance
```

The test run prints a `weighted score: X/Y` line near the end of the output. Gradle
caches results, so if a run reports no tests re-executed, add `--rerun` to force it.

## Submission

1. Create a branch from this repository.
2. Fix as many issues as possible.
3. Ensure all passing tests succeed locally.
4. Push your solution before the deadline.

Your latest successful submission will be considered for evaluation.
