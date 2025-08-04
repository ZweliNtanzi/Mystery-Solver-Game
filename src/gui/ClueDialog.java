package gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import model.Clue;

/**
 * Dialog window for displaying discovered clues.
 * Shows clues in a scrollable text area.
 */
public class ClueDialog extends JDialog {
    private JTextArea clueTextArea;
    private JScrollPane scrollPane;

    /**
     * Constructor for ClueDialog.
     * @param parent The parent window
     * @param clues List of clues to display
     */
    public ClueDialog(JFrame parent, List<Clue> clues) {
        super(parent, "Discovered Clues", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Create text area for clues
        clueTextArea = new JTextArea();
        clueTextArea.setEditable(false);
        clueTextArea.setFont(new Font("Arial", Font.PLAIN, 14));
        clueTextArea.setLineWrap(true);
        clueTextArea.setWrapStyleWord(true);

        // Add clues to text area
        StringBuilder clueText = new StringBuilder();
        if (clues.isEmpty()) {
            clueText.append("No clues discovered yet.\n");
            clueText.append("Start investigating to find clues!");
        } else {
            clueText.append("Discovered Clues:\n\n");
            for (Clue clue : clues) {
                clueText.append(clue.toString()).append("\n\n");
            }
        }
        clueTextArea.setText(clueText.toString());

        // Create scroll pane
        scrollPane = new JScrollPane(clueTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Add close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        // Layout components
        add(scrollPane, BorderLayout.CENTER);
        add(closeButton, BorderLayout.SOUTH);

        // Set default close operation
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
} 