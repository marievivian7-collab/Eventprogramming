# Week 7: Event Handling in JavaFX (Written Answers)

## How to run
```powershell
mvn clean javafx:run                                                 # Activity 1 – EventPropagationDemo
mvn clean javafx:run -Djavafx.mainClass=com.example.MouseKeyDemo     # Activity 2
mvn clean javafx:run -Djavafx.mainClass=com.example.DragDropDemo     # Activity 3
mvn clean javafx:run -Djavafx.mainClass=com.example.CustomEventDemo  # Activity 4
```

| Activity | File(s) in `src/main/java/com/example/` |
|---|---|
| 1. Filters vs Handlers | `EventPropagationDemo.java` |
| 2. Mouse & Key events | `MouseKeyDemo.java` |
| 3. Drag and Drop | `DragDropDemo.java` |
| 4. Custom Events | `LoginSuccessEvent.java`, `CustomEventDemo.java` |

**Small additions:**
- EventPropagationDemo has a checkbox that turns `e.consume()` on in the filter, so both behaviours can be seen without editing code.
- MouseKeyDemo re-focuses the pane when it is clicked.
- CustomEventDemo has a second, independent listener (an audit counter) for the same event, proving that the source does not know who listens.

## Activity 1: Filters vs Handlers
Console output for one click:
```
1. [FILTER] Root intercepted the click!
2. [HANDLER] Button was clicked!
3. [HANDLER] Root saw the click bubbling up!
```
With "Consume the click in the FILTER" ticked, only line 1 appears (plus "filter consumed it") and the button handler never runs.

**Q1. Which phase does an Event Filter belong to?** The **capturing phase**: the event travels from the root (Stage → Scene → root) *down* to the target node, and filters run on the way down.
**Q2. What does `e.consume()` do?** It stops the event from propagating any further. Called in a filter, the event never reaches the target or any bubbling handlers.
**Q3. How do you register a bubbling-phase handler?** With `addEventHandler(type, handler)`, or convenience setters such as `setOnMouseClicked()` and `setOnAction()`.

## Activity 2: Mouse and Key Events
**Q1. Which method tracks the mouse while it moves without clicking?** `setOnMouseMoved()`.
**Q2. Why might a KeyEvent not fire?** The node does not have keyboard focus. It must be focus-traversable/focusable and call `requestFocus()`.
**Q3. How do you check which key was pressed?** With `e.getCode()`, e.g. `e.getCode() == KeyCode.UP`.

## Activity 3: Drag and Drop
Result: dragging the orange label over the grey rectangle turns it green. Dropping it changes the label to "Dropped: Drag Me 📦" and disables the source.

**Q1. Which handler starts a drag on the source?** `setOnDragDetected()` (inside it, `startDragAndDrop(TransferMode.MOVE)`).
**Q2. Purpose of `acceptTransferModes(TransferMode.MOVE)` in `setOnDragOver`?** It tells JavaFX that this target is willing to accept the dragged data. Without it the drop is rejected and `setOnDragDropped` never fires.
**Q3. How do you extract the data on drop?** Call `event.getDragboard()`, check `db.hasString()`, then read `db.getString()`.

## Activity 4: Custom Events
Typing "Alice" and clicking Login gives:
```
Custom Event Received! User logged in: Alice
[Audit] login #1 by Alice
```
and the label shows "Welcome back, Alice!".

**Q1. Why use a custom event instead of calling a method directly?** **Loose coupling.** The component that fires the event doesn't know who is listening or how many listeners there are. New reactions (email, audit log, inventory) can be added without changing the source.
**Q2. Which class must a custom event extend?** `javafx.event.Event`.
**Q3. How do you define its type?** With a `public static final EventType<…>` field, e.g. `new EventType<>(Event.ANY, "LOGIN_SUCCESS")`.

## Final Self-Assessment
**LO1: Handle action, key and mouse events**
- ☑ I can use `setOnMouseMoved` to track X/Y coordinates.
- ☑ I can use `setOnKeyPressed` and `KeyCode` to move an object.

**LO2: Differentiate between event filters and handlers**
- ☑ Filters capture events top-down; handlers bubble bottom-up.
- ☑ I know how to use `e.consume()` to stop propagation.

**LO3: Implement drag and drop**
- ☑ I can create a drag source using `setOnDragDetected` and a `Dragboard`.
- ☑ I can create a drop target using `setOnDragOver` and `setOnDragDropped`.

**LO4: Create and fire custom events**
- ☑ I can create a custom `Event` class and `EventType`.
- ☑ I can fire the event with `.fireEvent()` and listen with `.addEventHandler()`.

### Event dispatch chain (summary)
```
            CAPTURING (filters)                 BUBBLING (handlers)
Stage → Scene → VBox(root) → Button      Button → VBox(root) → Scene → Stage
   addEventFilter() runs here ↓            ↑ setOnXxx()/addEventHandler() run here
                       e.consume() anywhere stops the journey
```
