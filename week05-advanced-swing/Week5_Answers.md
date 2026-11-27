# Week 5: Advanced Swing Components (Written Answers)

| Activity | File |
|---|---|
| 1. JList + custom renderer | `activity1-jlist-renderer/ContactListDemo.java` |
| 2. JTable | `activity2-jtable/StudentTableDemo.java` |
| 3. JTree + JTabbedPane | `activity3-jtree-tabs/FileExplorerDemo.java` |
| 4. Menus, toolbar, dialogs | `activity4-menus-dialogs/MiniEditor.java` |
| 5. Capstone file manager | `activity5-capstone-file-manager/FileManager.java` |

### Problems I found in the handbook code and fixed
1. **MiniEditor did not compile.** `saveAction` called `saveAsAction.run()` before the local variable `saveAsAction` was declared, giving `error: cannot find symbol`. I moved the *Save As* action above *Save*. I also append `.txt` when the user types a name with no extension, add Ctrl+N/O/S shortcuts, and add a right-click `JPopupMenu` (Cut/Copy/Paste), which the Week 5 intro lists as a component.
2. **FileManager froze at start-up.** `buildFolderTree()` walked the *entire* home directory recursively on the EDT. On a real PC that is thousands of folders (AppData, .m2 and so on). I changed it to **lazy loading**: each folder's sub-folders are read only when the user expands it (`TreeWillExpandListener`). The tree shows folder names instead of full paths, and the table lists folders first.
3. **StudentTableDemo ID clash.** New IDs were `getRowCount() + 101`, which repeats an existing ID after a delete. I now use *highest ID + 1*, and delete uses `convertRowIndexToModel`.
4. **FileExplorerDemo theme radios** were not in a `ButtonGroup`, so all three could be selected. I grouped them, and added a `ChangeListener` on the tabs (mentioned in the concepts table).

## Activity 1: Self-Check
1. **What does a custom renderer do?** It controls how each JList item is drawn, so instead of plain text you can add icons (the coloured status dot), colours, fonts or multi-label layouts.
2. **How often is it called?** For every *visible* row, every time it is painted, which can be hundreds of times while scrolling. It must be fast and should not create heavy objects.
3. **Why `!e.getValueIsAdjusting()`?** One click fires several selection events while the selection is still changing. The check makes the handler run only once, when the selection is final.

## Activity 2: Self-Check
1. **TableModel vs JTable:** the `TableModel` holds the data (rows and columns). The `JTable` is the view that displays it. Changing the model automatically updates the view.
2. **Why wrap JTable in a JScrollPane?** Without it the column headers are not shown and there are no scrollbars.
3. **Non-editable column:** override `isCellEditable(row, column)` in the model and return `false` for that column (here only Name = 1 and Grade = 3 are editable).

Result: Edward Norton's GPA (2.50) appears in **red** thanks to the GPA column renderer.

## Activity 3: Self-Check
1. **JTree vs JList:** `JList` shows a flat list. `JTree` shows hierarchical data (folders inside folders).
2. **`addTab(title, component)`** adds a new tab with that title. Clicking it shows the component.
3. **`DefaultMutableTreeNode`** is a tree node that can hold a user object and child nodes. "Mutable" means children can be added or removed after it is created.

## Activity 4: Self-Check
1. **JMenu vs JMenuItem:** `JMenu` is a top-level menu in the bar ("File"). `JMenuItem` is a clickable entry inside it ("Save").
2. **`showOpenDialog` vs `showSaveDialog`:** use Open to pick an *existing* file to read. Use Save to choose a location and name for writing.
3. **`showConfirmDialog` returns** an `int`: `YES_OPTION`, `NO_OPTION`, `CANCEL_OPTION` or `CLOSED_OPTION`.

## Activity 5: Self-Check
1. **How do the tree and table communicate?** Through a `TreeSelectionListener` on the tree. Selecting a folder calls `loadFolderContents(folder)`, which refills the table model.
2. **Why `tableModel.setRowCount(0)` first?** It clears the old rows, otherwise files from the previous folder would stay in the table.
3. **What does JSplitPane do?** It divides the window into two resizable panes with a draggable divider.

---

## Final Self-Assessment
| Outcome | Rating |
|---|---|
| LO1: Create and use advanced Swing components | 5 |
| LO2: Implement custom renderers | 5 |
| LO3: Create dialogs, menus and toolbars | 5 |
| LO4: Build a multi-pane application | 5 |

**Match the component to its purpose**
| Component | Purpose |
|---|---|
| JList | Display a flat list of selectable items (contacts, playlist) |
| JTable | Display/edit tabular data in rows and columns (student records) |
| JTree | Display hierarchical data (folder structure) |
| JTabbedPane | Group related panels into switchable tabs (settings pages) |

**How do you customise the appearance of a JList row?**
Call `setCellRenderer()` with a subclass of `DefaultListCellRenderer` that overrides `getListCellRendererComponent()`. For a JTable, call `setCellRenderer()` on a column from `getColumnModel()` with a `DefaultTableCellRenderer` subclass.

**Four most common JOptionPane methods:**

1. `showMessageDialog`: information, warning or error message
2. `showConfirmDialog`: Yes/No(/Cancel) question
3. `showInputDialog`: ask the user to type a value
4. `showOptionDialog`: fully custom buttons and options

**Did the Capstone FileManager run successfully?** ☑ Yes. It browses the real home folder; double-clicking a folder opens it; Home and Up Folder navigate.
