# Java Detective Game

A desktop mystery game built in Java where players solve crimes by gathering clues, questioning suspects, and making accusations.

## Project Overview

This is a text-based mystery game with a graphical user interface built using Java Swing. Players take on the role of a detective investigating the theft of the Golden Quill from the town library.

## Features

### Core Gameplay
- **Interactive Mystery Solving**: Players investigate a crime by discovering clues and questioning suspects
- **Multiple Suspects**: Three unique suspects with different alibis and motivations
- **Clue Discovery**: Five clues scattered throughout the investigation
- **Accusation System**: Make final accusations with different outcomes based on correctness

### Technical Features
- **Graphical User Interface**: Built with Java Swing for a modern desktop experience
- **Database Integration**: SQLite database with JDBC for storing player progress and case data
- **File I/O**: Reading story files and saving investigation logs
- **Collections Framework**: Uses Lists and Maps for data management
- **Enums**: Case difficulty levels (EASY, MEDIUM, HARD)

## Project Structure

```
JavaDetectiveGame/
├── src/
│   ├── gui/           # User interface components
│   │   ├── MainWindow.java
│   │   ├── ClueDialog.java
│   │   ├── SuspectDialog.java
│   │   └── AccusationDialog.java
│   ├── game/          # Core game logic
│   │   └── GameManager.java
│   ├── model/         # Data models
│   │   ├── Case.java
│   │   ├── Clue.java
│   │   └── Suspect.java
│   └── data/          # Data management
│       ├── FileManager.java
│       └── DatabaseManager.java
├── story/             # Story content files
│   └── case1.txt
├── clues/             # Clue data files
│   └── clues.txt
└── README.md
```

## Game Story

**The Golden Quill Mystery**

On a stormy night, the town's prized artifact—the Golden Quill—was stolen from the library. Only three people were present at the time: Tevin, Philly, and Scott. Each claims innocence, but their stories don't quite add up.

**Suspects:**
1. **Tevin**: The head librarian, known for his attention to detail
2. **Philly**: The janitor, who works late and knows every corner of the library
3. **Scott**: A visiting author, in town for a book signing and seen near the artifact display

## How to Play

1. **Start the Game**: Run the main application
2. **Enter Your Name**: Provide your detective name when prompted
3. **Investigate**: Use the buttons to:
   - **View Clues**: Discover and review evidence
   - **Question Suspects**: Interview suspects to hear their alibis
   - **Make Accusation**: Choose who you think is guilty
4. **Solve the Case**: Make the correct accusation to win!

## Setup Instructions

### Prerequisites
- Java 11 or higher
- SQLite JDBC driver (automatically downloaded)

### Running the Game

#### Option 1: Using Build Scripts (Recommended)

**Windows:**
1. Run `download_dependencies.bat` to download SQLite JDBC driver
2. Run `build.bat` to compile and start the game

**Linux/Mac:**
1. Run `chmod +x download_dependencies.sh build.sh` to make scripts executable
2. Run `./download_dependencies.sh` to download SQLite JDBC driver
3. Run `./build.sh` to compile and start the game

#### Option 2: Manual Compilation

1. **Download Dependencies**:
   ```bash
   # Windows
   download_dependencies.bat
   
   # Linux/Mac
   ./download_dependencies.sh
   ```

2. **Compile the Project**:
   ```bash
   # Windows
   javac -d bin -cp "src;lib/sqlite-jdbc-3.44.1.0.jar" src/gui/*.java src/game/*.java src/model/*.java src/data/*.java
   
   # Linux/Mac
   javac -d bin -cp "src:lib/sqlite-jdbc-3.44.1.0.jar" src/gui/*.java src/game/*.java src/model/*.java src/data/*.java
   ```

3. **Run the Game**:
   ```bash
   # Windows
   java -cp "bin;lib/sqlite-jdbc-3.44.1.0.jar" gui.MainWindow
   
   # Linux/Mac
   java -cp "bin:lib/sqlite-jdbc-3.44.1.0.jar" gui.MainWindow
   ```

### Alternative: Using an IDE
1. Import the project into your preferred Java IDE (Eclipse, IntelliJ IDEA, NetBeans)
2. Add `lib/sqlite-jdbc-3.44.1.0.jar` to your classpath
3. Run the `MainWindow` class

## Game Mechanics

### Clue Discovery
- Clues are discovered automatically as you investigate
- Each clue provides important information about the case
- Review clues carefully to identify inconsistencies

### Suspect Questioning
- Question each suspect to hear their alibi
- Pay attention to details and inconsistencies
- Some suspects may be more truthful than others

### Making Accusations
- Choose carefully - you only get one chance!
- Consider all the evidence before making your final decision
- The game will tell you if you were correct or not

## Technical Implementation

### Database Schema (SQLite)
- **players**: Stores player profiles and statistics
- **case_progress**: Tracks case investigation progress with difficulty levels
- **suspect_data**: Records suspect information and questioning status

### JDBC Implementation
- Uses PreparedStatement for safe INSERT and SELECT operations
- Proper connection management with try-with-resources
- Foreign key relationships between tables
- Automatic database initialization and table creation

### Key Classes
- **GameManager**: Core game logic and state management
- **MainWindow**: Main application window and event handling
- **Case**: Represents the mystery case with difficulty levels
- **FileManager**: Handles reading story files and saving logs

### Design Patterns
- **MVC Pattern**: Separation of model, view, and controller logic
- **Observer Pattern**: Event handling for user interactions
- **Factory Pattern**: Creating game objects and dialogs

## Future Enhancements

- Multiple cases with different difficulty levels
- Player statistics and achievements
- Sound effects and background music
- More complex investigation mechanics
- Multiplayer support for collaborative solving

## Troubleshooting

### Common Issues
1. **Database Connection Error**: Ensure SQLite JDBC driver is downloaded and in classpath
2. **SQLite Driver Not Found**: Run `download_dependencies.bat` or `download_dependencies.sh` first
3. **File Not Found**: Check that story and clue files exist in correct directories
4. **Compilation Errors**: Verify Java version compatibility (Java 11+ required)

### Getting Help
If you encounter issues, check:
- Java version compatibility
- File permissions for database and log files
- Classpath configuration

## License

This project is created for educational purposes. Feel free to modify and extend the game as needed.

---

**Happy Detective Work!** 🕵️‍♂️ 