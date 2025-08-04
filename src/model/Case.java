package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a mystery case with suspects, clues, and game state.
 * Manages the overall case investigation.
 */
public class Case {
    private String title;
    private String description;
    private CaseDifficulty difficulty;
    private List<Suspect> suspects;
    private List<Clue> clues;
    private Map<String, Boolean> questionedSuspects;
    private boolean caseStarted;
    private boolean caseSolved;

    /**
     * Enum for case difficulty levels.
     */
    public enum CaseDifficulty {
        EASY("Easy"),
        MEDIUM("Medium"),
        HARD("Hard");

        private final String displayName;

        CaseDifficulty(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    /**
     * Constructor for creating a new case.
     * @param title The case title
     * @param description The case description
     * @param difficulty The case difficulty level
     */
    public Case(String title, String description, CaseDifficulty difficulty) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.suspects = new ArrayList<>();
        this.clues = new ArrayList<>();
        this.questionedSuspects = new HashMap<>();
        this.caseStarted = false;
        this.caseSolved = false;
    }

    /**
     * Adds a suspect to the case.
     * @param suspect The suspect to add
     */
    public void addSuspect(Suspect suspect) {
        suspects.add(suspect);
        questionedSuspects.put(suspect.getName(), false);
    }

    /**
     * Adds a clue to the case.
     * @param clue The clue to add
     */
    public void addClue(Clue clue) {
        clues.add(clue);
    }

    /**
     * Marks a suspect as questioned.
     * @param suspectName The name of the suspect
     */
    public void markSuspectQuestioned(String suspectName) {
        questionedSuspects.put(suspectName, true);
    }

    /**
     * Gets all discovered clues.
     * @return List of discovered clues
     */
    public List<Clue> getDiscoveredClues() {
        List<Clue> discovered = new ArrayList<>();
        for (Clue clue : clues) {
            if (clue.isDiscovered()) {
                discovered.add(clue);
            }
        }
        return discovered;
    }

    /**
     * Gets all questioned suspects.
     * @return List of questioned suspects
     */
    public List<Suspect> getQuestionedSuspects() {
        List<Suspect> questioned = new ArrayList<>();
        for (Suspect suspect : suspects) {
            if (questionedSuspects.getOrDefault(suspect.getName(), false)) {
                questioned.add(suspect);
            }
        }
        return questioned;
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CaseDifficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(CaseDifficulty difficulty) {
        this.difficulty = difficulty;
    }

    public List<Suspect> getSuspects() {
        return suspects;
    }

    public void setSuspects(List<Suspect> suspects) {
        this.suspects = suspects;
    }

    public List<Clue> getClues() {
        return clues;
    }

    public void setClues(List<Clue> clues) {
        this.clues = clues;
    }

    public Map<String, Boolean> getQuestionedSuspectsMap() {
        return questionedSuspects;
    }

    public void setQuestionedSuspects(Map<String, Boolean> questionedSuspects) {
        this.questionedSuspects = questionedSuspects;
    }

    public boolean isCaseStarted() {
        return caseStarted;
    }

    public void setCaseStarted(boolean caseStarted) {
        this.caseStarted = caseStarted;
    }

    public boolean isCaseSolved() {
        return caseSolved;
    }

    public void setCaseSolved(boolean caseSolved) {
        this.caseSolved = caseSolved;
    }
} 