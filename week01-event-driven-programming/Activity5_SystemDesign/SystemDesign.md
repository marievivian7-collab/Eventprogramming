# Event-Driven System Design

## System Name: Restaurant Order System

Manages customer orders from the waiter's terminal, sends them to the kitchen, tracks when food is ready and handles payment.

---

## Part 1: Event Sources
List all components that can generate events:
1. **Waiter terminal (menu buttons)**: generates *Item Added*, *Item Removed* and *Order Placed* events
2. **Kitchen display**: generates *Order Started* and *Order Ready* events
3. **Payment terminal / card reader**: generates *Payment Received* and *Payment Declined* events
4. **Table sensor / host stand**: generates *Table Seated* and *Table Cleared* events
5. **System timer**: generates *Order Overdue* events (an order waiting more than 20 minutes)

---

## Part 2: Events
List all possible events in the system:

| Event Name | Source | Description |
|---|---|---|
| ItemAdded | Waiter terminal | Waiter taps a menu item button |
| OrderPlaced | Waiter terminal | Waiter presses "Send to Kitchen" |
| OrderReady | Kitchen display | Chef presses "Ready" on the order ticket |
| PaymentReceived | Payment terminal | Card or M-Pesa payment is approved |
| OrderOverdue | System timer | Timer fires and an order has waited past its limit |
| TableCleared | Host stand | Host marks the table as free |

---

## Part 3: Event Handlers
For each event, describe what should happen:

| Event | Handler Action |
|---|---|
| ItemAdded | Add the item to the current order, recalculate the bill total, update the order list on screen |
| OrderPlaced | Lock the order, push it onto the kitchen queue, show "Sent to kitchen" on the waiter screen |
| OrderReady | Notify the waiter (sound + highlight), change order status to READY |
| PaymentReceived | Mark the order PAID, print the receipt, enable "Clear Table" |
| OrderOverdue | Highlight the order in red on the kitchen display and alert the manager |
| TableCleared | Reset the table's order, mark the table AVAILABLE on the floor plan |

---

## Part 4: Event Flow Diagram

```
 Waiter taps "Send to Kitchen"
            |
            v
 [Event Source: JButton] --> ActionEvent object --> [AWT Event Queue]
                                                          |
                                                          v
                                             [Event Loop / EDT picks it up]
                                                          |
                                                          v
                                   [Handler: placeOrder()] -- updates model
                                                          |
                   +--------------------------------------+---------------------+
                   v                                      v                     v
        Kitchen queue updated                Order status label         Event log appended
        (kitchen display listens)            "SENT TO KITCHEN"          "[time] Order #3 placed"
```

General flow: User Action -> Event Source -> Event Object -> Event Queue -> Event Loop -> Handler -> GUI Update

---

## Part 5: Potential Issues
What could go wrong with this system?
1. **Slow payment processing freezes the waiter screen.** *Prevention:* run the card authorisation in a background thread (SwingWorker / new Thread) and update the UI with `SwingUtilities.invokeLater()`.
2. **Duplicate orders from double-clicking "Send to Kitchen".** *Prevention:* disable the button as soon as it is clicked and re-enable it only when the order is cleared.
3. **Kitchen misses an order because a listener was never registered or got removed.** *Prevention:* register listeners in one place at start-up, log every event, and have the timer raise *OrderOverdue* as a safety net.
