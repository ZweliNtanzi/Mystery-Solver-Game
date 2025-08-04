package gui;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import game.GameManager;
import model.Case;
import model.Clue;
import model.Suspect;
import data.DatabaseManager;

/**
 * Main game window for Java Detective.
 * Displays buttons for main actions and handles game events.
 */
public class MainWindow extends JFrame {
    private JButton startCaseButton;
    private JButton viewCluesButton;
    private JButton questionSuspectsButton;
    private JButton makeAccusationButton;
    private JButton exitButton;
    private JLabel statusLabel;
    
    private GameManager gameManager;
    private boolean caseStarted = false;

    public MainWindow() {
        setTitle("Java Detective");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Initialize database first
        DatabaseManager.initializeDatabase();
        
        // Initialize game manager
        gameManager = new GameManager("Detective");

        // Create main panel
        JPanel mainPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Initialize buttons
        startCaseButton = new JButton("Start Case");
        viewCluesButton = new JButton("View Clues");
        questionSuspectsButton = new JButton("Question Suspects");
        makeAccusationButton = new JButton("Make Accusation");
        exitButton = new JButton("Exit");

        // Add action listeners
        startCaseButton.addActionListener(new StartCaseListener());
        viewCluesButton.addActionListener(new ViewCluesListener());
        questionSuspectsButton.addActionListener(new QuestionSuspectsListener());
        makeAccusationButton.addActionListener(new MakeAccusationListener());
        exitButton.addActionListener(new ExitListener());

        // Add buttons to main panel
        mainPanel.add(startCaseButton);
        mainPanel.add(viewCluesButton);
        mainPanel.add(questionSuspectsButton);
        mainPanel.add(makeAccusationButton);
        mainPanel.add(exitButton);

        // Create status label
        statusLabel = new JLabel("Welcome to Java Detective! Click 'Start Case' to begin.", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Layout components
        add(statusLabel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        // Initially disable buttons until case starts
        updateButtonStates();
    }

    /**
     * Updates the enabled state of buttons based on game state.
     */
    private void updateButtonStates() {
        viewCluesButton.setEnabled(caseStarted);
        questionSuspectsButton.setEnabled(caseStarted);
        makeAccusationButton.setEnabled(caseStarted);
    }

    /**
     * Action listener for starting a case.
     */
    private class StartCaseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!caseStarted) {
                // Get player name
                String playerName = JOptionPane.showInputDialog(
                    MainWindow.this,
                    "Enter your detective name:",
                    "Detective Name",
                    JOptionPane.PLAIN_MESSAGE
                );
                
                if (playerName != null && !playerName.trim().isEmpty()) {
                    // Get difficulty choice
                    Case.CaseDifficulty difficulty = getDifficultyChoice();
                    if (difficulty == null) {
                        return; // User cancelled
                    }
                    
                    // Initialize new game manager with player name
                    gameManager = new GameManager(playerName.trim());
                    
                    // Start the case with chosen difficulty
                    boolean success = gameManager.initializeCase("The Golden Quill Mystery", difficulty);
                    
                    if (success) {
                        caseStarted = true;
                        updateButtonStates();
                        statusLabel.setText("Case started! Difficulty: " + difficulty + 
                                          " - Investigate by viewing clues and questioning suspects.");
                        
                        // Show difficulty description
                        JOptionPane.showMessageDialog(
                            MainWindow.this,
                            "Difficulty: " + difficulty + "\n\n" + 
                            gameManager.getDifficultyDescription(),
                            "Case Started",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        
                        // Discover first clue automatically
                        gameManager.discoverClue(1);
                        JOptionPane.showMessageDialog(
                            MainWindow.this,
                            "First clue discovered! Check 'View Clues' to see what you found.",
                            "Clue Discovered",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                            MainWindow.this,
                            "Error starting case. Please try again.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        }
    }

    /**
     * Shows difficulty selection dialog.
     * @return Selected difficulty or null if cancelled
     */
    private Case.CaseDifficulty getDifficultyChoice() {
        String[] options = {"Easy", "Medium", "Hard"};
        int choice = JOptionPane.showOptionDialog(
            MainWindow.this,
            "Choose your difficulty level:\n\n" +
            "Easy: All clues available, obvious hints\n" +
            "Medium: Most clues, some investigation required\n" +
            "Hard: Fewer clues, suspects may be deceptive",
            "Select Difficulty",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[1] // Default to Medium
        );
        
        switch (choice) {
            case 0: return Case.CaseDifficulty.EASY;
            case 1: return Case.CaseDifficulty.MEDIUM;
            case 2: return Case.CaseDifficulty.HARD;
            default: return null;
        }
    }

    /**
     * Action listener for viewing clues.
     */
    private class ViewCluesListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (caseStarted) {
                List<Clue> discoveredClues = gameManager.getDiscoveredClues();
                ClueDialog dialog = new ClueDialog(MainWindow.this, discoveredClues);
                dialog.setVisible(true);
                
                // Discover a new clue if available
                if (discoveredClues.size() < 5) {
                    gameManager.discoverClue(discoveredClues.size() + 1);
                }
            }
        }
    }

    /**
     * Action listener for questioning suspects.
     */
    private class QuestionSuspectsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (caseStarted) {
                List<Suspect> suspects = gameManager.getSuspects();
                SuspectDialog dialog = new SuspectDialog(
                    MainWindow.this, 
                    suspects, 
                    new SuspectDialog.SuspectQuestionListener() {
                        @Override
                        public String onQuestionSuspect(String suspectName) {
                            return gameManager.questionSuspect(suspectName);
                        }
                    }
                );
                dialog.setVisible(true);
            }
        }
    }

    /**
     * Action listener for making accusations.
     */
    private class MakeAccusationListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (caseStarted) {
                List<Suspect> suspects = gameManager.getSuspects();
                AccusationDialog dialog = new AccusationDialog(
                    MainWindow.this, 
                    suspects, 
                    new AccusationDialog.AccusationListener() {
                        @Override
                        public boolean onMakeAccusation(String suspectName) {
                            return gameManager.makeAccusation(suspectName);
                        }
                    }
                );
                dialog.setVisible(true);
                
                // Show correct answer if accusation was wrong
                if (!gameManager.isGameActive()) {
                    Suspect correctSuspect = gameManager.getCorrectSuspect();
                    if (correctSuspect != null) {
                        JOptionPane.showMessageDialog(
                            MainWindow.this,
                            "The correct answer was: " + correctSuspect.getName() + "\n" +
                            "Better luck next time!",
                            "Case Closed",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }
        }
    }

    /**
     * Action listener for exiting the game.
     */
    private class ExitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int result = JOptionPane.showConfirmDialog(
                MainWindow.this,
                "Are you sure you want to exit?",
                "Exit Game",
                JOptionPane.YES_NO_OPTION
            );
            
            if (result == JOptionPane.YES_OPTION) {
                if (gameManager != null) {
                    gameManager.closeGame();
                }
                System.exit(0);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
} 