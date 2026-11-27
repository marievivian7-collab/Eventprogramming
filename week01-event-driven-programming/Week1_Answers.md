# Week 1: Event-Driven Programming (Written Answers)

---

## Activity 1: "Spot the Components" (EDP Scavenger Hunt)

### Completed Table (10 systems)

| System | Event Source | Event | Listener | Handler / Action |
|---|---|---|---|---|
| ATM Machine | Keypad button | Button pressed | ATM software | Verify PIN |
| ATM Machine | Card slot | Card inserted | Card reader | Read card data |
| ATM Machine | Cash dispenser | Cash taken | Sensor | End transaction |
| Microwave Oven | Start button | Start pressed | Control board | Turn on magnetron, start countdown |
| Microwave Oven | Door switch | Door opened | Safety interlock | Stop heating, pause timer, turn light on |
| Microwave Oven | Internal timer | Timer reaches 0 | Control board | Stop heating, beep three times |
| Traffic Light | Phase timer | Timer expired | Traffic controller | Change light from green to amber to red |
| Traffic Light | Pedestrian push button | Button pressed | Controller | Queue a pedestrian "walk" phase |
| Traffic Light | Road loop sensor | Vehicle detected | Controller | Extend green time for that lane |
| Video Game | Controller / keyboard | Jump button pressed | Input manager | Make character jump, play sound |
| Video Game | Game engine | Collision detected | Physics system | Reduce health / collect coin |
| Elevator | Hall call button | Up/Down pressed | Elevator controller | Add floor to request queue, light button |
| Elevator | Floor sensor | Arrived at floor | Controller | Stop car, open doors, ding |
| Elevator | Door edge sensor | Obstruction detected | Door controller | Re-open the doors |
| **Smartphone touchscreen** | Screen | Tap / swipe | Android/iOS gesture detector | Open app, scroll list |
| **Online shopping website** | "Add to Cart" button | Click | JavaScript click listener | Add item, update cart badge |
| **Security alarm system** | Motion sensor | Motion detected while armed | Alarm panel | Sound siren, notify owner by SMS |
| **Self-checkout (supermarket)** | Barcode scanner | Item scanned | POS software | Look up price, add to receipt, show total |

### Step 4: Self-Check

1. **Difference between an event source and an event listener?**
   The *event source* is the object where the event happens and which creates the event (e.g. a button, a sensor). The *event listener* is the object that has registered interest in that source and is notified when the event occurs; its handler method contains the response. The source does not need to know what the listener will do.

2. **Can one event source have multiple listeners?** Yes. Example: when a card payment is approved at a supermarket, the same "payment approved" event is heard by the receipt printer, the inventory system and the loyalty-points system. In Swing, one `JButton` can have several `ActionListener`s added with `addActionListener()`.

