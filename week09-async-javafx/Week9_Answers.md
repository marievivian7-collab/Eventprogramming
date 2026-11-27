# Week 9: Asynchronous Programming in JavaFX (Written Answers)

## How to run
```powershell
mvn clean javafx:run                                               # Activity 1 – FreezeDemo
mvn clean javafx:run -Djavafx.mainClass=com.example.TaskDemo       # Activity 2
mvn clean javafx:run -Djavafx.mainClass=com.example.ProgressDemo   # Activity 3
mvn clean javafx:run -Djavafx.mainClass=com.example.ServiceDemo    # Activity 4
```

### Problems in the handbook code that I fixed
1. **`startButton.setEnabled(false)` does not compile in JavaFX.** `setEnabled` is Swing. JavaFX nodes use `setDisable(true/false)`. This appears in TaskDemo and ProgressDemo.
2. **`Platform.runLater()` inside `setOnSucceeded` is unnecessary.** The handbook says `setOnSucceeded` runs on the background thread, but in JavaFX the `onSucceeded`/`onFailed`/`onCancelled` handlers are always called **on the JavaFX Application Thread**, so the UI can be updated directly. I print the thread names to prove it. `Platform.runLater()` is needed only when updating the UI from *inside* `call()` or from your own thread.
3. Added `setOnFailed` handlers so errors are shown instead of silently ignored, and made the worker threads daemon threads so closing the window always ends the program.

## Activity 1: The Freeze (LO1)
**Observed:** after clicking, the window could not be moved or resized for 5 seconds. The label never visibly showed "Processing...", because the repaint is also blocked. It then jumped to "Done!".
**Q1. Why did the window freeze?** `Thread.sleep(5000)` ran on the **JavaFX Application Thread**. While that thread sleeps it cannot process any other event: no repainting, moving, resizing or clicking.

## Activity 2: Task and Safe UI Updates (LO2, LO3)
**Observed:** the label shows "Processing...", the button greys out, and the window stays fully movable. After 5 s it shows "Task Complete!". Console:
```
call() running on: Thread-N            (a background worker; the number varies)
onSucceeded running on: JavaFX Application Thread
```
**Q1. Why `Platform.runLater()` inside `setOnSucceeded`?** It is not actually required. `onSucceeded` already runs on the JavaFX Application Thread (see the output above), so the label can be changed directly. The general rule the question is testing is still correct: code running on a *background* thread (inside `call()` or a plain `Thread`) must never touch UI nodes directly. It must send the update with `Platform.runLater(...)`, or use `updateMessage()`/`updateProgress()`.

## Activity 3: Live Progress (LO4)
**Observed:** the progress bar fills from 0 to 100 % over about 5 s, the label counts "Downloading... 0% … 100%", and then shows "Download Complete!". Clicking again repeats the download.
**Q1. `updateProgress()` vs `Platform.runLater()`?** `updateProgress()`/`updateMessage()` are built-in Task methods. They store the value in the Task's thread-safe properties, which are synced to the FX thread with coalescing (many rapid updates are merged), so they are efficient and can be **bound** to UI controls. `Platform.runLater()` posts an arbitrary block of code to the UI thread once per call, so it is more general but heavier for frequent progress updates.
**Q2. Why `statusLabel.textProperty().unbind()` at the end?** The label is bound to the task's message, and a bound property cannot be set manually (`RuntimeException: A bound value cannot be set`). Unbinding lets us show the final "Download Complete!" text.

## Activity 4: The Service Class
**Observed:** Sync shows the spinner and toggles the buttons. Cancel hides the spinner and shows "Sync Cancelled.". Sync again restarts cleanly, and after about 5 s it shows "Data Synced Successfully!".
**Q1. Task vs Service?** A `Task` is single-use. Once it has run it cannot be started again. A `Service` is a reusable wrapper that creates a fresh Task each time (`createTask()`) and can be started, cancelled, reset and **restarted** many times. It is ideal for "Refresh/Sync" buttons.
**Q2. How does `call()` know the user clicked Cancel?** It checks `isCancelled()` inside the loop and breaks out. (`cancel()` also interrupts the thread, so a `Thread.sleep` in progress ends with an `InterruptedException`.)

## Learning outcomes checklist
| Outcome | Evidence |
|---|---|
| LO1: Identify operations that freeze the UI | FreezeDemo: `Thread.sleep` on the FX thread |
| LO2: Implement background tasks using Task and Service | TaskDemo, ProgressDemo (Task), ServiceDemo (Service) |
| LO3: Safely update the UI from background threads | `onSucceeded` handlers, `updateMessage`/`updateProgress` + bindings, `Platform.runLater` rule |
| LO4: Real-time progress feedback | ProgressBar bound to `progressProperty()`, ProgressIndicator spinner |

### Cheat sheet
```java
Task<String> task = new Task<>() {
    @Override protected String call() throws Exception {   // background thread
        updateProgress(50, 100);  updateMessage("Half way");
        return "result";
    }
};
label.textProperty().bind(task.messageProperty());           // live feedback
task.setOnSucceeded(e -> label.setText(task.getValue()));     // FX thread
Thread t = new Thread(task); t.setDaemon(true); t.start();
// From any other background code:
Platform.runLater(() -> label.setText("updated safely"));
```
