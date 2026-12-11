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
- 🖱️ **Click to move** – select your piece and the squares light up: yellow = selected,
  green = allowed move, red = capture, blue = last move, red king = check. Click the target and
  the piece hops there
- 📊 **Scoreboard** – while you stand at a big board, a small display shows whose turn it is and
  the captured pieces (with material advantage such as "+3")
- 📜 **All official rules** – legal moves, captures, check, checkmate, stalemate, castling,
  en passant, pawn promotion (choose the piece in a menu), 50-move rule, insufficient material
- 💬 **Messages** – whose turn it is (action bar), "Check!", "Checkmate – White wins!"
- 🧩 **Mini Chessboard** – craftable 1-block board with mini pieces; right-click switches the
  camera to a top-down view where you play with the mouse
  - turns automatically: if you play Black, Black is at the bottom
  - **3D or 2D view** – the 2D view is a flat board with pixel icons drawn from the mod's own
    piece models; your choice is remembered
  - **sidebar** with both players, whose turn it is, captured pieces and material advantage,
    a scrollable move list in chess notation (e4, Nf3, O-O …), "Check!" and the result
- 🤝 **Offer a draw** – the opponent can accept it from the menu
- 🔒 **Server-authoritative** – the server validates every move; pieces can't be moved by the
  wrong player, pushed or destroyed
- 💾 **Saved with the world** – games continue after closing and reopening the world
- 🌍 English and German – follows your game language
- 🎨 Custom voxel piece models (pawn, rook, knight, bishop, queen and a matching king)

| Selected piece and allowed moves | Team menu |
|---|---|
| ![Highlights](screenshots/big-board-highlights.png) | ![Team menu](screenshots/team-menu.png) |
| **Checkmate (with scoreboard)** | **Mini Chessboard – 3D view** |
| ![Checkmate](screenshots/checkmate.png) | ![Mini board 3D](screenshots/mini-board-3d.png) |
| **Mini Chessboard – 2D view** | **Playing Black (board turned)** |
| ![Mini board 2D](screenshots/mini-board-2d.png) | ![Black view](screenshots/mini-board-black-view.png) |
| **Sidebar after a draw by agreement** | |
| ![Sidebar](screenshots/sidebar.png) | |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) (≥ 0.20.1) for **Minecraft 26.3**.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3 into your `mods` folder.
3. Put `LuckyChess-1.1.0+mc26.3.jar` into your `mods` folder.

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
4. **Sneak + right-click** opens the menu at any time (e.g. *Restart game*, *Resign* or
   *Offer draw*).
5. Breaking (or blowing up) a concrete block of the board removes the pieces and ends the game.

## Mini Chessboard

Crafting recipe (crafting table):

```
W B W      W = White Concrete
B S B      B = Black Concrete
W B W      S = Stick
```

- Place it – White sits on the side you placed it from.
- **Right-click** → top-down view. Buttons are on the left (join a team, resign, offer draw,
  restart, 2D/3D view, exit), the scoreboard and move list on the right.
- **Left-click** your piece, then the target square. The mouse wheel zooms (3D) or scrolls the
  move list when the mouse is over the sidebar.
- The 2D/3D choice is stored in `config/luckychess-client.properties`.
- **ESC** or **Shift** leaves the view.

## Known limitations

- A board built only with commands (`/fill`, `/setblock`) is **not** detected – the last block
  must be placed by a player (Fabric API has no general "block placed" event, so detection hooks
  into placing a block item).
- **Threefold repetition** is not implemented as a draw rule.
- There is no chess clock and no undo.

## Building from source

```
gradlew build
```

The jar ends up in `build/libs/`. Requires JDK 25.

`gradlew runClientGameTest` starts Minecraft and plays through the mod automatically (board
detection by a real right-click, team menu, highlights appearing and disappearing, moves,
checkmate, move list, Mini Chessboard with mouse clicks in 3D and 2D, the turned board for Black,
draw offer, save & reload, destroying the board) and stores screenshots in
`build/run/clientGameTest/screenshots/`. Note: this accepts the Minecraft EULA for the test run.

Piece models: `models/original/` are the original Blockbench files, `models/*.bbmodel` the
cleaned-up versions (incl. the king). `tools/convert_models.py` turns them into the Java entity
models, `tools/make_textures.py` and `tools/make_icon.py` generate textures and the icon,
`tools/make_icons.py` the 2D piece icons (straight from the voxel models).

## Changelog

### 1.1.0
- **Big board:** the particle markers (which flickered and sometimes stayed behind or showed up
  on the wrong square) are replaced by glowing square overlays – yellow = selected, green = move,
  red = capture, blue = last move, red = king in check. They vanish in the same frame you
  deselect or move. The selected piece gets a yellow outline.
- **Pieces easier to read:** dark outline around white pieces, light outline around black ones;
  slightly stronger colors; bigger pieces on the Mini Chessboard, whose squares now use mid wood
  tones so both colors stand out.
- **Mini Chessboard view:** your own player no longer blocks the board; the board turns
  automatically for Black; new **2D view** with pixel icons made from the mod's own models
  (setting is saved); the camera distance adapts so the board fits between the panels.
- **Sidebar:** players, whose turn it is, captured pieces with material advantage, scrollable
  move list in standard notation, check/draw-offer/result messages.
- **Offer draw** (Mini Chessboard and big board menu); small scoreboard on screen at big boards.
- **Performance:** board state is only sent to nearby players when something changes (instead
  of particle packets every 6 ticks); highlights are computed once per change; piece entities
  are checked every 2 s instead of every 0.5 s.
- The "Flip board" button is gone (the board turns by itself).

### 1.0.0
- First release.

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
  *Weiß beitreten* / *Schwarz beitreten*. Eigene Figur anklicken (gelb), grünes Feld anklicken
  (rot = schlagen, blau = letzter Zug). Schleichen + Rechtsklick öffnet das Menü (Neustart,
  Aufgeben, Remis anbieten). Betonblock abbauen beendet das Spiel.
- **Mini-Schachbrett:** Rezept siehe oben (weißer/schwarzer Beton im Schachmuster, Stock in der
  Mitte). Rechtsklick → Draufsicht, mit der Maus spielen, ESC oder Shift zum Verlassen.
  Das Brett dreht sich automatisch (Schwarz unten, wenn du Schwarz spielst). Umschaltbar
  zwischen 3D- und 2D-Ansicht; rechts eine Leiste mit Spielern, geschlagenen Figuren,
  Materialvorteil und Zugliste.
- **Sprache:** Englisch und Deutsch, je nach eingestellter Spielsprache.
- **Regeln:** alle echten Schachregeln inkl. Rochade, En passant, Umwandlung, Schach, Matt, Patt.
- **Einschränkungen:** Ein nur per `/fill` gebautes Brett wird nicht erkannt; keine dreifache
  Stellungswiederholung.
- Diese Mod wurde mit Hilfe von KI (**Claude Code**) programmiert.
