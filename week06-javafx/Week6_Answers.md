# Week 6: Introduction to Modern JavaFX (Written Answers)

## How to run
This is a Maven project (`pom.xml` as given in the handbook, JavaFX 21). From this folder:
```powershell
mvn clean javafx:run                                            # Activity 1 – App
mvn clean javafx:run -Djavafx.mainClass=com.example.LayoutDemo   # Activity 2
mvn clean javafx:run -Djavafx.mainClass=com.example.FXMLApp      # Activity 3 & 4
mvn clean javafx:run -Djavafx.mainClass=com.example.DashboardApp # Activity 5
```
In VS Code you can also click **Run** above `main` in each file (the Java extension reads the pom).

| Activity | File(s) |
|---|---|
| 1. First JavaFX window | `src/main/java/com/example/App.java` |
| 2. Layouts | `LayoutDemo.java` |
| 3. Scene Builder & FXML | `src/main/resources/com/example/login.fxml` |
| 4. FXML + Controller | `LoginController.java`, `FXMLApp.java` |
| 5. Capstone dashboard | `DashboardApp.java` |

**Fixes to the handbook code:**
- The handbook's `login.fxml` uses `<Insets>` without `<?import javafx.geometry.Insets?>`, so `FXMLLoader` fails. I added the import.
- I wired `onAction="#handleLoginButtonAction"` (Step 4.2).
- I added a `messageLabel`, so the login result is shown in the window as well as the console.
- In the dashboard, the sidebar buttons now do something (switch the page label, Logout closes the window).

## Activity 1
Expected console output when the button is clicked:
```
Button clicked on: JavaFX Application Thread
```
**Q1. Stage vs Scene:** the `Stage` is the actual window (title bar, minimise/maximise). The `Scene` is the content shown inside it. A Stage shows one Scene at a time, but scenes can be swapped.
**Q2. Name of the JavaFX UI thread:** the **JavaFX Application Thread**, the JavaFX equivalent of Swing's EDT. All UI updates must happen on it.

## Activity 2 (observations)
- `HBox` lays children out horizontally (top bar). `VBox` lays them out vertically (sidebar).
- `GridPane` places nodes by (column, row) (the 3×3 buttons).
- `BorderPane` has top/left/center/right/bottom regions, the same idea as Swing's BorderLayout.

## Activity 4
- Empty fields print `Error: Fields cannot be empty.`
- `admin` / `password123` prints `Login Successful!` and clears the fields.
- `user` / `pass` prints `Login Failed!`

**Q1. What does `@FXML` do?** It tells the `FXMLLoader` to inject the node whose `fx:id` matches the field name (e.g. `fx:id="loginButton"` goes into `@FXML private Button loginButton`). It also lets FXML call private handler methods.
**Q2. Why FXML instead of all-Java?** Separation of concerns (MVC). The FXML file is the View and can be designed visually in Scene Builder by a designer. The controller holds only logic. Code is cleaner and easier to maintain.

## Final Self-Assessment
**LO1: Create a basic JavaFX application**
- ☑ I can create a Stage, Scene and root Node from memory.
- ☑ I can run the app using `mvn javafx:run`.

**LO2: Design UI layouts (programmatic and FXML)**
- ☑ I understand the difference between VBox, HBox and BorderPane.
- ☑ I can open Scene Builder, drag components and save an FXML file.

**LO3: JavaFX architecture and threading**
- ☑ The JavaFX UI thread is called the "JavaFX Application Thread".
- ☑ Long operations must not block this thread, or the window freezes (the same rule as the Swing EDT).

**LO4: Build a functional application**
- ☑ I wired a button in FXML to a controller method using `onAction`.
- ☑ I completed the Capstone Dashboard.

### JavaFX architecture in brief
```
Application.launch()
      └── start(Stage)        <- runs on the JavaFX Application Thread
            └── Stage (window)
                  └── Scene (content)
                        └── root Node (layout pane: VBox / BorderPane …)
                              └── child Nodes (Label, Button, TextField …)   = the "scene graph"
```
