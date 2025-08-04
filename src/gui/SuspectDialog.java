package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import model.Suspect;

/**
 * Dialog window for questioning suspects.
 * Allows player to select and question suspects.
 */
public class SuspectDialog extends JDialog {
    private JComboBox<String> suspectComboBox;
    private JTextArea alibiTextArea;
    private JButton questionButton;
    private JButton closeButton;
    private List<Suspect> suspects;
    private SuspectQuestionListener listener;

    /**
     * Interface for handling suspect questioning.
     */
    public interface SuspectQuestionListener {
        String onQuestionSuspect(String suspectName);
    }

    /**
     * Constructor for SuspectDialog.
     * @param parent The parent window
     * @param suspects List of suspects to question
     * @param listener The listener for suspect questioning
     */
    public SuspectDialog(JFrame parent, List<Suspect> suspects, SuspectQuestionListener listener) {
        super(parent, "Question Suspects", true);
        this.suspects = suspects;
        this.listener = listener;
        
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Create suspect selection panel
        JPanel selectionPanel = new JPanel(new FlowLayout());
        JLabel suspectLabel = new JLabel("Select Suspect:");
        suspectComboBox = new JComboBox<>();
        
        // Add suspects to combo box
        for (Suspect suspect : suspects) {
            String displayText = suspect.getName();
            if (suspect.isQuestioned()) {
                displayText += " (Questioned)";
            }
            suspectComboBox.addItem(displayText);
        }
        
        selectionPanel.add(suspectLabel);
        selectionPanel.add(suspectComboBox);

        // Create alibi display area
        alibiTextArea = new JTextArea();
        alibiTextArea.setEditable(false);
        alibiTextArea.setFont(new Font("Arial", Font.PLAIN, 14));
        alibiTextArea.setLineWrap(true);
        alibiTextArea.setWrapStyleWord(true);
        alibiTextArea.setText("Select a suspect to see their alibi.");

        JScrollPane scrollPane = new JScrollPane(alibiTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        questionButton = new JButton("Question Suspect");
        closeButton = new JButton("Close");

        questionButton.addActionListener(e -> questionSelectedSuspect());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(questionButton);
        buttonPanel.add(closeButton);

        // Layout components
        add(selectionPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Set default close operation
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Questions the selected suspect and displays their alibi.
     */
    private void questionSelectedSuspect() {
        int selectedIndex = suspectComboBox.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < suspects.size()) {
            Suspect selectedSuspect = suspects.get(selectedIndex);
            
            if (!selectedSuspect.isQuestioned()) {
                // Question the suspect
                String alibi = listener.onQuestionSuspect(selectedSuspect.getName());
                if (alibi != null) {
                    alibiTextArea.setText("Suspect: " + selectedSuspect.getName() + "\n\n" +
                                        "Alibi: " + alibi);
                    
                    // Update combo box to show questioned status
                    suspectComboBox.removeItemAt(selectedIndex);
                    suspectComboBox.insertItemAt(selectedSuspect.getName() + " (Questioned)", selectedIndex);
                    suspectComboBox.setSelectedIndex(selectedIndex);
                }
            } else {
                // Show already questioned suspect's alibi
                alibiTextArea.setText("Suspect: " + selectedSuspect.getName() + "\n\n" +
                                    "Alibi: " + selectedSuspect.getAlibi() + "\n\n" +
                                    "(Already questioned)");
            }
        }
    }
} 