# LuckyChess

**Real chess in Minecraft.** Build an 8×8 board from white and black concrete and all 32 pieces
appear, ready to play. Or craft a small **Mini Chessboard** that you play from a top-down view
with your mouse. Fabric mod for **Minecraft Java 26.3**, multiplayer-ready.

![Big concrete board](screenshots/big-board.png)

## Features

- ♟️ **Build your own board** – place an 8×8 checkerboard of white and black concrete; the mod
  detects it as soon as the last block is placed and spawns all pieces (with particles and sound)
- 👥 **Teams** – right-click a piece or the board: *Join White* / *Join Black* (one player per
  color; one player may take both colors to play alone)
- 🖱️ **Click to move** – select your piece, allowed squares are marked with particles
  (green = move, red = capture), click the target and the piece hops there
- 📜 **All official rules** – legal moves, captures, check, checkmate, stalemate, castling,
  en passant, pawn promotion (choose the piece in a menu), 50-move rule, insufficient material
- 💬 **Messages** – whose turn it is (action bar), "Check!", "Checkmate – White wins!"
- 🧩 **Mini Chessboard** – craftable 1-block board with mini pieces; right-click switches the
  camera to a top-down view where you play with the mouse
- 🔒 **Server-authoritative** – the server validates every move; pieces can't be moved by the
  wrong player, pushed or destroyed
- 💾 **Saved with the world** – games continue after closing and reopening the world
- 🌍 English and German – follows your game language
- 🎨 Custom voxel piece models (pawn, rook, knight, bishop, queen and a matching king)

| Selecting a piece | Team menu |
|---|---|
| ![Selection](screenshots/move-selection.png) | ![Team menu](screenshots/team-menu.png) |
| **Checkmate** | **Mini Chessboard (top-down view)** |
| ![Checkmate](screenshots/checkmate.png) | ![Mini board](screenshots/mini-board-top-view.png) |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) (≥ 0.20.1) for **Minecraft 26.3**.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3 into your `mods` folder.
3. Put `LuckyChess-1.0.0+mc26.3.jar` into your `mods` folder.

Install it on the **client and the server** (both are required). Java 25 is needed, like for
Minecraft 26.3 itself.

## Building a board

1. Place 64 blocks of **white and black concrete** in an alternating 8×8 pattern, all at the
   same height – just like a real chessboard.
2. When the last block is placed by hand, the board is detected and the pieces appear.
   White gets the side closer to the player who placed the last block; square a1 (front left
   from White's view) is always dark, as on a real board.
3. Right-click a piece or the board to open the team menu. When both colors are taken, the game
   starts and **White moves first**.
4. **Sneak + right-click** opens the menu at any time (e.g. *Restart game* or *Resign*).
5. Breaking (or blowing up) a concrete block of the board removes the pieces and ends the game.

## Mini Chessboard

Crafting recipe (crafting table):

```
W B W      W = White Concrete
B S B      B = Black Concrete
W B W      S = Stick
```

- Place it – White sits on the side you placed it from.
- **Right-click** → top-down view. Team buttons are on the left.
- **Left-click** your piece, then the target square. Mouse wheel zooms.
- **ESC** or **Shift** leaves the view.

## Known limitations

- A board built only with commands (`/fill`, `/setblock`) is **not** detected – the last block
  must be placed by a player (Fabric API has no general "block placed" event, so detection hooks
  into placing a block item).
- **Threefold repetition** is not implemented as a draw rule.
- There is no chess clock and no move history/undo.

## Building from source

```
gradlew build
```

The jar ends up in `build/libs/`. Requires JDK 25.

`gradlew runClientGameTest` starts Minecraft and plays through the mod automatically (board
detection by a real right-click, team menu, moves, checkmate, Mini Chessboard with mouse clicks,
save & reload, destroying the board) and stores screenshots in
`build/run/clientGameTest/screenshots/`. Note: this accepts the Minecraft EULA for the test run.

Piece models: `models/original/` are the original Blockbench files, `models/*.bbmodel` the
cleaned-up versions (incl. the king). `tools/convert_models.py` turns them into the Java entity
models, `tools/make_textures.py` and `tools/make_icon.py` generate textures and the icon.

## AI notice

This mod was programmed with the help of AI (**Claude Code** by Anthropic). The piece models
are based on my own Blockbench models.

## License

[MIT](LICENSE)

---

## Deutsch (kurz)

**LuckyChess** bringt echtes Schach nach Minecraft 26.3 (Fabric).

- **Installation:** Fabric Loader + Fabric API für 26.3, die Mod auf **Client und Server** in
  den `mods`-Ordner legen.
- **Großes Brett:** 8×8 Felder abwechselnd aus weißem und schwarzem Beton bauen – beim letzten
  von Hand gesetzten Block erscheinen alle Figuren. Rechtsklick auf Figur oder Brett →
  *Weiß beitreten* / *Schwarz beitreten*. Eigene Figur anklicken, grünes Feld anklicken.
  Schleichen + Rechtsklick öffnet das Menü (Neustart, Aufgeben). Betonblock abbauen beendet das Spiel.
- **Mini-Schachbrett:** Rezept siehe oben (weißer/schwarzer Beton im Schachmuster, Stock in der
  Mitte). Rechtsklick → Draufsicht, mit der Maus spielen, ESC oder Shift zum Verlassen.
- **Sprache:** Englisch und Deutsch, je nach eingestellter Spielsprache.
- **Regeln:** alle echten Schachregeln inkl. Rochade, En passant, Umwandlung, Schach, Matt, Patt.
- **Einschränkungen:** Ein nur per `/fill` gebautes Brett wird nicht erkannt; keine dreifache
  Stellungswiederholung.
- Diese Mod wurde mit Hilfe von KI (**Claude Code**) programmiert.
