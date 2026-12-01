# Arcade
One menu to pick a game, made with this engine. It contains [Reversi](../reversi/README.md) and [Tic-tac-toe](../tictactoe/README.md).

## Running
```bash
mvn clean package -pl games/arcade -am
java -jar games/arcade/target/arcade.jar
```

On macOS, add `-XstartOnFirstThread`:
```bash
java -XstartOnFirstThread -jar games/arcade/target/arcade.jar
```

The arcade bundles both games, so one jar is enough. The games still build and run on their own.

## How to use
- Choose a game, or QUIT to close the arcade.
- In the main menu of a game, BACK or Esc returns to the arcade. Everywhere else Esc works like in the game itself.
- Name and server address are saved per game.

## How it works
- `Arcade` starts the engine with the same window setup as the games and opens `GameSelectScene`.
- `GameSelectScene` is the menu. It slides in and out like the menus of the games, and uses its own copy of the base scene, background, font and textures.
- A game gets a `Runnable returnToSelector` through its `MainMenuScene` and passes it on to every scene that can lead back to that menu. The game's main menu runs it from BACK, after its own slide out.
- Without that `Runnable` a game behaves exactly as before: no BACK button, QUIT GAME instead.

## Project structure
- `Arcade.java`: entry point
- `BackgroundRenderer.java`: animated background, same as in the games
- `scenes/BaseScene.java`: cursor, buttons, slide animations and text helpers, same as in the games
- `scenes/GameSelectScene.java`: the game menu
- `src/main/resources/games/arcade/`: fonts, shaders and textures, in a folder that matches the package

## Adding a game
1. Add the module to `<dependencyManagement>` in the root `pom.xml` and as a dependency in `games/arcade/pom.xml`.
2. Give its `MainMenuScene` a constructor with a `Runnable returnToSelector`, and pass it on like Reversi and Tic-tac-toe do. In the game, `exit(returnToSelector)` in `MenuScene` leaves with the slide out.
3. Start every asset key with the name of the game, like `reversi.board`. All games share one `AssetManager`, so keys without a prefix can clash.
4. Add a button to `GameSelectScene` that calls `exitTo` and opens the main menu of the game. The layout fits about six buttons.
