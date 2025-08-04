package data;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles file I/O operations for the mystery game.
 * Reads story files, clues, and saves investigation logs.
 */
public class FileManager {
    
    /**
     * Reads the case story from a text file.
     * @param filename The name of the story file
     * @return The story content as a string
     * @throws IOException If file cannot be read
     */
    public static String readStoryFile(String filename) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * Reads clues from a text file and returns them as a list.
     * @param filename The name of the clues file
     * @return List of clue descriptions
     * @throws IOException If file cannot be read
     */
    public static List<String> readCluesFile(String filename) throws IOException {
        List<String> clues = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    clues.add(line.trim());
                }
            }
        }
        return clues;
    }

    /**
     * Saves the player's investigation log to a file.
     * @param filename The name of the log file
     * @param logContent The content to save
     * @throws IOException If file cannot be written
     */
    public static void saveInvestigationLog(String filename, String logContent) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(logContent);
        }
    }

    /**
     * Appends a new entry to the investigation log.
     * @param filename The name of the log file
     * @param entry The new log entry
     * @throws IOException If file cannot be written
     */
    public static void appendToLog(String filename, String entry) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(entry + "\n");
        }
    }

    /**
     * Reads the investigation log from a file.
     * @param filename The name of the log file
     * @return The log content as a string
     * @throws IOException If file cannot be read
     */
    public static String readInvestigationLog(String filename) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * Checks if a file exists.
     * @param filename The name of the file to check
     * @return true if file exists, false otherwise
     */
    public static boolean fileExists(String filename) {
        return new File(filename).exists();
    }

    /**
     * Creates a directory if it doesn't exist.
     * @param directoryName The name of the directory to create
     * @return true if directory was created or already exists, false otherwise
     */
    public static boolean createDirectory(String directoryName) {
        File directory = new File(directoryName);
        if (!directory.exists()) {
            return directory.mkdirs();
        }
        return true;
    }
} 