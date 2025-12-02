# Connect 4: Java Edition (with Advanced AI)

A robust, object-oriented implementation of the classic Connect 4 strategy game built in Java. This project features a polished Swing GUI, a text-based terminal fallback, state persistence (save/load), and a custom "Square Win" rule that adds a new layer of strategic depth.

## 📋 Project Overview (MVP Terms)

This project represents a **Minimum Viable Product (MVP)** for a modernized Connect 4 engine. It distinguishes itself from standard implementations through three core pillars:

1.  **Hybrid Win System (The Value Prop):**
    * We retained the classic "4-in-a-row" logic but introduced a distinct **"Square Win" mechanic**. A square of any size (2x2, 3x3, etc.) where all four corners match is a win. This disrupts standard strategies and prevents the game from being a solved puzzle.

2.  **Scalable Logic Engine (The Model):**
    * The backend `GameState` is built to be dynamic rather than static. It supports variable board sizes, allowing the difficulty to scale from "Beginner" (Standard 7x6) to "Expert" (Massive 21x18) without rewriting core logic.

3.  **Reflex-Based Minimax AI (The Controller):**
    * The AI agent fulfills the "Viable" requirement by offering a genuine challenge. It uses a **Minimax algorithm with Alpha-Beta pruning** to look ahead 4-6 moves, coupled with a "Reflex Layer" that instantly detects and blocks immediate threats.

---

## 🎮 Key Features

### Dual Game Modes
* **Multiplayer (PvP):** Hot-seat multiplayer for two humans.
* **vs. Computer (PvE):** Play against an AI with three distinct personalities.

### The AI Opponent
* **Beginner:** Plays randomly. Good for testing basic mechanics.
* **Intermediate:** A tactical blocker. It prioritizes the center and blocks immediate threats but plays loosely.
* **Expert:** Uses recursive simulation (Minimax) to look moves into the future. It is fully aware of the "Square Win" rule and will aggressively trap the player.

### Visuals & UX
* **Dynamic Rendering:** The board uses `Java 2D` for anti-aliased circles, gradient fills, and dynamic hover effects.
* **Smart Undo:** The Undo system is context-aware. In PvE mode, it rewinds both the computer's move and the player's move to maintain turn continuity.

---

## 🛠 Project Structure

The project follows a modular **MVC (Model-View-Controller)** pattern:

| Component | File | Description |
| :--- | :--- | :--- |
| **View (GUI)** | `Connect4UI.java` | The main entry point. Manages the window, menus, and CardLayout. |
| **View (Render)** | `BoardDrawing.java` | Handles custom painting of the board, pieces, shadows, and mouse interactions. |
| **View (Text)** | `Connect4TextUI.java` | A fully functional text-based interface for terminal play. |
| **Model** | `GameState.java` | Manages the board data, win logic (Linear + Square), and Undo stack. |
| **Model** | `Cell.java` | Represents a single slot on the board (Red, Yellow, Empty). |
| **Controller** | `ComputerAI.java` | The logic brain. Contains the Reflex Layer and Minimax algorithm. |

---

## 🚀 How to Run

### Prerequisites
* Java Development Kit (JDK) 8 or higher.

### Compilation
Navigate to the source folder and compile all java files:
```bash
javac *.java
