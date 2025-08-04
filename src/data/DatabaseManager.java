package data;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles data operations for the mystery game using SQLite database.
 * Uses PreparedStatement for safe INSERT and SELECT operations.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:detective_game.db";
    private static Connection connection = null;

    /**
     * Initializes the database and creates tables if they don't exist.
     */
    public static void initializeDatabase() {
        try {
            // Suppress SLF4J logging
            System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "off");
            
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            
            // Create connection
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Connected to SQLite database successfully");
            
            // Create tables
            createTables();
            
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
    }

    /**
     * Creates all  tables for the game.
     */
    private static void createTables() throws SQLException {
        // Players table
        String createPlayersTable = """
            CREATE TABLE IF NOT EXISTS players (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        // Cases table
        String createCasesTable = """
            CREATE TABLE IF NOT EXISTS cases (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT,
                difficulty TEXT NOT NULL,
                started_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                completed_date TIMESTAMP,
                is_completed BOOLEAN DEFAULT FALSE,
                accusation_correct BOOLEAN,
                FOREIGN KEY (player_id) REFERENCES players (id)
            )
        """;

        // Suspects table
        String createSuspectsTable = """
            CREATE TABLE IF NOT EXISTS suspects (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                case_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                description TEXT,
                alibi TEXT,
                is_guilty BOOLEAN DEFAULT FALSE,
                questioned BOOLEAN DEFAULT FALSE,
                FOREIGN KEY (case_id) REFERENCES cases (id)
            )
        """;

        // Clues table
        String createCluesTable = """
            CREATE TABLE IF NOT EXISTS clues (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                case_id INTEGER NOT NULL,
                description TEXT NOT NULL,
                discovered BOOLEAN DEFAULT FALSE,
                discovered_date TIMESTAMP,
                FOREIGN KEY (case_id) REFERENCES cases (id)
            )
        """;

        // Player choices table
        String createChoicesTable = """
            CREATE TABLE IF NOT EXISTS player_choices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                case_id INTEGER NOT NULL,
                choice_type TEXT NOT NULL,
                choice_value TEXT NOT NULL,
                choice_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (case_id) REFERENCES cases (id)
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createPlayersTable);
            stmt.execute(createCasesTable);
            stmt.execute(createSuspectsTable);
            stmt.execute(createCluesTable);
            stmt.execute(createChoicesTable);
            System.out.println("Database tables created successfully");
        }
    }

    /**
     * Creates a new player profile.
     * @param playerName The player's name
     * @return The player ID
     */
    public static int createPlayer(String playerName) {
        String sql = "INSERT INTO players (name) VALUES (?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, playerName);
            pstmt.executeUpdate();
            
            // Get the last inserted ID using a separate query
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    int playerId = rs.getInt(1);
                    System.out.println("Player created: " + playerName + " (ID: " + playerId + ")");
                    return playerId;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating player: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Starts a new case for a player.
     * @param playerId The player's ID
     * @param caseTitle The case title
     * @param caseDescription The case description
     * @param difficulty The case difficulty
     * @return The case ID
     */
    public static int startCase(int playerId, String caseTitle, String caseDescription, String difficulty) {
        String sql = "INSERT INTO cases (player_id, title, description, difficulty) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, playerId);
            pstmt.setString(2, caseTitle);
            pstmt.setString(3, caseDescription);
            pstmt.setString(4, difficulty);
            pstmt.executeUpdate();
            
            // Get the last inserted ID using a separate query
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    int caseId = rs.getInt(1);
                    System.out.println("Case started: " + caseTitle + " (ID: " + caseId + ")");
                    return caseId;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error starting case: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Adds a suspect to a case.
     * @param caseId The case ID
     * @param name The suspect's name
     * @param description The suspect's description
     * @param alibi The suspect's alibi
     * @param isGuilty Whether the suspect is guilty
     */
    public static void addSuspect(int caseId, String name, String description, String alibi, boolean isGuilty) {
        String sql = "INSERT INTO suspects (case_id, name, description, alibi, is_guilty) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            pstmt.setString(2, name);
            pstmt.setString(3, description);
            pstmt.setString(4, alibi);
            pstmt.setBoolean(5, isGuilty);
            pstmt.executeUpdate();
            System.out.println("Suspect added: " + name);
        } catch (SQLException e) {
            System.err.println("Error adding suspect: " + e.getMessage());
        }
    }

    /**
     * Adds a clue to a case.
     * @param caseId The case ID
     * @param description The clue description
     */
    public static void addClue(int caseId, String description) {
        String sql = "INSERT INTO clues (case_id, description) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            pstmt.setString(2, description);
            pstmt.executeUpdate();
            System.out.println("Clue added: " + description);
        } catch (SQLException e) {
            System.err.println("Error adding clue: " + e.getMessage());
        }
    }

    /**
     * Marks a suspect as questioned.
     * @param caseId The case ID
     * @param suspectName The suspect's name
     */
    public static void markSuspectQuestioned(int caseId, String suspectName) {
        String sql = "UPDATE suspects SET questioned = TRUE WHERE case_id = ? AND name = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            pstmt.setString(2, suspectName);
            pstmt.executeUpdate();
            System.out.println("Suspect marked as questioned: " + suspectName);
        } catch (SQLException e) {
            System.err.println("Error marking suspect as questioned: " + e.getMessage());
        }
    }

    /**
     * Marks a clue as discovered.
     * @param caseId The case ID
     * @param clueDescription The clue description
     */
    public static void markClueDiscovered(int caseId, String clueDescription) {
        String sql = "UPDATE clues SET discovered = TRUE, discovered_date = CURRENT_TIMESTAMP WHERE case_id = ? AND description = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            pstmt.setString(2, clueDescription);
            pstmt.executeUpdate();
            System.out.println("Clue marked as discovered: " + clueDescription);
        } catch (SQLException e) {
            System.err.println("Error marking clue as discovered: " + e.getMessage());
        }
    }

    /**
     * Records a player choice.
     * @param caseId The case ID
     * @param choiceType The type of choice (e.g., "suspect_questioned", "clue_examined")
     * @param choiceValue The value of the choice
     */
    public static void recordPlayerChoice(int caseId, String choiceType, String choiceValue) {
        String sql = "INSERT INTO player_choices (case_id, choice_type, choice_value) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            pstmt.setString(2, choiceType);
            pstmt.setString(3, choiceValue);
            pstmt.executeUpdate();
            System.out.println("Player choice recorded: " + choiceType + " - " + choiceValue);
        } catch (SQLException e) {
            System.err.println("Error recording player choice: " + e.getMessage());
        }
    }

    /**
     * Completes a case with the accusation result.
     * @param caseId The case ID
     * @param accusationCorrect Whether the accusation was correct
     */
    public static void completeCase(int caseId, boolean accusationCorrect) {
        String sql = "UPDATE cases SET is_completed = TRUE, accusation_correct = ?, completed_date = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, accusationCorrect);
            pstmt.setInt(2, caseId);
            pstmt.executeUpdate();
            System.out.println("Case " + caseId + " completed. Correct: " + accusationCorrect);
        } catch (SQLException e) {
            System.err.println("Error completing case: " + e.getMessage());
        }
    }

    /**
     * Gets player statistics.
     * @param playerId The player's ID
     * @return Array with [cases_solved, total_score]
     */
    public static int[] getPlayerStats(int playerId) {
        String sql = """
            SELECT 
                COUNT(CASE WHEN is_completed = TRUE THEN 1 END) as cases_solved,
                COUNT(CASE WHEN is_completed = TRUE AND accusation_correct = TRUE THEN 1 END) as correct_accusations
            FROM cases 
            WHERE player_id = ?
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, playerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int casesSolved = rs.getInt("cases_solved");
                    int correctAccusations = rs.getInt("correct_accusations");
                    return new int[]{casesSolved, correctAccusations};
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting player stats: " + e.getMessage());
        }
        return new int[]{0, 0};
    }

    /**
     * Gets all cases for a player.
     * @param playerId The player's ID
     * @return List of case information
     */
    public static List<String> getPlayerCases(int playerId) {
        List<String> cases = new ArrayList<>();
        String sql = "SELECT id, title, difficulty, is_completed, accusation_correct FROM cases WHERE player_id = ? ORDER BY started_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, playerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int caseId = rs.getInt("id");
                    String title = rs.getString("title");
                    String difficulty = rs.getString("difficulty");
                    boolean completed = rs.getBoolean("is_completed");
                    Boolean correct = rs.getObject("accusation_correct", Boolean.class);
                    
                    String status = completed ? (correct ? "✓ Correct" : "✗ Incorrect") : "In Progress";
                    cases.add(String.format("Case %d: %s (%s) - %s", caseId, title, difficulty, status));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting player cases: " + e.getMessage());
        }
        return cases;
    }

    /**
     * Gets all suspects for a case.
     * @param caseId The case ID
     * @return Map of suspect names to their details
     */
    public static Map<String, Object[]> getCaseSuspects(int caseId) {
        Map<String, Object[]> suspects = new HashMap<>();
        String sql = "SELECT name, description, alibi, is_guilty, questioned FROM suspects WHERE case_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    String description = rs.getString("description");
                    String alibi = rs.getString("alibi");
                    boolean isGuilty = rs.getBoolean("is_guilty");
                    boolean questioned = rs.getBoolean("questioned");
                    
                    suspects.put(name, new Object[]{description, alibi, isGuilty, questioned});
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting case suspects: " + e.getMessage());
        }
        return suspects;
    }

    /**
     * Gets all clues for a case.
     * @param caseId The case ID
     * @return Map of clue descriptions to discovery status
     */
    public static Map<String, Boolean> getCaseClues(int caseId) {
        Map<String, Boolean> clues = new HashMap<>();
        String sql = "SELECT description, discovered FROM clues WHERE case_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String description = rs.getString("description");
                    boolean discovered = rs.getBoolean("discovered");
                    clues.put(description, discovered);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting case clues: " + e.getMessage());
        }
        return clues;
    }

    /**
     * Closes the database connection.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
} 