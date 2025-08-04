package model;

/**
 * Represents a clue in the mystery game.
 * Each clue contains a description and whether it has been discovered.
 */
public class Clue {
    private String description;
    private boolean discovered;
    private int id;

    /**
     * Constructor for creating a new clue.
     * @param id Unique identifier for the clue
     * @param description The clue's description text
     */
    public Clue(int id, String description) {
        this.id = id;
        this.description = description;
        this.discovered = false;
    }

    // Getters and setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Clue " + id + ": " + description;
    }
} 