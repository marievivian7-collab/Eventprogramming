import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;

public class FileManager {

    private JFrame frame;
    private JTree folderTree;
    private DefaultTreeModel treeModel;
    private JTable fileTable;
    private DefaultTableModel tableModel;
    private JLabel statusBar;
    private File currentFolder;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileManager().createAndShow());
    }

    private void createAndShow() {
        frame = new JFrame("File Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        // ============================================================
        // 1. MENU BAR
        // ============================================================
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh");
        JMenuItem exitItem = new JMenuItem("Exit");
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        frame.setJMenuBar(menuBar);

        // ============================================================
        // 2. TOOLBAR
        // ============================================================
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        JButton refreshBtn = new JButton("Refresh");
        JButton upBtn = new JButton("Up Folder");
        JButton homeBtn = new JButton("Home");

        toolbar.add(homeBtn);
        toolbar.add(upBtn);
        toolbar.addSeparator();
        toolbar.add(refreshBtn);

        frame.add(toolbar, BorderLayout.NORTH);

        // ============================================================
        // 3. TREE (left)
        // ============================================================
        // The handbook builds the WHOLE folder tree of the home directory
        // recursively at start-up. On a real PC that can mean tens of
        // thousands of folders, which freezes the EDT for a long time.
        // Instead, each folder's children are loaded lazily, only when
        // the user expands that folder (TreeWillExpandListener).
        File home = new File(System.getProperty("user.home"));
        DefaultMutableTreeNode root = createFolderNode(home);
        loadChildFolders(root);
        treeModel = new DefaultTreeModel(root);
        folderTree = new JTree(treeModel);
        folderTree.setFont(new Font("Arial", Font.PLAIN, 14));
        folderTree.setRowHeight(22);
        folderTree.setCellRenderer(new javax.swing.tree.DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                    boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                Object obj = ((DefaultMutableTreeNode) value).getUserObject();
                if (obj instanceof File) {
                    File f = (File) obj;
                    setText(f.getName().isEmpty() ? f.getPath() : f.getName());
                }
                return this;
            }
        });
        folderTree.expandRow(0);

        folderTree.addTreeWillExpandListener(new TreeWillExpandListener() {
            @Override
            public void treeWillExpand(TreeExpansionEvent e) {
                DefaultMutableTreeNode node =
                        (DefaultMutableTreeNode) e.getPath().getLastPathComponent();
                loadChildFolders(node);
            }

            @Override
            public void treeWillCollapse(TreeExpansionEvent e) { }
        });

        folderTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode selected =
                    (DefaultMutableTreeNode) folderTree.getLastSelectedPathComponent();
            if (selected != null && selected.getUserObject() instanceof File) {
                File folder = (File) selected.getUserObject();
                if (folder.isDirectory()) {
                    loadFolderContents(folder);
                }
            }
        });

        // ============================================================
        // 4. TABLE (right)
        // ============================================================
        String[] columns = {"Name", "Type", "Size", "Modified"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        fileTable = new JTable(tableModel);
        fileTable.setRowHeight(22);
        fileTable.setFont(new Font("Arial", Font.PLAIN, 13));
        fileTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // SplitPane between tree and table
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(folderTree),
                new JScrollPane(fileTable));
        splitPane.setDividerLocation(280);

        frame.add(splitPane, BorderLayout.CENTER);

        // ============================================================
        // 5. STATUS BAR
        // ============================================================
        statusBar = new JLabel("Ready");
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        frame.add(statusBar, BorderLayout.SOUTH);

        // ============================================================
        // 6. EVENT HANDLERS
        // ============================================================

        // Load home directory initially
        loadFolderContents(home);

        homeBtn.addActionListener(e -> loadFolderContents(home));

        upBtn.addActionListener(e -> {
            if (currentFolder != null && currentFolder.getParentFile() != null) {
                loadFolderContents(currentFolder.getParentFile());
            }
        });

        refreshBtn.addActionListener(e -> {
            if (currentFolder != null) {
                loadFolderContents(currentFolder);
            }
        });

        refreshItem.addActionListener(e -> refreshBtn.doClick());

        exitItem.addActionListener(e -> System.exit(0));

        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame,
                    "File Manager v1.0\nBuilt with Swing\nWeek 5 Capstone Project",
                    "About", JOptionPane.INFORMATION_MESSAGE);
        });

        // Double-click a file row to open (or select folder)
        fileTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = fileTable.getSelectedRow();
                    if (row >= 0) {
                        String fileName = (String) tableModel.getValueAt(row, 0);
                        File file = new File(currentFolder, fileName);
                        if (file.isDirectory()) {
                            loadFolderContents(file);
                        } else {
                            JOptionPane.showMessageDialog(frame,
                                    "Would open: " + file.getAbsolutePath(),
                                    "File Selected", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            }
        });

        frame.setVisible(true);
    }

    // A folder node that has not been expanded yet gets one empty placeholder
    // child so the tree shows an expand arrow next to it.
    private DefaultMutableTreeNode createFolderNode(File folder) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(folder);
        node.add(new DefaultMutableTreeNode(null));  // placeholder
        return node;
    }

    // Replace the placeholder with the real sub-folders (one level only)
    private void loadChildFolders(DefaultMutableTreeNode node) {
        if (node.getChildCount() != 1
                || ((DefaultMutableTreeNode) node.getFirstChild()).getUserObject() != null) {
            return;  // already loaded
        }
        node.removeAllChildren();
        File[] children = ((File) node.getUserObject()).listFiles(
                f -> f.isDirectory() && !f.isHidden());
        if (children != null) {
            Arrays.sort(children, Comparator.comparing(f -> f.getName().toLowerCase()));
            for (File child : children) {
                node.add(createFolderNode(child));
            }
        }
        if (treeModel != null) {
            treeModel.nodeStructureChanged(node);
        }
    }

    // Load the contents of a folder into the table
    private void loadFolderContents(File folder) {
        if (!folder.isDirectory()) return;
        currentFolder = folder;

        tableModel.setRowCount(0);  // Clear

        File[] files = folder.listFiles();
        if (files != null) {
            // folders first, then files, each alphabetically
            Arrays.sort(files, Comparator.comparing((File f) -> !f.isDirectory())
                    .thenComparing(f -> f.getName().toLowerCase()));
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");

            for (File file : files) {
                String type = file.isDirectory() ? "Folder" : getExtension(file.getName());
                String size = file.isDirectory() ? "—" : formatSize(file.length());
                String modified = sdf.format(file.lastModified());

                tableModel.addRow(new Object[]{
                    file.getName(), type, size, modified
                });
            }
        }

        frame.setTitle("File Manager — " + folder.getAbsolutePath());
        statusBar.setText(files != null ? files.length + " items in " + folder.getName()
                : "Could not read folder");
    }

    private String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toUpperCase() : "File";
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}
