# Week 3: Building GUI Applications with Swing (Written Answers)

> I completed the **VS Code (hand-coded)** edition of every activity. The NetBeans/Matisse edition in the second half of the handbook builds the same five deliverables visually, so it is listed as optional.

## Activity 1: First Window
- `FirstWindow.java` opens a 500×400 centred window titled "Vivian Kariuki's First Swing App".
- Console proof that the window was built on the EDT:
  ```
  Window created on thread: AWT-EventQueue-0
  ```
- **Experiments tried:** changed the title, tried 800×600, replaced `setLocationRelativeTo(null)` with `setLocation(100, 100)` (window opens top-left), added `setResizable(false)` (maximise button disabled).

**Self-check**

1. **JFrame vs content pane:** `JFrame` is the top-level window with the title bar and minimise/maximise/close buttons. The content pane is the invisible container inside it that holds the components; `frame.add(...)` adds to the content pane.
2. **EXIT_ON_CLOSE:** clicking X terminates the JVM. Alternatives: `DO_NOTHING_ON_CLOSE`, `HIDE_ON_CLOSE` (default), `DISPOSE_ON_CLOSE`.
3. **Why `SwingUtilities.invokeLater()`?** Swing is not thread-safe, so all GUI creation and changes must happen on the EDT. `invokeLater` schedules the code to run there.

## Activity 2: Component Showcase
`ComponentShowcase.java` shows all 8 rows: blue title, username field, password field, two checkboxes, grouped gender radio buttons, country combo box, scrolling comments area, and Submit/Cancel buttons.
Customisations: green bold Submit button, `addItem("Burundi")` added to the combo box at runtime, line wrap turned on in the text area.

**Self-check**

1. `JTextField` = single line (name, email). `JTextArea` = multiple lines (comments, address).
2. `ButtonGroup` makes radio buttons mutually exclusive, so only one can be selected at a time.
3. `JTextArea` has no scrollbars of its own; wrapping it in a `JScrollPane` adds them when the text overflows.

## Activity 3: Layout Managers
Files: `FlowLayoutDemo`, `BorderLayoutDemo`, `GridLayoutDemo`, `CombinedLayoutDemo`.
Observations: FlowLayout buttons wrap onto new lines as the window shrinks. In BorderLayout, NORTH/SOUTH stretch horizontally, EAST/WEST stretch vertically, and CENTER takes all remaining space. GridLayout makes 16 equal cells like a calculator. The combined demo nests FlowLayout (toolbar), GridLayout (sidebar and cards) inside a BorderLayout shell.

**Self-check**

1. Use GridLayout for equal-sized cells in a fixed grid (calculator, photo gallery). Use FlowLayout for components that should flow naturally and wrap (toolbars).
2. No single layout manager handles every situation, so nesting panels, each with its own layout, lets us build complex real-world UIs.
3. CENTER expands to fill all leftover space. The other four regions only take their preferred size.

## Activity 4: The EDT Rule
**What I observed**
- **FreezeDemo:** after clicking "Freeze the UI" the window could not be moved, resized or clicked for 5 seconds. The label never even showed "Working...", because the repaint event was stuck in the queue behind the sleeping handler. It then jumped straight to "Done!".
- **FixedDemo:** the label immediately showed "Working...", the button greyed out, and the window could be moved and resized freely during the 5 seconds. "Done!" appeared afterwards via `invokeLater`.

**Two golden rules**

1. All GUI creation and updates must happen on the EDT.
2. Never perform long operations on the EDT.

**Self-check**

1. `Thread.sleep()` on the EDT freezes the UI because the EDT runs the event loop. While it sleeps it cannot repaint, respond to clicks or resize.
2. The safe way to update a label from a background thread is `SwingUtilities.invokeLater(() -> label.setText("..."));`.
3. Violating the rule causes, at best, a frozen UI. At worst you get glitches, stale data or random exceptions, because Swing is not thread-safe.

## Activity 5: Complete Static Mockup
`StudentPortal.java` is customised: title "Riara University Student Portal", purple header, "Welcome, Vivian Kariuki!", four stat cards (GPA 3.82, Units 52/56, Fees Paid, Attendance 94%), an extra notification, an updated last-login date, and a **JMenuBar** (File / Help).

**Self-check**

1. At least four layout managers are used: BorderLayout (frame, header, status bar), GridLayout (sidebar, cards), BoxLayout (content column), and FlowLayout (JPanel default).
2. `Box.createVerticalStrut(20)` inserts an invisible fixed-height spacer between stacked components.
3. `setPreferredSize(new Dimension(180, 0))` gives the sidebar a fixed 180 px width. Otherwise BorderLayout.WEST would shrink it to the minimum needed.

---

## Final Self-Assessment
| Outcome | Rating (1–5) |
|---|---|
| LO1: Create a Swing application with a main window | 5 |
| LO2: Add, customise and arrange components with layouts | 5 |
| LO3: Ensure GUI code runs on the EDT | 5 |
| LO4: Build a static, non-interactive UI layout | 5 |

**Minimal JFrame from memory**
```java
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Hello");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(400, 300);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
```

**Four layout managers and a use case**
| Layout | Use Case |
|---|---|
| FlowLayout | Toolbar row of buttons |
| BorderLayout | Main window with header, sidebar, content and status bar |
| GridLayout | Calculator keypad / photo grid |
| BoxLayout (Y_AXIS) | Vertical stack of labels/cards in a dashboard |

**Two golden rules of Swing threading:**

1. Create and update GUI components only on the EDT.
2. Never run long operations on the EDT. Use a background thread and post results back with `invokeLater`.

**Did StudentPortal.java run successfully?** ☑ Yes
