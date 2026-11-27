# Week 2: The Observer Pattern (Written Answers)

## Activity 1: Weather Station (Self-Check)
1. **Role of the Subject interface?** It defines the contract every publisher must offer: `registerObserver`, `removeObserver` and `notifyObservers`. Code that registers observers depends only on this interface, not on `WeatherData` specifically.
2. **notifyObservers() with no observers registered?** Nothing happens. The `for` loop runs zero times; there is no error and no output.
3. **registerObserver() vs removeObserver()?** `registerObserver` adds an observer to the list so it will receive future updates. `removeObserver` takes it off the list so it stops receiving them. In the run, ForecastDisplay stopped printing after it was removed.
4. **Why is the observers list an instance variable?** Each subject object needs its own list that persists between method calls. Registration happens once, but notification happens later, every time `setMeasurements` is called. A local variable would vanish after the method returned.

Program output (from `java WeatherStationMain`):
```
[WeatherData] Observer registered: CurrentConditionsDisplay
[WeatherData] Observer registered: StatisticsDisplay
[WeatherData] Observer registered: ForecastDisplay

[WeatherData] New measurements received!
  [Current] Temp: 25.0°C, Humidity: 65.0%
  [Statistics] Max: 25.0°C, Min: 25.0°C
  [Forecast] More of the same.

[WeatherData] New measurements received!
  [Current] Temp: 28.0°C, Humidity: 70.0%
  [Statistics] Max: 28.0°C, Min: 25.0°C
  [Forecast] Cooler, rainy weather coming.

[WeatherData] New measurements received!
  [Current] Temp: 22.0°C, Humidity: 60.0%
  [Statistics] Max: 28.0°C, Min: 22.0°C
  [Forecast] Improving weather on the way!

--- Removing ForecastDisplay ---
[WeatherData] Observer removed: ForecastDisplay

[WeatherData] New measurements received!
  [Current] Temp: 20.0°C, Humidity: 55.0%
  [Statistics] Max: 28.0°C, Min: 20.0°C
```

> Small improvement: in `StatisticsDisplay` I initialised `maxTemp` with `-Float.MAX_VALUE` instead of `Float.MIN_VALUE`. `Float.MIN_VALUE` is the smallest *positive* float (≈1.4e-45), so a day where every reading is below 0 °C would wrongly report a max near 0.

## Activity 2: Legacy Observer
See `activity2-legacy-observer/LegacyLimitations.md` (all 5 limitations + self-check answers).

## Activity 3: Refactoring (Coupling Problem, Step 2)
1. **Add a third display: must we modify DataModel?** Yes. In the tightly-coupled version, `DataModel.setValue()` hard-codes `new LabelDisplay()` and `new BarChartDisplay()`, so every new display means editing and recompiling the model.
2. **What if LabelDisplay is deleted or renamed?** `DataModel` no longer compiles, because the model depends directly on the display class.
3. **Can we easily test DataModel in isolation?** No. Calling `setValue()` always runs the real display code, and there is no way to substitute a fake or test observer.

### Comparison
| Aspect | Tightly Coupled | Observer Pattern |
|---|---|---|
| Adding a new display | Modify DataModel | Just register a new observer (I added `TextLogger` with zero changes to DataModel) |
| Testing DataModel in isolation | Hard. It needs the display classes. | Easy. Register a test observer or none. |
| Removing a display | Modify DataModel | Just don't register it |
| Who knows about whom | Model knows every display | Model knows only the `DataObserver` interface |
| A display creates a new object each time | Yes (`new LabelDisplay()` per call, so state is lost) | No. The same observer instance receives every update. |

Output of `java RefactoredMain`:
```
Label shows: 10
Bar chart height: 10
LOG: value changed to 10
Label shows: 20
Bar chart height: 20
LOG: value changed to 20
Label shows: 30
Bar chart height: 30
LOG: value changed to 30
```

## Activity 4: Comparison
See `activity4-comparison/Comparison.md`.

---

## Activity 5: Final Self-Assessment

**LO1: Design and implement the Observer pattern**

