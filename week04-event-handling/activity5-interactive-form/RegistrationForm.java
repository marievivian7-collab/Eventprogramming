import javax.swing.*;
import java.awt.*;

// ============================================================
// INTERACTIVE REGISTRATION FORM (Week 4, Activity 5)
// ============================================================
// The handbook builds this form with NetBeans drag-and-drop.
// This is the same form written by hand (GridBagLayout), using
// the same variable names and the same three event handlers,
// so it compiles and runs with plain javac / java.
// ============================================================
public class RegistrationForm extends JFrame {

    private final JTextField nameField = new JTextField(30);
    private final JTextField emailField = new JTextField(30);
    private final JPasswordField passwordField = new JPasswordField(30);
    private final JRadioButton maleRadio = new JRadioButton("Male");
    private final JRadioButton femaleRadio = new JRadioButton("Female");
    private final JRadioButton otherRadio = new JRadioButton("Other");
    private final ButtonGroup genderGroup = new ButtonGroup();
    private final JCheckBox sportsCheck = new JCheckBox("Sports");
    private final JCheckBox musicCheck = new JCheckBox("Music");
    private final JCheckBox readingCheck = new JCheckBox("Reading");
    private final JComboBox<String> countryBox =
            new JComboBox<>(new String[]{"Kenya", "Tanzania", "Uganda", "Rwanda"});
    private final JTextArea commentsArea = new JTextArea(3, 30);
    private final JButton submitButton = new JButton("Submit");
    private final JButton clearButton = new JButton("Clear");
    private final JButton exitButton = new JButton("Exit");
    private final JLabel statusLabel = new JLabel("Status: Ready");

    public RegistrationForm() {
        setTitle("Registration Form");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Registration Form");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(titleLabel, c);
        c.gridwidth = 1; c.anchor = GridBagConstraints.WEST;

        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderGroup.add(otherRadio);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        genderPanel.add(maleRadio);
        genderPanel.add(femaleRadio);
        genderPanel.add(otherRadio);

        JPanel interestsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        interestsPanel.add(sportsCheck);
        interestsPanel.add(musicCheck);
        interestsPanel.add(readingCheck);

        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);

        addRow(form, c, 1, "Full Name:", nameField);
        addRow(form, c, 2, "Email:", emailField);
        addRow(form, c, 3, "Password:", passwordField);
        addRow(form, c, 4, "Gender:", genderPanel);
        addRow(form, c, 5, "Interests:", interestsPanel);
        addRow(form, c, 6, "Country:", countryBox);
        addRow(form, c, 7, "Comments:", new JScrollPane(commentsArea));

        submitButton.setBackground(new Color(60, 160, 60));
        submitButton.setForeground(Color.WHITE);
        exitButton.setBackground(new Color(200, 60, 60));
        exitButton.setForeground(Color.WHITE);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(submitButton);
        buttons.add(clearButton);
        buttons.add(exitButton);
        c.gridx = 0; c.gridy = 8; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(buttons, c);
        c.gridy = 9;
        form.add(statusLabel, c);

        add(form);

        // Wire up the three event handlers (what NetBeans does for you)
        submitButton.addActionListener(this::submitButtonActionPerformed);
        clearButton.addActionListener(this::clearButtonActionPerformed);
        exitButton.addActionListener(this::exitButtonActionPerformed);
    }

    private static void addRow(JPanel form, GridBagConstraints c, int row,
                               String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        form.add(field, c);
        c.fill = GridBagConstraints.NONE; c.weightx = 0;
    }

    private void submitButtonActionPerformed(java.awt.event.ActionEvent evt) {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validation
        if (name.isEmpty()) {
            statusLabel.setText("Error: Please enter your name");
            statusLabel.setForeground(Color.RED);
            return;
        }

        if (email.isEmpty() || !email.contains("@")) {
            statusLabel.setText("Error: Please enter a valid email");
            statusLabel.setForeground(Color.RED);
            return;
        }

        if (password.length() < 6) {
            statusLabel.setText("Error: Password must be at least 6 characters");
            statusLabel.setForeground(Color.RED);
            return;
        }

        // Gather gender
        String gender = "Not specified";
        if (maleRadio.isSelected()) gender = "Male";
        else if (femaleRadio.isSelected()) gender = "Female";
        else if (otherRadio.isSelected()) gender = "Other";

        // Gather interests
        StringBuilder interests = new StringBuilder();
        if (sportsCheck.isSelected()) interests.append("Sports ");
        if (musicCheck.isSelected()) interests.append("Music ");
        if (readingCheck.isSelected()) interests.append("Reading ");

        // Gather country
        String country = (String) countryBox.getSelectedItem();

        // Gather comments
        String comments = commentsArea.getText().trim();

        // Show confirmation
        String message = "Registration Successful!\n\n" +
                "Name: " + name + "\n" +
                "Email: " + email + "\n" +
                "Gender: " + gender + "\n" +
                "Interests: " + (interests.length() > 0 ? interests.toString() : "None") + "\n" +
                "Country: " + country + "\n" +
                "Comments: " + (comments.isEmpty() ? "None" : comments);

        JOptionPane.showMessageDialog(this, message,
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE);

        statusLabel.setText("Registration submitted successfully!");
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        genderGroup.clearSelection();
        sportsCheck.setSelected(false);
        musicCheck.setSelected(false);
        readingCheck.setSelected(false);
        countryBox.setSelectedIndex(0);
        commentsArea.setText("");
        statusLabel.setText("Status: Form cleared");
        statusLabel.setForeground(Color.BLACK);
    }

    private void exitButtonActionPerformed(java.awt.event.ActionEvent evt) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegistrationForm().setVisible(true));
    }
}
