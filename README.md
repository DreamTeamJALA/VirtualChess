<br>
<div align="center">
  <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/VirtualchessLogo.png" alt="Virtual Chess Logo" width="900" height=""/>
</div> 


VirtualChess is an interactive software designed to offer a complete chess experience, based on the official rules of FIDE (International Chess Federation). This project seeks to combine intuitive gameplay to meet the needs of players of all levels, from beginners to experts.
## Table of Contents
1. [Features](#-features)
2. [Code Structure](#-code-structure)
3. [Technologies Used](#-technologies-used)
4. [Requirements](#-requirements)
5. [Installation](#-installation)
6. [Usage](#-usage)
    - [Console Mode](#-console-mode)
    - [Graphical User Interface (GUI) Mode](#-graphical-user-interface-gui-mode)
7. [Limitations](#-limitations)
8. [Program View (Console Version)](#-program-view-console-version)
9. [GUI Overview](#-gui-overview)
10. [Special Movements Test Branch](#-special-movements-test-branch)
11. [Contributions](#-contributions)
12. [Authors](#-authors)
13. [Documentation](#-documentation)
14. [Feedback](#-feedback)

## 🖇️ Features
- Implementation of all official chess rules, including:
    - Basic and advanced movements for each chess piece.
    - Special moves such as castling, en passant capture and pawn promotion.
    - Detection of invalid moves, including obstructions by allied pieces.
- Two-player support on the same device.
- **Console Mode**: Displays a board in text format for simple gameplay.
- **Graphical User Interface**:
    - Interactive chessboard with dynamic piece movement built with JavaFX.
    - Move history panel to log players' moves with details.
    - Capture history panel to display captured pieces for both players.
    - Game messages panel for real-time notifications.
    - Timer for tracking each player's remaining time.
    - Game menu with options to restart, end the game, or set up special move scenarios.
    - Dynamic updates to the board reflecting each player's moves.
    - Error messages displayed for invalid moves.
- Ability to play in console or GUI mode.
- Special test branch for demonstrating unique chess scenarios in console mode (e.g., stalemate, checkmate, repetition draw).

## 🛠️ Technologies Used
- **Java 17**: Core programming language.
- **JavaFX**: For GUI development.
- **Maven**: For dependency and build management.
- **Git**: Version control.
- **Css**: Also for GUI development.

## 📁 Code Structure
The project has the following file structure:
```bash
    developernautas/
    ├── VirtualChess/
    │   └──  src/
    │       └── main/
    │           ├── java/
    │           │   └── com/
    │           │       └── example/
    │           │           └── virtualchess/
    │           │               ├── Main.java
    │           │               └── Board.java
    │           │               ├── HelloApplication.java
    │           │               └── HelloController.java
    │           │               └── Piece.java
    │           │               └── Pieces # King.java, Bishop.java, etc
    │           │               └── MoveResult.java
    │           └── resources/
    │               └── com/
    │                   └── example/
    │                       └── virtualchess/
    │                           ├── images/
    │                           ├── video/
    │                           └── styles.css
    └── README.md
```
### Explanation of Files:
- **Main.java:** The entry point of the application. It initializes the game, setting up the board and starting the game loop.
- **Board.java:** Responsible for managing the chessboard, including creating the initial layout, handling piece movement, and updating the game state.
- **HelloApplication.java:** Initializes the JavaFX application, including loading the UI elements and starting the graphical interface.
- **HelloController.java:** Handles the interaction between the UI and the game logic. It listens for user input and updates the game state accordingly.
- **Piece.java:** The base class for all chess pieces. It defines properties like color and position, and contains methods for common actions like moving.
- **Pieces (e.g. King.java, Bishop.java, etc.):** Specific classes for each type of chess piece. Each class defines the movement rules and special actions for that piece.
- **MoveResult.java:** Represents the result of a move, encapsulating information about whether the move was valid, if it placed the king in check, or if it resulted in checkmate.
- **images/:** Contains all images used in the game, such as icons for each chess piece.
- **video/:** Directory that may contain video assets related to the game (if applicable).
- **styles.css:** Contains the styles for the graphical user interface, defining the look and feel of the game board, buttons, and other elements.

## ⚙️ Requirements

- **Java 17 or higher.**
    - Check your Java version by running:
       ```bash
       java -version
      ```
    - If you do not have Java installed, you can download it from [Java SE 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html).
    - After installation, set up the **environment variables**:
      1. Add the Java installation directory and its `bin` folder to the `PATH`.
      2. Verify the setup by running the command again to check the version.
    <br><br>
  
- **A Java-compatible IDE**
    - Use an IDE such as **IntelliJ IDEA**, Eclipse, or NetBeans.
        > 📌 _We recommend **IntelliJ IDEA** as the software was developed in it, and instructions are tailored for this IDE._
    - Download IntelliJ IDEA from [this link](https://www.jetbrains.com/idea/download/?section=windows).

## 💽 Installation

1. **Clone the repository**
    - Open your terminal and execute the following command:
   ```bash
   git clone https://gitlab.com/jala-university1/cohort-4/oficial-es-desarrollo-de-software-1-iso-115-grupo-a/secci-n-b/developernautas.git
    ```
   
2. **Import the project into your IDE**
    - Open your preferred IDE.
    - Select the option to import or open an existing project.
    - Navigate to the folder where you cloned the repository and select the project.

3. **Load the project for the first time**
    - If this is your first time opening the project, click on "Load" in the dialog box that appears in the IDE.
        <div align="left">
          <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/loadMaven.png" alt="Load Maven" width=""/>
        </div>
    - If the project does not open correctly or the dialog does not appear, try reopening it and select the **VirtualChess folder** to ensure it loads properly with Maven and JavaFX.

4. **Configure and build the project**
    - Configure the Java 17 SDK in your project options if necessary.
    - Ensure the project compiles without errors by running the following command from the `VirtualChess` directory:
      - On Windows, use the Maven wrapper with:
        ```bash
        .\mvnw.cmd compile
        ```
      - On Linux or Mac, use:
        ```bash
        ./mvnw compile
        ```

## 🔌 Usage
You can now run the program in two modes:

### 🔲 Console Mode:
1. **Run the program**
    - In your IDE, locate the `Main` class in the main package.
      ```bash
      📂 VirtualChess/src/main/java/com/example/virtualchess/Main.java
        ```
    - Run the `Main` class. This will launch the game on the console.

2. **How to play**
    - The program will display the chessboard on the console.
    - You will be asked to enter the position of the piece you want to move and then the destination position.
    - Positions must be entered in algebraic notation (e.g. e2, e4).

3. **Turns**
    - The game always starts with White.
    - The game alternates turns between the player with the white pieces and the player with the black pieces.
    - You can only move pieces of the color that corresponds to you on your turn.

### 🔳 Graphical User Interface (GUI) Mode:
1. **Run the program**
    - In your IDE, locate the `HelloApplication` class in the main package
        ```bash
        📂 VirtualChess/src/main/java/com/example/virtualchess/HelloApplication.java
        ```
    - Run the `HelloApplication` class to launch the graphical version of the game.

    > 💡 _Alternatively, you can run the program directly from the terminal._ 
    - Make sure you're in the `VirtualChess` directory, and
    then execute one of the following commands:
      - On Windows:
          ```bash
          .\mvnw.cmd javafx:run
          ```
      - On Linux or Mac:
        ```bash
        ./mvnw javafx:run
        ```
2. **How to play**
    - The program will run the game's graphical interface
    - A **timer configuration dialog** will appear, allowing you to set the total time each player has to complete their moves:
        - Select the desired time from the options for each player.
        - Select the **"No limit"** option if you prefer not to use a timer. <br><br>
          <div align="left">
              <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/timerDialog.png" alt="Timer Dialog" width="600" height=""/>
          </div> <br>
        - Once the timer is configured, click **"Ok"** to initialize the chessboard and begin the game.
    - Use the GUI to interact with the board:
        - Interact directly with the board using your mouse.
        - Click on a piece to select it.
        - Click on the destination square to make your move.
    - The interface validates moves and updates the board dynamically.
    - Invalid moves trigger an error message with feedback.
    - Use the **Move History** and **Capture History** panels to track progress.
    - Pay attention to the **Game Messages** panel for notifications about checks or special moves.
    - Use the **Game Menu** options to restart, end the game, or explore special moves.
    > 📌 _To better understand how to interact with the game, you can refer to the **User Guide** available in the **Game Menu** section._

3. **Turns**
    - The game always starts with White.
    - The game alternates turns between the player with the white pieces and the player with the black pieces.
    - You can only move pieces of the color that corresponds to you on your turn.
    - If you did not choose the **Unlimited Timer** option, the timer will count down during your turn until you complete a legal move.

## 🚫 Limitations
While this chess game provides a functional and engaging experience, there are some limitations to keep in mind:

1. **No Online or Cross-Device Play:** The game does not support playing against another opponent online or from different devices. It is designed for two players to take turns on the same device, controlling both sides alternately. 
    <br><br>
2. **No AI Opponent:** Currently, there is no artificial intelligence (AI) implemented to allow the player to face an automatic opponent. The game is only suitable for two players controlling both sides manually.
   <br><br>
3. **No Customizable Boards or Visual Styles:** The graphical design is static, with a single style of board and pieces. There is no option to customize the board or change the visual theme.
   <br><br>
4. **No Save Progress Feature:** The game does not allow saving the state of an ongoing game or resuming it later. If the game or application is closed, all progress will be lost.
   <br><br>

## 🕹️ Program View (Console Version)
- When you run the program from the `Main` class, you
  will see the chessboard initialized in its standard
  configuration. The position of each square on the board
  is represented using algebraic notation (e.g., e2, e4).
   ```bash
     a b c d e f g h
   8 r n b q k b n r
   7 p p p p p p p p
   6 - - - - - - - -
   5 - - - - - - - -
   4 - - - - - - - -
   3 - - - - - - - -
   2 P P P P P P P P
   1 R N B Q K B N R
   Enter the position of the piece to move (e.g., e2):
   ```
  ### Piece Notation:
    - r: rook
    - n: knight
    - b: bishop
    - q: queen
    - k: king
    - p: pawn
    - P: white pawn
    - R: white rook
    - N: white knight
    - B: white bishop
    - Q: white queen
    - K: white king
### Gameplay
- **Starting the game:**
  The chessboard will display in the console. You can interact with the game by entering the source position of the piece you want to move and its destination position in algebraic notation (e.g., e2 and e4).


- **Valid move example:**
  If your move is valid, the chessboard will automatically update and display a message like the following:
    ```bash
    Enter the position of the piece to move (e.g., e2): e2
    Enter the destination position (e.g., e4): e4
    Valid move.
      a b c d e f g h
    8 r n b q k b n r
    7 p p p p p p p p
    6 - - - - - - - -
    5 - - - - - - - -
    4 - - - - P - - -
    3 - - - - - - - -
    2 P P P P - P P P
    1 R N B Q K B N R  
    ```
  _In this case, the pawn on e2 moved to e4 successfully. The piece has moved according to chess rules, and the board reflects the change._


- **Invalid move example:**
  If your move is invalid, you will receive a message and be prompted to try again, as shown below.
   ```bash
  Enter the position of the piece to move (e.g., e2): d1
   Enter the destination position (e.g., e4): d5
   Invalid move.
     a b c d e f g h
   8 r n b q k b n r
   7 p p p p p p p p
   6 - - - - - - - -
   5 - - - - - - - -
   4 - - - - P - - -
   3 - - - - - - - -
   2 P P P P - P P P
   1 R N B Q K B N R 
  Enter the position of the piece to move (e.g., e2):
  ```
  _In this case, an attempt was made to move the queen from d1 to d5, which is an invalid move because the queen cannot jump over other pieces. The program will prompt you to enter another move._


- **Empty square example:**
  If you attempt to move a piece from an empty square, the program will notify you with an error message.
  It will also ask you to enter another location again as shown below:
   ```bash
   Enter the position of the piece to move (e.g., e2): d3
   Enter the destination position (e.g., e4): d4
   There is no piece at the selected position.
     a b c d e f g h
   8 r n b q k b n r
   7 p p p p p p p p
   6 - - - - - - - -
   5 - - - - - - - -
   4 - - - - P - - -
   3 - - - - - - - -
   2 P P P P - P P P
   1 R N B Q K B N R
   Enter the position of the piece to move (e.g., e2): 
    ```
  _In this case, there is no piece at d3, so the program will prompt you to choose a valid position with a piece that can be moved._


- This intuitive feedback system ensures that you are always informed of the validity of your moves while playing.

## 🎮 GUI Overview
The Graphical User Interface (GUI) enhances the chess experience 
with an interactive and visually appealing interface. After 
launching the program from the `HelloApplication` class and set the timer, the game 
will be presented in a GUI format. Here’s what users can expect:
<div align="center">
    <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/ChessBoardGUI.png" alt="ChessBoard GUI" width="600" height=""/>
</div>

### Piece Representation:
- The chess pieces are displayed using Unicode symbols, with a difference in how the pieces of each color are visualized:

    <div align="center">
  
    | Piece  | White | Black |
    |--------|-------|-------|
    | Pawn   | ♟     | ♙     |
    | Rook   | ♜     | ♖     |
    | Knight | ♞     | ♘     |
    | Bishop | ♝     | ♗     | 
    | Queen  | ♛     | ♕     | 
    | King   | ♚     | ♔     |

    </div>


> 📝 **_NOTE_:** <br>
> _In the implementation, white pieces are shown with a dark tint on the white panel to differentiate them, while black pieces are rendered as transparent or lighter on the black panel. This behavior is a result of how the code determines and renders the Unicode symbols for the pieces._

### Main Screen Layout:
1. **Chessboard**: 
    - The interactive chessboard is the central part, where you can click to select and move pieces.
    - Each piece is represented by its corresponding Unicode symbol and can be moved by clicking on the piece and then selecting the destination square. 
    <br><br>
   <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/ChessBoardPlay2.png" alt="ChessBoard Play" width="600" height=""/>
   </div>

2. **Move History Panel**:
    - Located on the side of the chessboard, this panel records the moves made by both players during the game.
    - Each move is displayed in a list, showing:
      - The color of the player making the move (White or Black).
      - The piece type (e.g., Queen, Knight).
      - The source and destination positions (e.g., "White Queen: d1 to h5"). <br> <br>
      <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/moveHistoryPanel.png" alt="Move History Panel" width="237" height="361"/>
      </div> <br>

3. **Capture History Panel**:
    - This panel is split into two sections: **White** and **Black**.
    - Displays the pieces captured by each player during the game.
    - It logs the pieces captured by each player. For example, if White captures a Black knight, it will be shown in the Black section under the Captured Pieces list. <br> <br>
      <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/captureHistoryPanel.png" alt="Capture History Panel" width="" height=""/>
      </div> <br>
   
4. **Game Messages Panel**:
    - A dynamic panel at the bottom side of the window that displays important game notifications, such as:
      - "Check!"
      - "En passant move performed."
      - "Pawn promoted to Queen." <br> <br>
        <div align="center">
            <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/gameMessagesPanel.png" alt="Game Messages Panel" width="" height=""/>
        </div> <br>
    - **Invalid Move Alerts**: If a player makes an invalid move, it is displayed in a pop-up alert window with a generic message: <br> <br>
        <div align="center">
            <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/invalidMove.png" alt="Invalid Move Dialog" width="" height=""/>
        </div> <br>
   
5. **Timer**:
   - Positioned below the chessboard, the timer displays the remaining time for each player to make their move. 
   - The clock starts as soon as the game begins and counts down for each player’s turn. <br><br>
    <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/timer.png" alt="Timer" width="" height=""/>
    </div> <br>
   
   - If the timer reaches zero, the game ends in a time-forfeit situation, and the other player wins. <br><br>
    <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/timeOut.png" alt="Timer Out Dialog" width="" height=""/>
    </div> <br>
   
6. **Game Menu Panel**:
    - Located on the bottom side of the window,, the menu panel contains the following options: <br> <br>
    <div align="center">
        <img src="VirtualChess/src/main/resources/com/example/virtualchess/images/menuGamePanel.jpeg" alt="Menu Game Panel" width="" height=""/>
    </div> <br>
   
      - **Restart:** Resets the game to its initial state, including the chessboard, captured pieces, move history, and timer.
      - **End Game:** Ends the current game and closes the application.
      - **Special Moves:** Provides sub-options that allows players to set up specific scenarios for:
          - En Passant (capture).
          - Castling (short or long).
          - Pawn Promotion (promoting a pawn to a queen, rook, bishop, or knight). 
          > 📌 _Selecting one of these options will configure the board to demonstrate the chosen special move scenario._
      - **User guide:** Opens a user manual to help players better understand the game mechanics and features.

## 🔎 Special Movements Test Branch
This branch allows you to test special chess movements such as castling, en passant capture, pawn promotion, and other scenarios directly. It provides a way to demonstrate and test these specific cases without needing to play through the game up to those scenarios.

### How to use this branch:
1. Switch to the branch:
    ```bash 
      git checkout 164-creation-of-swich-case-for-demonstrations-of-special-movements
   ```
2. Run the program as usual from the `Main` class.
3. **Access specific scenarios** directly by entering the following commands when prompted:
    - **Castling:** Set up a scenario where both white and black can perform castling moves.
    - **Fifty-Move Rule:** Test the scenario where 50 moves have been made without a capture or pawn move.
    - **En Passant:** Set up a scenario for demonstrating the en passant move.
    - **Pawn Promotion:** Test the promotion of a pawn to another piece (e.g., queen).
    - **Check:** A scenario where the white king is about to be in check.
    - **Checkmate:** A scenario where the black king is about to be checkmated.
    - **Stalemate:** Test a situation where the black king is in a stalemate.
    - **Repetition Draw:** A scenario demonstrating the repetition rule where the same moves have been made multiple times.
    - **Insufficient Material:** Set up a game where insufficient material is left to checkmate.

### Example Usage:
- When prompted by the program, type one of the following commands to test a specific scenario:
    - `castling`
    - `fifty-move`
    - `en-passant`
    - `pawn-promotion`
    - `check`
    - `checkmate`
    - `stalemate`
    - `repetition-draw`
    - `insufficient-material`


- For example, typing `castling` will set up a board where both players can demonstrate castling moves, as shown below.
    ```bash 
    Enter the position of the piece to move (e.g., e2): castling
    Configured castling scenario. The white king can do a long castling. The black king can make a short castling.
    
    a b c d e f g h
    8 - - - - k - - r
    7 - - - - - - - -
    6 - - - - - - - -
    5 - - - - - - Q -
    4 - - - - - - - -
    3 - - - - - - - -
    2 - - - - - - - -
    1 R - - - K - - -
    Turn for white.
    Enter the position of the piece to move (e.g., e2):
  ```

## 📁 Contributions
Contributions are welcome! If you would like to contribute to this project, please follow these steps:

1. Create a new branch for your changes:
    ```bash
    git checkout -b your-branch-name 
   ```
2. Make your changes and commit them.
3. Push your changes to the repository:
    ```bash 
    git push 
   ```
4. Open a **Merge Request** in GitLab to review your changes.

## 👥 Authors

- [@JorgeMagne](https://gitlab.com/JorgeMagne)
- [@leoSan2024](https://gitlab.com/leoSan2024)
- [@alondraSQ](https://gitlab.com/alondraSQ)
- [@seika.castellon0724](https://gitlab.com/seika.castellon0724)
- [@AlanArgote-Jala](https://gitlab.com/AlanArgote-Jala)
- [@70Samuel78](https://gitlab.com/70Samuel78)

## 🗒️ Documentation

- [Project Documentation](https://magenta-band-385.notion.site/Documentaci-n-del-Proyecto-Virtual-Chess-By-Developernautas-1562bd2f3fde8095a29cfa74791a0f92?pvs=4) <br>
- [Presentation Virtualchess Game](https://www.canva.com/design/DAGYdw2lI4A/7zB1INtCm0vQq-Ixb7Q-Bw/view?utm_content=DAGYdw2lI4A&utm_campaign=designshare&utm_medium=link&utm_source=editor) <br>
- [VirtualChess User guide](https://www.canva.com/design/DAGYulalFAk/uD74cOO-oNBylAtMPYpSQA/view?utm_content=DAGYulalFAk&utm_campaign=designshare&utm_medium=link&utm_source=editor)

## 💬 Feedback

If you have any feedback, please reach out to us using [this form](https://forms.gle/2WqkJmrjfsSFynqn8).