1. UML diagram:
```
 +------------------------+          observers        +-------------------+
 | <<interface>> Subject  |<>------------------------>| <<interface>>     |
 | +registerObserver(o)   |        0..*               |   Observer        |
 | +removeObserver(o)     |                           | +update(...)      |
 | +notifyObservers()     |                           +-------------------+
 +------------------------+                                   ^
            ^ implements                                      | implements
 +------------------------+                     +-------------+-------------+
 | ConcreteSubject        |   notifies --->     | ConcreteObserverA         |
 | (WeatherData)          |                     | (CurrentConditionsDisplay)|
 | -observers: List       |                     +---------------------------+
 | -state                 |                     | ConcreteObserverB ...     |
 | +setMeasurements()     |                     +---------------------------+
 +------------------------+
```

2. Subject interface from memory:
```java
public interface Subject {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}
```

3. **Why does the Subject need a list of observers?** It must remember *who* to notify. There can be any number of observers, added and removed at runtime, and the list lets `notifyObservers()` loop over all of them.

**LO2: Evaluate legacy java.util.Observer**

4. Three problems: (a) `Observable` is a class, so it uses up single inheritance; (b) you must remember `setChanged()` or nothing is sent; (c) data is passed as an untyped `Object` and observers must pull and cast it. Notification order is also unspecified.

5. **Why deprecated?** The model is too limited, error-prone and not thread-safe. Better alternatives exist (`java.beans`, `java.util.concurrent.Flow`, JavaFX properties).

6. **Pull model:** the observer only receives "something changed" and must call getters on the subject to fetch the data. It is harder because the observer needs a reference to the concrete subject, must cast it, and makes extra calls.

**LO3: Create a custom event notification system**

7. `add/registerObserver`, `removeObserver` and `notifyObservers`.

8. It loops through its list and calls each observer's `update(...)` / `onDataChanged(...)` method, passing the new data.

9. **Preventing memory leaks:** always call `removeObserver()` when an observer is no longer needed (e.g. a window is closed). Otherwise the subject's list keeps it alive forever. Weak references are another option.

**LO4: Compare different mechanisms**

10. Custom Observer interfaces, `java.util.Observer/Observable`, `java.beans.PropertyChangeListener`, JavaFX Properties/Bindings.

11. JavaFX Properties and Bindings.

12. `java.util.Observer` / `Observable`.

**Score:** 12/12 (Excellent)

---

## One-Page Summary: The Observer Pattern in My Own Words
The Observer pattern is a way of letting one object (the **subject**) tell many other objects (the **observers**) that something has changed, without the subject knowing what those objects are. The subject keeps a list of observers. Observers subscribe with `register` and unsubscribe with `remove`. Whenever the subject's state changes, it loops through the list and calls each observer's `update` method.

Because the subject only knows the `Observer` *interface*, I can add, remove or replace observers without touching the subject's code. This is **loose coupling**. In Activity 3 I proved it: the tightly-coupled `DataModel` had to be edited every time a display was added, but after the refactor I added a `TextLogger` with zero changes to the model.

There are two ways to send data. In the **push** model the subject sends the new values as parameters. In the **pull** model the subject just says "I changed" and the observers ask for what they need. Java's old `java.util.Observable` used pull, and it was deprecated in Java 9 because it is a class rather than an interface, needs an easy-to-forget `setChanged()` call, and passes untyped data. Today I would write my own Observer interfaces in plain Java, use `PropertyChangeListener` only when maintaining JavaBeans/Swing code, and use JavaFX properties and bindings in JavaFX apps.

## Final Reflection
The Observer pattern is a design pattern where a subject keeps a list of observers and notifies them automatically whenever its state changes. It is important because it decouples the part of a program that *produces* changes from the parts that *react* to them, so each can change independently. It is the foundation of event-driven programming. A Swing `JButton` is a subject, an `ActionListener` is an observer, `addActionListener` is `registerObserver`, and clicking the button is `notifyObservers`. Every GUI toolkit, message bus and reactive framework is built on this idea. For my own projects I would choose JavaFX properties and bindings for user interfaces, because they implement the pattern for me with less code and stay in sync automatically. For non-UI logic I would write a small custom Observer interface so the data passed to observers is fully typed.
