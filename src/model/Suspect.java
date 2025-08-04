package model;

/**
 * Represents a suspect in the mystery game.
 * Each suspect has a name, description, and alibi.
 */
public class Suspect {
    private String name;
    private String description;
    private String alibi;
    private boolean questioned;
    private boolean isGuilty;

    /**
     * Constructor for creating a new suspect.
     * @param name The suspect's name
     * @param description Description of the suspect
     * @param alibi The suspect's alibi
     * @param isGuilty Whether this suspect is actually guilty
     */
    public Suspect(String name, String description, String alibi, boolean isGuilty) {
        this.name = name;
        this.description = description;
        this.alibi = alibi;
        this.questioned = false;
        this.isGuilty = isGuilty;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAlibi() {
        return alibi;
    }

    public void setAlibi(String alibi) {
        this.alibi = alibi;
    }

    public boolean isQuestioned() {
        return questioned;
    }

    public void setQuestioned(boolean questioned) {
        this.questioned = questioned;
    }

    public boolean isGuilty() {
        return isGuilty;
    }

    public void setGuilty(boolean guilty) {
        isGuilty = guilty;
    }

    @Override
    public String toString() {
        return name + " - " + description;
    }
} 