3. **Can one listener handle events from multiple sources?** Yes. Example: the elevator controller listens to every hall-call button on every floor. In Swing, a single `ActionListener` can be added to several buttons and use `e.getSource()` to tell them apart (as in the calculator's number buttons).

---

## Activity 2: "Build the Event Loop" (Physical Simulation)

### Round 1 handlers I named
| Card | Handler | Action |
|---|---|---|
| Button A Clicked | Button A's ActionListener | Display "Button A clicked" |
| Button B Clicked | Button B's ActionListener | Display "Button B clicked" |
| Text Field Updated: 'Hello' | DocumentListener | Update preview label to "Hello" |
| Timer Fired | Timer's ActionListener | Refresh the clock |
| Window Resized | ComponentListener | Re-layout components |
| Checkbox Selected | ItemListener | Enable the related option |
| Menu Item Clicked | Menu item's ActionListener | Open the dialog |
| Key Pressed: 'A' | KeyListener | Insert "A" / trigger shortcut |
| Mouse Moved | MouseMotionListener | Update cursor coordinates |
| Button A Clicked | Button A's ActionListener | Display "Button A clicked" again |

### Round 3 questions
1. **What happened to the other events while I was "stuck" on the slow handler?** They just waited in the queue. Nothing was lost, but none of them could be processed until I finished the slow card.
2. **What would a user see in a real application?** A frozen window: buttons don't react, the window can't be moved or repainted, and Windows may show "(Not Responding)". All the clicks they made would then happen at once when the handler finishes.
3. **How could this be fixed?** Move the slow work out of the handler onto a background (worker) thread, so the event loop goes straight back to the queue. When the work finishes, post a small event back to the UI thread (`SwingUtilities.invokeLater`) to show the result.

### Reflection
The event queue is a first-in, first-out waiting line where every event (clicks, key presses, timer ticks, repaint requests) is placed as soon as it happens. The event loop is a single thread that runs forever: it takes the next event off the queue, finds the handler registered for it, runs that handler, and then goes back for the next event. Because there is only one loop, events are processed one at a time and in order. If one handler takes a long time, the loop is "blocked" and every other event, including the ones that repaint the window, has to wait. To the user the program appears frozen even though it is still working. That is why the event loop should never be blocked: handlers must be short, and long tasks belong on background threads.

---

## Activity 3: "Procedural vs. Event-Driven" (Side-by-Side Coding)

Code: `Week1_EDP/procedural/ProceduralCalculator.java` and `Week1_EDP/eventdriven/EventDrivenCalculator.java`

### Procedural Calculator questions
1. **Exact order of steps:** print title, then read first number, then read operator, then read second number, then calculate with `switch`, then print the result, then close the scanner and exit.
2. **Wrong input at step 2:** an operator like `x` is accepted by `scanner.next()`, then the program asks for the second number anyway and finally prints "Invalid operator" and exits. (Typing letters where a *number* is expected throws an `InputMismatchException` and crashes.)
3. **Calculate again without restarting?** No. The program runs once from top to bottom and ends.
4. **Who controls the flow?** The program. The user can only answer the questions in the order the program asks them.

### Event-Driven Calculator questions
1. **Click buttons in any order?** Yes. Any button can be clicked at any time; each click simply fires its handler.
2. **What if the user makes a mistake?** They press **C** to clear and continue. Dividing by zero shows "Error" in the display instead of crashing.
3. **Calculate again without restarting?** Yes. The window stays open and the user can keep calculating as long as they like.
4. **Who controls the flow?** The user. The program waits for events and reacts to them.
5. **How many event handlers?** Four handler *types* (number, operator, equals, clear). Because one lambda is registered per button, there are **16 registered listeners** in total (10 number + 4 operator + 1 equals + 1 clear).

### Comparison Table
| Aspect | Procedural | Event-Driven |
|---|---|---|
| Who controls the flow? | The program (fixed sequence) | The user (events trigger handlers) |
| Can user make mistakes and recover easily? | No. A wrong entry ends or crashes the run. | Yes. Press C, or the handler shows "Error" and the app keeps running. |
| Can user interact in any order? | No. Strictly number, then operator, then number. | Yes. Any button at any time. |
| How many possible execution paths? | One straight path (plus a few error exits) | Many. Each sequence of clicks is a different path. |
| Code organization | One long `main` method, top to bottom | Small handler methods, one per kind of event, plus shared state fields |
| User experience | Text prompts; must restart for every calculation | Familiar calculator GUI, continuous use, immediate feedback |

### Reflection
The main difference is who is in charge. In the procedural calculator the program decides the order of every step and the user just answers prompts; in the event-driven calculator the program sets up its buttons and then waits, reacting to whatever the user clicks. Because of this the event-driven version is more forgiving: mistakes can be cleared, and calculations can be repeated without restarting. For interactive applications I prefer the event-driven approach, because it matches how people actually use software, clicking things in whatever order makes sense to them. Event-driven programming is better for GUIs because a window has many controls that can be used at any moment. Writing a separate small handler for each one is far simpler than writing one giant loop that tries to predict every possible order of input.

---

## Activity 4: "Debug the Event Handler"
See `BugFixChallenge/` for the four fixed Java files and `BugFixChallenge/BugFixes.md` for the documentation.

## Activity 5: "Design Your Own Event-Driven System"
See `Activity5_SystemDesign/SystemDesign.md` (Restaurant Order System) and `Activity5_SystemDesign/RestaurantOrderPrototype.java`.

The prototype meets the requirements: 8 interactive buttons, 6 different handlers (ItemAdded, OrderPlaced, OrderReady, PaymentReceived, NewOrder plus the logger), a status bar, total label and event log for system state, and it starts on the EDT with `SwingUtilities.invokeLater()`.

---

## Activity 6: Final Self-Assessment

**Learning Outcome 1: Define EDP Components**
1. **Event:** an object describing something that happened. Examples: a button click (`ActionEvent`), a key press (`KeyEvent`).
2. **Event source:** the component that generates the event. Examples: a `JButton`, a `Timer`.
3. **Event listener:** an object registered with a source to be notified of events. Examples: an `ActionListener` on a button, a `MouseListener` on a panel.
4. **Event handler:** the method containing the code that responds. Examples: `actionPerformed(ActionEvent e)`, `mouseClicked(MouseEvent e)`.
5. **Diagram:**
```
 [Event Source] --creates--> [Event object] --delivered to--> [Listener] --calls--> [Handler method]
   (JButton)                   (ActionEvent)                 (ActionListener)       (actionPerformed)
        ^                                                          |
        +------------------ addActionListener(listener) -----------+   (registration)
```

**Learning Outcome 2: Compare Paradigms**

6. Procedural code runs a fixed sequence of steps decided by the programmer. Event-driven code registers handlers and then waits, running whichever handler matches the event that happens.

7. The main advantage for GUIs is that the user can interact with any control in any order and the application stays responsive and recoverable.

8. I would choose procedural programming for batch jobs with no user interaction, e.g. a script that reads a CSV file, calculates totals and writes a report, or a simple command-line tool.

**Learning Outcome 3: Event Loop and Queue**

9. The event loop is a continuously running loop (on one thread) that takes the next event from the queue and dispatches it to the right handler, then repeats.

10. The event queue is a FIFO list of pending events. Sources add events at the back, and the loop removes them from the front one at a time.

11. While the loop is blocked, no other event can be processed, not even repaints. The application freezes and appears "Not Responding".

12. The EDT (Event Dispatch Thread, shown as `AWT-EventQueue-0`) is the single thread on which Swing runs its event loop. All GUI creation and updates must happen on it.

**Learning Outcome 4: Real-World Examples**

13. ATM, elevator, traffic lights, smartphone touchscreen, online shopping cart (also: microwave, alarm system, self-checkout).

14. Home security alarm. Source: motion sensor. Event: "motion detected". Listener: alarm control panel. Handler: if armed, sound the siren and send an SMS to the owner.

15. Modern applications are interactive and connected: they must respond to users, network messages, timers and sensors that arrive unpredictably. The event-driven model handles unpredictable input naturally while keeping the UI responsive.

**Score:** 15/15 (Excellent)

---

## Week 1 One-Page Summary

**Key definitions**
- *Event*: something that happened, represented as an object (`ActionEvent`, `KeyEvent`, `MouseEvent`).
- *Event source*: the component that fires the event (`JButton`, `JTextField`, `Timer`).
- *Listener*: the object registered to hear the event (`ActionListener`, `ItemListener`).
- *Handler*: the method that runs in response (`actionPerformed`).
- *Event queue*: FIFO line of waiting events.
- *Event loop / EDT*: the single thread that takes events from the queue and runs their handlers.

**Important diagram**
```
User Action -> Event Source -> Event Object -> Event Queue -> Event Loop (EDT) -> Handler -> GUI Update
```

**Paradigms**: procedural = program controls flow; event-driven = user/environment controls flow; functional = computation as pure functions (often used *inside* handlers, e.g. lambdas).

**Two golden rules of Swing**
1. Create and update GUI components only on the EDT (`SwingUtilities.invokeLater`).
2. Never run long tasks on the EDT. Use a background thread, then post the result back with `invokeLater`.

**Code example I found most helpful** (Bug 1 fix):
```java
button.addActionListener(e -> {
    status.setText("Working...");
    new Thread(() -> {
        doSlowWork();                                  // background thread
        SwingUtilities.invokeLater(() -> status.setText("Done!"));  // back on EDT
    }).start();
});
```

**Common bugs**: blocking the EDT, forgetting to register a listener, updating the GUI from the wrong thread, keeping references to removed components (memory leak).

**Questions I still have**
- When should I use `SwingWorker` instead of a plain `Thread`?
- How do large applications organise hundreds of listeners without the code becoming messy? (Week 2's Observer pattern should help.)
