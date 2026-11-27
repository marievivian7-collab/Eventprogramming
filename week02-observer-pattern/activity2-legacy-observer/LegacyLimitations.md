# Limitations of java.util.Observer and java.util.Observable

## Limitation 1: Single Inheritance
Explain: Why is it a problem that Observable is a CLASS, not an INTERFACE?

Your answer: Java allows a class to extend only one superclass. To become observable, `LegacyWeatherData` must `extend Observable`, which uses up its single inheritance slot. If the class already needed to extend something else (e.g. `JPanel` or a `BaseEntity` class), it simply cannot be an `Observable`. You also cannot "compose" it (hold an `Observable` as a field and delegate to it), because the key method `setChanged()` is `protected` and only callable from a subclass. An interface would have avoided both problems.

## Limitation 2: Cannot Change the Notification Order
Explain: In what order are observers notified? Can you control this?

Your answer: The Javadoc says the order is *unspecified*. The default implementation stores observers in a private `Vector` and happens to notify them in reverse order of registration, but you cannot rely on that and cannot change it, because the list is private. If one observer must run before another (e.g. "save to database" before "send email"), the legacy API gives no way to guarantee it.

## Limitation 3: setChanged() is Confusing
Explain: Why must you call setChanged() before notifyObservers()?

Your answer: `notifyObservers()` only notifies anyone if the internal `changed` flag is `true`; afterwards it resets the flag with `clearChanged()`. The idea was to let a subject batch several changes and notify once. In practice it is easy to forget `setChanged()`. When that happens nothing fails and there is no error, but observers silently receive no updates, which is a hard bug to find.

## Limitation 4: Pull Model by Default
Explain: How does the observer get the data? Is this efficient?

Your answer: `notifyObservers()` with no argument passes only the `Observable` itself. Each observer must check `instanceof`, cast it to the concrete class and call getters (`getTemperature()`, `getHumidity()`) to pull the data. This is less efficient (extra calls and casts for every observer), not type-safe (`Object arg`), and couples the observer to the concrete subject class. A push model (`update(temp, humidity, pressure)`) hands the data over directly.

## Limitation 5: Deprecated Since Java 9
Explain: Why did Java deprecate these classes?

Your answer: Because the model is too limited for real programs. It is a class rather than an interface, so it blocks inheritance. Notification order is unspecified. The `setChanged()` step is error-prone. Data is passed as an untyped `Object`. It is not thread-safe in a useful way, it has no richer event information, and it is not extensible. The JDK documentation recommends `java.beans` (`PropertyChangeListener`/`PropertyChangeSupport`) or `java.util.concurrent` / reactive streams (`Flow`) instead. For JavaFX, observable properties do the same job much better.

---

## Self-Check (Step 4)
1. **Why can't you extend another class if you already extend Observable?** Java supports only single inheritance of classes. A class has exactly one direct superclass, and `Observable` takes that place.
2. **Push vs pull model?** In the *push* model the subject sends the changed data as parameters of `update(...)`. In the *pull* model the subject only says "I changed" and each observer calls getters on the subject to fetch what it needs.
3. **Why did Java deprecate these classes?** See Limitation 5: inheritance-based, unspecified order, easy-to-forget `setChanged()`, untyped data, not thread-safe and not extensible.
