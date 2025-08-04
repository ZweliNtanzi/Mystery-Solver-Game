package game;

import model.Case;
import model.Clue;
import model.Suspect;
import data.FileManager;
import data.DatabaseManager;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/**
 * Manages the core game logic and state.
 * Handles case initialization, clue discovery, suspect questioning, and game outcomes.
 */
public class GameManager {
    private Case currentCase;
    private int playerId;
    private int caseId;
    private boolean gameActive;
    private StringBuilder investigationLog;
    private Random random;
    private Case.CaseDifficulty currentDifficulty;

    /**
     * Constructor for GameManager.
     * @param playerName The player's name
     */
    public GameManager(String playerName) {
        this.playerId = DatabaseManager.createPlayer(playerName);
        this.gameActive = false;
        this.investigationLog = new StringBuilder();
        this.random = new Random();
        DatabaseManager.initializeDatabase();
    }

    /**
     * Initializes a new case with the story and clues from files.
     * @param caseTitle The title of the case
     * @param difficulty The difficulty level
     * @return true if case was successfully initialized
     */
    public boolean initializeCase(String caseTitle, Case.CaseDifficulty difficulty) {
        try {
            this.currentDifficulty = difficulty;
            
            // Read case story
            String storyContent = FileManager.readStoryFile("story/case1.txt");
            
            // Create new case
            currentCase = new Case(caseTitle, storyContent, difficulty);
            
            // Read and add clues based on difficulty
            List<String> clueDescriptions = FileManager.readCluesFile("clues/clues.txt");
            int cluesToAdd = getCluesForDifficulty(clueDescriptions.size());
            
            for (int i = 0; i < cluesToAdd; i++) {
                Clue clue = new Clue(i + 1, clueDescriptions.get(i));
                currentCase.addClue(clue);
            }

            // Add suspects with difficulty-based modifications
            Suspect tevin = createSuspectWithDifficulty("Tevin", "The head librarian, known for his attention to detail.", 
                "I was organizing the rare books section all evening. I never left my post.", false);
            Suspect philly = createSuspectWithDifficulty("Philly", "The janitor, who works late and knows every corner of the library.", 
                "I was cleaning the basement storage area. I didn't see anything suspicious.", true);
            Suspect scott = createSuspectWithDifficulty("Scott", "A visiting author, in town for a book signing and seen near the artifact display.", 
                "I was signing books in the main hall. I had no reason to go near the artifact case.", false);

            currentCase.addSuspect(tevin);
            currentCase.addSuspect(philly);
            currentCase.addSuspect(scott);

            // Start case in database
            caseId = DatabaseManager.startCase(playerId, caseTitle, storyContent, difficulty.toString());
            
            // Add suspects to database
            for (Suspect suspect : currentCase.getSuspects()) {
                DatabaseManager.addSuspect(caseId, suspect.getName(), suspect.getDescription(), suspect.getAlibi(), suspect.isGuilty());
            }
            
            // Add clues to database
            for (Clue clue : currentCase.getClues()) {
                DatabaseManager.addClue(caseId, clue.getDescription());
            }
            
            // Mark case as started
            currentCase.setCaseStarted(true);
            gameActive = true;

            // Log case start
            logInvestigation("Case started: " + caseTitle);
            logInvestigation("Difficulty: " + difficulty);
            logInvestigation("Story: " + storyContent);

            return true;

        } catch (IOException e) {
            System.err.println("Error initializing case: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the number of clues based on difficulty level.
     * @param totalClues Total available clues
     * @return Number of clues to include in the case
     */
    private int getCluesForDifficulty(int totalClues) {
        switch (currentDifficulty) {
            case EASY:
                return totalClues; // All clues available
            case MEDIUM:
                return Math.max(3, totalClues - 1); // Most clues, but not all
            case HARD:
                return Math.max(2, totalClues - 2); // Fewer clues, more challenging
            default:
                return totalClues;
        }
    }

    /**
     * Creates a suspect with difficulty-based modifications.
     * @param name Suspect name
     * @param description Suspect description
     * @param alibi Suspect alibi
     * @param isGuilty Whether the suspect is guilty
     * @return Modified suspect based on difficulty
     */
    private Suspect createSuspectWithDifficulty(String name, String description, String alibi, boolean isGuilty) {
        String modifiedAlibi = alibi;
        
        // On HARD difficulty, suspects might be more deceptive
        if (currentDifficulty == Case.CaseDifficulty.HARD && !isGuilty) {
            // Innocent suspects might have slightly suspicious alibis on hard mode
            if (random.nextInt(100) < 30) { // 30% chance
                modifiedAlibi += " Though I was alone, so no one can verify.";
            }
        }
        
        // On EASY difficulty, guilty suspect might have more obvious tells
        if (currentDifficulty == Case.CaseDifficulty.EASY && isGuilty) {
            modifiedAlibi += " I... I mean, I was definitely cleaning. Yes, cleaning.";
        }
        
        return new Suspect(name, description, modifiedAlibi, isGuilty);
    }

    /**
     * Discovers a clue and marks it as found.
     * @param clueId The ID of the clue to discover
     * @return The discovered clue, or null if not found
     */
    public Clue discoverClue(int clueId) {
        if (!gameActive || currentCase == null) {
            return null;
        }

        List<Clue> clues = currentCase.getClues();
        if (clueId > 0 && clueId <= clues.size()) {
            Clue clue = clues.get(clueId - 1);
            if (!clue.isDiscovered()) {
                // Difficulty affects clue discovery success rate
                if (shouldDiscoverClue()) {
                    clue.setDiscovered(true);
                    logInvestigation("Clue discovered: " + clue.getDescription());
                    
                    // Update database
                    DatabaseManager.markClueDiscovered(caseId, clue.getDescription());
                    DatabaseManager.recordPlayerChoice(caseId, "clue_discovered", clue.getDescription());
                    
                    return clue;
                } else {
                    logInvestigation("Clue investigation failed - try again later.");
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * Determines if a clue should be discovered based on difficulty.
     * @return true if clue should be discovered, false otherwise
     */
    private boolean shouldDiscoverClue() {
        switch (currentDifficulty) {
            case EASY:
                return true; // Always discover clues on easy
            case MEDIUM:
                return random.nextInt(100) < 85; // 85% success rate
            case HARD:
                return random.nextInt(100) < 70; // 70% success rate
            default:
                return true;
        }
    }

    /**
     * Questions a suspect and returns their alibi.
     * @param suspectName The name of the suspect to question
     * @return The suspect's alibi, or null if suspect not found
     */
    public String questionSuspect(String suspectName) {
        if (!gameActive || currentCase == null) {
            return null;
        }

        for (Suspect suspect : currentCase.getSuspects()) {
            if (suspect.getName().equalsIgnoreCase(suspectName)) {
                if (!suspect.isQuestioned()) {
                    suspect.setQuestioned(true);
                    currentCase.markSuspectQuestioned(suspectName);
                    
                    String alibi = suspect.getAlibi();
                    
                    // Difficulty affects suspect cooperation
                    if (currentDifficulty == Case.CaseDifficulty.HARD) {
                        if (random.nextInt(100) < 20) { // 20% chance of uncooperative suspect
                            alibi += "\n\n[The suspect seems nervous and keeps looking around.]";
                        }
                    }
                    
                    logInvestigation("Questioned suspect: " + suspect.getName());
                    logInvestigation("Alibi: " + alibi);
                    
                    // Update database
                    DatabaseManager.markSuspectQuestioned(caseId, suspect.getName());
                    DatabaseManager.recordPlayerChoice(caseId, "suspect_questioned", suspect.getName());
                    
                    return alibi;
                }
                return suspect.getAlibi();
            }
        }
        return null;
    }

    /**
     * Makes an accusation against a suspect.
     * @param accusedSuspectName The name of the accused suspect
     * @return true if accusation is correct, false otherwise
     */
    public boolean makeAccusation(String accusedSuspectName) {
        if (!gameActive || currentCase == null) {
            return false;
        }

        for (Suspect suspect : currentCase.getSuspects()) {
            if (suspect.getName().equalsIgnoreCase(accusedSuspectName)) {
                boolean correct = suspect.isGuilty();
                
                // Difficulty affects accusation consequences
                if (currentDifficulty == Case.CaseDifficulty.HARD && !correct) {
                    logInvestigation("Wrong accusation! The case is now more complicated.");
                }
                
                logInvestigation("Accusation made against: " + suspect.getName());
                logInvestigation("Accusation correct: " + correct);
                
                // Complete case in database
                DatabaseManager.completeCase(caseId, correct);
                
                // Mark case as solved
                currentCase.setCaseSolved(true);
                gameActive = false;
                
                return correct;
            }
        }
        return false;
    }

    /**
     * Gets the current difficulty level.
     * @return The current difficulty
     */
    public Case.CaseDifficulty getCurrentDifficulty() {
        return currentDifficulty;
    }

    /**
     * Gets difficulty description for the player.
     * @return Description of what the difficulty means
     */
    public String getDifficultyDescription() {
        switch (currentDifficulty) {
            case EASY:
                return "Easy Mode: All clues available, suspects are cooperative, obvious hints.";
            case MEDIUM:
                return "Medium Mode: Most clues available, some investigation required.";
            case HARD:
                return "Hard Mode: Fewer clues, suspects may be deceptive, challenging investigation.";
            default:
                return "Standard difficulty.";
        }
    }

    /**
     * Gets the current case.
     * @return The current case
     */
    public Case getCurrentCase() {
        return currentCase;
    }

    /**
     * Gets all discovered clues.
     * @return List of discovered clues
     */
    public List<Clue> getDiscoveredClues() {
        if (currentCase != null) {
            return currentCase.getDiscoveredClues();
        }
        return new ArrayList<>();
    }

    /**
     * Gets all suspects.
     * @return List of all suspects
     */
    public List<Suspect> getSuspects() {
        if (currentCase != null) {
            return currentCase.getSuspects();
        }
        return new ArrayList<>();
    }

    /**
     * Gets questioned suspects.
     * @return List of questioned suspects
     */
    public List<Suspect> getQuestionedSuspects() {
        if (currentCase != null) {
            return currentCase.getQuestionedSuspects();
        }
        return new ArrayList<>();
    }

    /**
     * Checks if the game is active.
     * @return true if game is active, false otherwise
     */
    public boolean isGameActive() {
        return gameActive;
    }

    /**
     * Gets the investigation log.
     * @return The investigation log as a string
     */
    public String getInvestigationLog() {
        return investigationLog.toString();
    }

    /**
     * Adds an entry to the investigation log.
     * @param entry The log entry to add
     */
    private void logInvestigation(String entry) {
        investigationLog.append(entry).append("\n");
        try {
            FileManager.appendToLog("investigation_log.txt", entry);
        } catch (IOException e) {
            System.err.println("Error writing to log: " + e.getMessage());
        }
    }

    /**
     * Gets the correct suspect (the guilty one).
     * @return The guilty suspect, or null if not found
     */
    public Suspect getCorrectSuspect() {
        if (currentCase != null) {
            for (Suspect suspect : currentCase.getSuspects()) {
                if (suspect.isGuilty()) {
                    return suspect;
                }
            }
        }
        return null;
    }

    /**
     * Closes the game and cleans up resources.
     */
    public void closeGame() {
        DatabaseManager.closeConnection();
    }
} 