import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

// ============================================================
// RESTAURANT ORDER SYSTEM - Event-driven prototype (Week 1, Activity 5)
// ============================================================
// Event sources : menu buttons, Send-to-Kitchen, Food Ready, Pay
// Handlers      : one lambda per button (6 different handlers)
// System state  : current order list, running total, order status
// ============================================================
public class RestaurantOrderPrototype extends JFrame {

    private enum Status { NEW, SENT_TO_KITCHEN, READY, PAID }

    private final DefaultListModel<String> orderItems = new DefaultListModel<>();
    private final JTextArea eventLog = new JTextArea(8, 30);
    private final JLabel statusLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();
    private final JPanel menuPanel = new JPanel(new GridLayout(0, 1, 5, 5));

    private final JButton sendButton = new JButton("Send to Kitchen");
    private final JButton readyButton = new JButton("Kitchen: Food Ready");
    private final JButton payButton = new JButton("Take Payment");
    private final JButton newOrderButton = new JButton("New Order");

    private double total = 0;
    private int orderNumber = 1;
    private Status status = Status.NEW;

    public RestaurantOrderPrototype() {
        setTitle("Restaurant Order System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ---- Status (NORTH) ----
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(statusLabel, BorderLayout.NORTH);

        // ---- Menu buttons (WEST) ----
        menuPanel.setBorder(BorderFactory.createTitledBorder("Menu"));
        addMenuItem(menuPanel, "Nyama Choma", 850);
        addMenuItem(menuPanel, "Chicken & Chips", 650);
        addMenuItem(menuPanel, "Pilau", 400);
        addMenuItem(menuPanel, "Soda", 100);
        add(menuPanel, BorderLayout.WEST);

        // ---- Current order + event log (CENTER) ----
        JPanel center = new JPanel(new GridLayout(2, 1, 5, 5));
        JList<String> orderList = new JList<>(orderItems);
        JScrollPane orderScroll = new JScrollPane(orderList);
        orderScroll.setBorder(BorderFactory.createTitledBorder("Current Order"));
        eventLog.setEditable(false);
        JScrollPane logScroll = new JScrollPane(eventLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Event Log"));
        center.add(orderScroll);
        center.add(logScroll);
        add(center, BorderLayout.CENTER);

        // ---- Workflow buttons (SOUTH) ----
        JPanel south = new JPanel(new BorderLayout());
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        JPanel workflow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        workflow.add(sendButton);
        workflow.add(readyButton);
        workflow.add(payButton);
        workflow.add(newOrderButton);
        south.add(totalLabel, BorderLayout.WEST);
        south.add(workflow, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        // ============================================================
        // EVENT HANDLERS
        // ============================================================

        // OrderPlaced
        sendButton.addActionListener(e -> {
            if (orderItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add at least one item first.",
                        "Empty Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            status = Status.SENT_TO_KITCHEN;
            logEvent("Order #" + orderNumber + " sent to kitchen (" + orderItems.size() + " items)");
            refresh();
        });

        // OrderReady (simulates the kitchen display firing an event)
        readyButton.addActionListener(e -> {
            status = Status.READY;
            logEvent("Kitchen: order #" + orderNumber + " is READY - waiter notified");
            Toolkit.getDefaultToolkit().beep();
            refresh();
        });

        // PaymentReceived
        payButton.addActionListener(e -> {
            status = Status.PAID;
            logEvent(String.format("Payment of KES %.2f received for order #%d", total, orderNumber));
            refresh();
        });

        // TableCleared / new order
        newOrderButton.addActionListener(e -> {
            orderItems.clear();
            total = 0;
            orderNumber++;
            status = Status.NEW;
            logEvent("Table cleared - started order #" + orderNumber);
            refresh();
        });

        logEvent("System ready");
        refresh();
        setSize(700, 500);
        setLocationRelativeTo(null);
    }

    // ItemAdded handler - one per menu button
    private void addMenuItem(JPanel panel, String name, double price) {
        JButton button = new JButton(name + " (" + (int) price + ")");
        button.addActionListener(e -> {
            orderItems.addElement(name + "  -  KES " + (int) price);
            total += price;
            logEvent("Item added: " + name);
            refresh();
        });
        panel.add(button);
    }

    // Keeps every widget consistent with the current state
    private void refresh() {
        statusLabel.setText("Order #" + orderNumber + "  |  Status: " + status);
        totalLabel.setText(String.format("Total: KES %.2f", total));
        boolean editable = status == Status.NEW;
        sendButton.setEnabled(editable && !orderItems.isEmpty());
        readyButton.setEnabled(status == Status.SENT_TO_KITCHEN);
        payButton.setEnabled(status == Status.READY);
        newOrderButton.setEnabled(status == Status.PAID || orderItems.isEmpty());
        for (Component c : menuPanel.getComponents()) {
            c.setEnabled(editable);
        }
    }

    private void logEvent(String event) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        eventLog.append("[" + timestamp + "] " + event + "\n");
        eventLog.setCaretPosition(eventLog.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RestaurantOrderPrototype().setVisible(true));
    }
}
