# CS 67 Final Project: Chess with Special Effects

A chess game built in Java by Christian, Ben, and Elliott. It plays standard chess and adds extra modes, including pieces with special abilities.

## Team

- Christian
- Ben
- Elliott

## Features

- **Game modes:** Classic, Custom Board (choose the board size and number of pieces), Fog of War, and Random Effects
- **Play options:** Two Player on one screen, or vs Computer (the computer looks one move ahead)
- **Board help:** squares the selected piece can move to are shown in green, and a king in check is shown in red
- **Pawn promotion:** pick a queen, rook, bishop or knight when a pawn reaches the last row
- **Chess clock:** off by default, or 3, 5, 10, 15 or 30 minutes per player
- **Pause menu:** the Pause button or Esc, with Resume, Main Menu and Quit Game
- **Game over menu:** shows who won, with options to return to the menu or quit

### Special Effects

In Random Effects mode, both players get the same set of abilities on their pieces. Effects can be placed randomly or picked by each player, and the opponent's effects can be shown or hidden. Pieces with an effect show a purple dot; hover over it to read what the effect does.

| Effect | What it does |
| --- | --- |
| Knight Blood | Can also move like a knight |
| Pacifist | Cannot capture and cannot be captured |
| Necromancer | After capturing, leaves a new pawn on the square it moved from |
| Explosive | When captured, destroys the capturing piece and every piece next to it (kings are safe) |
| Mimic | Can also move like the last piece its side moved |
| Armored | Survives its first capture by returning to its starting square |

## Tools and Skills

- Java with object-oriented design (inheritance, abstract classes and polymorphism for pieces and effects)
- javax.swing for the user interface
- A simple computer opponent that scores possible moves
- Git and GitHub for teamwork

## Running the Game

Run `src/Main.java` from the project's root folder (the piece images are loaded from `src/gameClasses/gamePieceImages`).

```
javac -d bin -sourcepath src src/Main.java
java -cp bin Main
```

## Project Structure

- `src/Main.java`: starts the program and the start menu
- `src/gameClasses/`: game rules, the board, players, the chess clock and the computer opponent
- `src/gameClasses/pieces/`: each chess piece
- `src/gameClasses/effects/`: the special effects, one file each, plus `effectList` to register them
- `src/ui/`: menus, game windows and the board display

## Future Ideas

Other effects we considered: Death Square, Dice Chess, Wind Gust, Ghost, Vampire, Berserker, Sniper, Bodyguard, Slippery, Martyr, Portal Pair, Magnet, Time Anchor, and a drafting mode where players pick from random mutations. We also discussed a mana or gold ability system and random effects every few turns.
