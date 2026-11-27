# Bug Fix Documentation

## Bug 1: Blocking the EDT
- **Symptom:** UI freezes when the Process button is clicked. The window cannot be moved, resized or clicked for 5 seconds.
- **Cause:** `Thread.sleep(5000)` (the long operation) runs inside the ActionListener, i.e. on the Event Dispatch Thread.
- **Fix:** Run the operation in a background thread and update the UI on the EDT.
- **Code Change:** Wrapped the sleep in `new Thread(() -> { ... }).start()`. The final `statusLabel.setText("Done!")` is now inside `SwingUtilities.invokeLater(...)`. I also show "Processing..." straight away and disable the button while the work runs, so the user gets feedback and cannot start it twice.

## Bug 2: Missing Listener
- **Symptom:** Clicking "Increment" does nothing; the count stays at 0.
- **Cause:** No ActionListener was registered on the button, so the click event had no handler.
- **Fix:** Added an ActionListener to the increment button.
- **Code Change:** `incrementButton.addActionListener(e -> { count++; countLabel.setText("Count: " + count); });`

## Bug 3: Wrong Thread
- **Symptom:** Erratic behaviour and potential crashes. The label may flicker, skip updates or show half-painted text, because Swing is not thread-safe.
- **Cause:** `timeLabel.setText(...)` was called from the background clock thread instead of the EDT.
- **Fix:** Used `SwingUtilities.invokeLater()` for the GUI update.
- **Code Change:** The time string is built in the background thread, then `SwingUtilities.invokeLater(() -> timeLabel.setText(now))` hands it to the EDT. I also made `running` `volatile`, blocked a second clock from starting, and marked the thread as a daemon so the program exits when the window closes.

## Bug 4: Memory Leak
- **Symptom:** Memory usage grows over time. Removed buttons are still held in memory, and new buttons keep counting up from the old number.
- **Cause:** "Remove All" removed the buttons from the panel but the `createdButtons` list still held references to them, so they could never be garbage-collected.
- **Fix:** Clear the list when removing the buttons.
- **Code Change:** Added `createdButtons.clear();` inside the Remove All handler (plus a console print that confirms the list size is 0).
