# Week 4: Making Swing Applications Interactive (Written Answers)

| Activity | Folder | Files |
|---|---|---|
| 1. First Button | `activity1-actionlistener-basics` | `FirstButton.java` |
| 2. Listener Techniques | `activity2-listener-techniques` | `ListenerDemo.java`, `EventSourceDemo.java` |
| 3. Item + Document Listeners | `activity3-item-and-document-listeners` | `ItemListenerDemo.java`, `DocumentListenerDemo.java`, `LiveSearchDemo.java` |
| 4. Counter App (+ keyboard shortcuts) | `activity4-counter-app` | `CounterApp.java` |
| 5. Interactive Registration Form | `activity5-interactive-form` | `RegistrationForm.java` |
| 6. Mouse & Key (bonus) | `activity7-mouse-and-key` | `DrawingApp.java`, `KeyboardMover.java` |

> **Activity 5 note:** the handbook builds the form with NetBeans drag-and-drop. I wrote the same form by hand with `GridBagLayout`, keeping the same variable names (`nameField`, `genderGroup`, `submitButton`…) and the same three handler methods (`submitButtonActionPerformed`, `clearButtonActionPerformed`, `exitButtonActionPerformed`), so it runs with plain `javac`/`java` without NetBeans.

## Activity 1: Self-Check
1. **Event source:** the `JButton clickButton`, which generates the `ActionEvent` when clicked.
2. **Event listener:** the lambda `e -> {...}`, which implements the `ActionListener` interface.
3. **Event handler:** the body of the lambda, i.e. the `JOptionPane.showMessageDialog(...)` code.
4. **Where does `e` come from?** Swing creates the `ActionEvent` when the click happens and passes it to `actionPerformed(e)`. It contains the source, the action command, modifiers and a timestamp.

## Activity 2: Self-Check
Expected console output when each button is clicked:
```
Style 1: Named class listener fired!
Style 2: Anonymous inner class fired!
Style 3: Lambda expression fired!
Style 4: Method reference fired!
```
1. **Best for a simple action?** A lambda expression, because it is concise and readable.
2. **When would you use a named class?** When the same listener is reused by many components, or when the listener needs its own state or fields.
3. **`e.getSource()`** returns a reference to the component that fired the event (the clicked `JButton`).
4. **`e.getActionCommand()`** returns the command `String` for the event. For buttons it is the button's text by default ("Add", "Subtract", "Reset").

## Activity 3: Self-Check
1. **Event fired by a toggled JCheckBox:** an `ItemEvent`, handled by `ItemListener.itemStateChanged()`. (It also fires an `ActionEvent`.)
2. **ItemListener vs ActionListener:** `ItemListener` fires when a component's *selected state* changes (checkbox, radio, combo box). `ActionListener` fires when the user *performs an action* (click, Enter).
3. **Why does DocumentListener need all three methods?** It is not a functional interface. It has three abstract methods (`insertUpdate`, `removeUpdate`, `changedUpdate`), so it cannot be written as a lambda.
4. **When does `insertUpdate` fire?** Whenever text is inserted into the document: typing a character, pasting, or `setText()` with new content.

## Activity 4: Self-Check
1. **Why is `count` an instance variable?** Handlers run later, at different times. A local variable in `createAndShow()` would be out of scope (and lambdas can only capture effectively-final locals), so the state must live in a field that persists between events.
2. **`doClick()`** programmatically clicks the button. It fires the same `ActionListener` as a real mouse click, which is how the ↑ / ↓ / R keyboard shortcuts reuse the button handlers.
3. **Why check `count < MAX_VALUE`?** To enforce the business rule that the counter never goes above 20. At the limit the status shows "Maximum reached!".

## Activity 5: Self-Check
Test cases: empty name gives "Error: Please enter your name". An email without `@` gives the valid-email error. A password shorter than 6 characters gives the password-length error. A complete form shows the summary dialog with all fields and a green status. Clear empties every field. Exit asks for confirmation first.
1. **Why `.trim()`?** It removes leading/trailing spaces so a field containing only spaces does not pass validation.
2. **`getPassword()`** returns a `char[]`, not a `String`, which is more secure because the array can be wiped from memory, while an immutable `String` may linger.
3. **Why `else if` for gender?** Only one radio button in a `ButtonGroup` can be selected, so once the selected one is found there is no need to check the others.

## Activity 6: Self-Check
1. **MouseListener vs MouseMotionListener:** `MouseListener` handles click, press, release, enter and exit. `MouseMotionListener` handles `mouseMoved` and `mouseDragged`.
2. **Why `MouseAdapter`?** `MouseListener` has 5 methods. `MouseAdapter` provides empty implementations so we override only the ones we need.
3. **Why might a KeyListener not fire?** The component does not have keyboard focus. It needs `setFocusable(true)` and `requestFocusInWindow()`.
4. **`e.getKeyCode()`** returns an `int` virtual-key code for the physical key, e.g. `KeyEvent.VK_UP`, `VK_A`, `VK_SPACE`.

---

## Final Self-Assessment
| Outcome | Rating |
|---|---|
| LO1: Implement ActionListener using multiple techniques | 5 |
| LO2: Handle state changes in checkboxes, radio buttons and text fields | 5 |
| LO3: Differentiate between listener interfaces | 5 |
| LO4: Build an interactive Swing application | 5 |

**Three ways to implement an ActionListener:**

1. Named class that `implements ActionListener`
2. Anonymous inner class `new ActionListener() { ... }`
3. Lambda expression `e -> { ... }` (bonus: method reference `Class::method`)

**Which listener handles checkbox state changes?** `ItemListener`
**Which listener handles text field changes?** `DocumentListener` (on `textField.getDocument()`)

**Match the component to the listener**
| Component | Listener |
|---|---|
| JButton | ActionListener |
| JCheckBox | ItemListener (also ActionListener) |
| JTextField | DocumentListener (ActionListener for the Enter key) |
| Mouse hover | MouseListener (`mouseEntered` / `mouseExited`); MouseMotionListener for movement |
| Key press | KeyListener (`keyPressed`), or Key Bindings (InputMap/ActionMap) |

**Did the Interactive Registration Form work?** ☑ Yes
