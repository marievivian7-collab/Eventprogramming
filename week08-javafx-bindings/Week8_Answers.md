# Week 8: Properties and Bindings in JavaFX (Written Answers)

## How to run
```powershell
mvn clean javafx:run                                                    # Activity 5 – ReactiveFormApp
mvn clean javafx:run -Djavafx.mainClass=com.example.ListenerDemo        # Activity 2 (console only)
mvn clean javafx:run -Djavafx.mainClass=com.example.UnidirectionalDemo  # Activity 3
mvn clean javafx:run -Djavafx.mainClass=com.example.BidirectionalDemo   # Activity 4
```

| Activity | File in `src/main/java/com/example/` |
|---|---|
| 1. Observable properties | `Person.java` |
| 2. ChangeListener vs InvalidationListener | `ListenerDemo.java` |
| 3. Unidirectional binding | `UnidirectionalDemo.java` |
| 4. Bidirectional binding | `BidirectionalDemo.java` |
| 5. Reactive registration form | `ReactiveFormApp.java` |

### Problems in the handbook code that I fixed
1. **ReactiveFormApp did not compile.** `emailField.textProperty().contains("@")` does not exist, because `StringExpression` has no `contains()` method. I replaced it with `Bindings.createBooleanBinding(() -> !emailField.getText().contains("@"), emailField.textProperty())`, which is still a binding, so the button updates automatically.
2. **ListenerDemo never ended.** It shows no window, so the JavaFX runtime keeps running after `start()`. I added `Platform.exit()` at the end.
3. Extras: the counter label turns **red** via a `Bindings.when(...)` binding when the bio is over 150 characters, and the unidirectional demo has a bound character counter.

## Activity 1: Self-Check
**Q1. Why `StringProperty` instead of `String`?** A plain `String` cannot tell anyone when it changes. A `StringProperty` wraps the value and is *observable*: listeners can watch it and other properties can bind to it, so the UI updates automatically.
**Q2. Purpose of `nameProperty()`?** It returns the property object itself (not its value), so other code can attach listeners or bind to it, e.g. `label.textProperty().bind(person.nameProperty())`.

## Activity 2: Output
```
--- Setting name to Alice ---
1. [InvalidationListener] Name was changed!
2. [ChangeListener] Name changed from '' to 'Alice'

--- Setting name to Bob ---
1. [InvalidationListener] Name was changed!
2. [ChangeListener] Name changed from 'Alice' to 'Bob'

--- Setting name to Bob (same value) ---
```
Setting "Bob" a second time fires **neither** listener.

**Q1. InvalidationListener vs ChangeListener?** An `InvalidationListener` only says "the value is no longer valid" (something changed) and receives just the observable. A `ChangeListener` receives the observable plus the **old and new values**. (Invalidation listeners are lazy: if nobody reads the value, later changes may not fire them again.)
**Q2. Setting the same value: do listeners fire?** No. The property compares the new value with the current one and does nothing if they are equal.

## Activity 3: Self-Check
**Q1. "Unidirectional"?** Data flows one way only. Changes to the source (TextField) update the target (Label), but not the reverse.
**Q2. `greetingLabel.setText("New Text")` on a bound label?** It throws `RuntimeException: A bound value cannot be set.` You must call `unbind()` first.

## Activity 4: Self-Check
Dragging the slider updates the text field. Typing `20` and pressing Enter moves the slider to 20.
**Q1. `bind()` vs `bindBidirectional()`?** `bind()` updates only the target when the source changes (and the target becomes read-only). `bindBidirectional()` keeps both in sync whichever one changes.
**Q2. Why `NumberStringConverter`?** The slider's `valueProperty` is a `DoubleProperty` and the text field's is a `StringProperty`. The converter translates number to text and back.

## Activity 5: Self-Check
Test: the button is disabled at first. Enter a name plus `test@test.com` and it is enabled. Remove the `@` and it is disabled. More than 150 bio characters and it is disabled, with the counter in red.
**Q1. Why bind `disableProperty()` instead of an `if` in a KeyListener?** Bindings are declarative and automatic. The rule is written once and JavaFX re-evaluates it whenever any input changes, so it can never get out of sync. There is no repeated checking code and nothing gets missed (pasting, clearing, etc.).
**Q2. What does `.not()` do?** It inverts a boolean binding: "contains @" becomes "does NOT contain @", so the button is disabled when the email lacks an `@`.

## Final Self-Assessment
**LO1: Use JavaFX properties**
- ☑ I can create a model using `StringProperty` and `IntegerProperty`.
- ☑ I understand why properties need standard getters *and* `xxxProperty()` getters.

**LO2: Implement listeners**
- ☑ I know the difference between ChangeListener and InvalidationListener.
- ☑ I can add a listener to a property.

**LO3: Create bindings**
- ☑ I can bind a target to a source using `.bind()`.
- ☑ I can create a bidirectional binding using `.bindBidirectional()`.

**LO4: Build a reactive UI**
- ☑ I can bind a component's disable/visible state to a condition (`isEmpty().or(...)`).
- ☑ I completed the Reactive Registration Form.
