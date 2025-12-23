# Java Swing Chess

A fully functional, rule-abiding Chess game built entirely in Java using the Swing framework. This project demonstrates Object-Oriented Design principles, complex state management, and custom UI rendering without reliance on external assets.

## 🎮 Features

* **Complete Move Validation:** Pieces can only move according to legal chess patterns.
* **Special Moves:** Includes **Castling** (Kingside & Queenside) and **Pawn Promotion** (auto-promotes to Queen).
* **Game State Detection:** Automatically detects **Check**, **Checkmate**, and **Stalemate**.
* **Path Blocking:** Sliding pieces (Rook, Bishop, Queen) cannot jump over others; collision detection is fully implemented.
* **Integrated Chess Clock:** Selectable time controls (Bullet 1m, Blitz 5m, Rapid 10m) with automatic flag-fall (time-out) detection.
* **Visual Move Hints:** Highlights selected pieces (Yellow) and valid target squares (Green).
* **Asset-Free Rendering:** Uses Unicode characters (e.g., ♚, ♞) for pieces, making the application lightweight and easy to run.

## 🚀 Getting Started

### Prerequisites
* **Java Development Kit (JDK) 8 or higher**.
    * Verify installation by typing `java -version` in your terminal.

### Installation & Running
1.  **Clone the repository** (or download the source code):
    ```bash
    git clone [https://github.com/your-username/java-swing-chess.git](https://github.com/your-username/java-swing-chess.git)
    cd java-swing-chess
    ```

2.  **Compile the code**:
    ```bash
    javac ChessGame.java
    ```

3.  **Run the game**:
    ```bash
    java ChessGame
    ```

## 🕹️ How to Play

1.  **Select Time Control:** Upon launching, a dialog will ask you to choose a time limit (1, 5, or 10 minutes).
2.  **Move Pieces:**
    * **Click** a piece to select it (it will turn **Yellow**).
    * **Click** a valid destination square (valid moves are highlighted **Green**).
3.  **Castling:** To castle, select your King and click the square **two steps** to the left or right. The Rook will automatically jump over.
4.  **Winning:** Checkmate your opponent or wait for their time to run out!

## 📂 Project Structure

The application is contained within a single file (`ChessGame.java`) for simplicity, but is logically structured into three layers:

* **`ChessGame` (Main Class):** Manages the application window, game timer, turn switching, and global game state (Checkmate/Stalemate logic).
* **`BoardPanel` (UI Layer):** Handles the graphical rendering of the 8x8 grid and processes mouse clicks.
* **`Piece` & Subclasses (Logic Layer):** An abstract base class with concrete implementations for `King`, `Queen`, `Rook`, `Bishop`, `Knight`, and `Pawn`. Each class defines its own movement rules using the `isValidPattern()` method.
