package gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import model.Suspect;

/**
 * Dialog window for making accusations against suspects.
 * Allows player to select a suspect and make an accusation.
 */
public class AccusationDialog extends JDialog {
    private JComboBox<String> suspectComboBox;
    private JButton accuseButton;
    private JButton cancelButton;
    private List<Suspect> suspects;
    private AccusationListener listener;

    /**
     * Interface for handling accusations.
     */
    public interface AccusationListener {
        boolean onMakeAccusation(String suspectName);
    }

    /**
     * Constructor for AccusationDialog.
     * @param parent The parent window
     * @param suspects List of suspects to accuse
     * @param listener The listener for accusations
     */
    public AccusationDialog(JFrame parent, List<Suspect> suspects, AccusationListener listener) {
        super(parent, "Make Accusation", true);
        this.suspects = suspects;
        this.listener = listener;
        
        setSize(400, 200);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Create main panel
        JPanel mainPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        
        // Warning label
        JLabel warningLabel = new JLabel("⚠️  WARNING: This is your final accusation!", SwingConstants.CENTER);
        warningLabel.setFont(new Font("Arial", Font.BOLD, 14));
        warningLabel.setForeground(Color.RED);
        
        // Suspect selection
        JPanel selectionPanel = new JPanel(new FlowLayout());
        JLabel suspectLabel = new JLabel("Accuse:");
        suspectComboBox = new JComboBox<>();
        
        for (Suspect suspect : suspects) {
            suspectComboBox.addItem(suspect.getName());
        }
        
        selectionPanel.add(suspectLabel);
        selectionPanel.add(suspectComboBox);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        accuseButton = new JButton("Make Accusation");
        cancelButton = new JButton("Cancel");

        accuseButton.addActionListener(e -> makeAccusation());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(accuseButton);
        buttonPanel.add(cancelButton);

        // Layout components
        mainPanel.add(warningLabel);
        mainPanel.add(selectionPanel);
        mainPanel.add(buttonPanel);
        
        add(mainPanel, BorderLayout.CENTER);

        // Set default close operation
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Makes an accusation against the selected suspect.
     */
    private void makeAccusation() {
        int selectedIndex = suspectComboBox.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < suspects.size()) {
            Suspect selectedSuspect = suspects.get(selectedIndex);
            
            // Confirm accusation
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to accuse " + selectedSuspect.getName() + "?\n" +
                "This action cannot be undone!",
                "Confirm Accusation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                boolean correct = listener.onMakeAccusation(selectedSuspect.getName());
                showAccusationResult(correct, selectedSuspect.getName());
                dispose();
            }
        }
    }

    /**
     * Shows the result of the accusation.
     * @param correct Whether the accusation was correct
     * @param accusedName The name of the accused suspect
     */
    private void showAccusationResult(boolean correct, String accusedName) {
        String message;
        String title;
        int messageType;
        
        if (correct) {
            message = "Congratulations! You correctly accused " + accusedName + "!\n" +
                     "The case has been solved successfully.";
            title = "Case Solved!";
            messageType = JOptionPane.INFORMATION_MESSAGE;
        } else {
            message = "Incorrect accusation! " + accusedName + " was not the culprit.\n" +
                     "The real thief remains at large.";
            title = "Wrong Accusation";
            messageType = JOptionPane.ERROR_MESSAGE;
        }
        
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
} 