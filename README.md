# LuckyChess

**Real chess in Minecraft.** Build an 8×8 board from two colors of concrete and all 32 pieces
appear, ready to play. Or craft a small **Mini Chessboard** that you play from a top-down view
with your mouse. No one to play with? Challenge a **Minecraft monster** – from a clumsy Zombie
to the Wither boss. Fabric mod for **Minecraft Java 26.3**, multiplayer-ready.

![Big concrete board](screenshots/big-board.png)

## Features

- ♟️ **Build your own board** – place an 8×8 checkerboard of **any two colors** of concrete,
  e.g. white + black, red + yellow or light blue + purple; the mod
  detects it as soon as the last block is placed and spawns all pieces (with particles and sound)
- 👥 **Teams** – right-click a piece or the board: *Join White* / *Join Black* (one player per
  color; one player may take both colors to play alone)
- 🖱️ **Click to move** – select your piece and the squares light up: yellow = selected,
  green = allowed move, red = capture, blue = last move, red king = check. Click the target and
  the piece hops there
- 📊 **Scoreboard** – while you stand at a big board, a small display shows whose turn it is and
  the captured pieces (with material advantage such as "+3")
- 📜 **All official rules** – legal moves, captures, check, checkmate, stalemate, castling,
  en passant, pawn promotion (choose the piece in a menu), 50-move rule, threefold repetition,
  insufficient material
- 💬 **Messages** – whose turn it is (action bar), "Check!", "Checkmate – White wins!"
- 🧩 **Mini Chessboard** – craftable 1-block board with mini pieces; right-click switches the
  camera to a top-down view where you play with the mouse
  - turns automatically: if you play Black, Black is at the bottom
  - **3D or 2D view** – the 2D view is a flat board with pixel icons drawn from the mod's own
    piece models; your choice is remembered
  - **sidebar** with both players, whose turn it is, captured pieces and material advantage,
    a scrollable move list in chess notation (e4, Nf3, O-O …), "Check!" and the result
- 🖌️ **8 board styles** – Classic, Wood, Marble, Tournament, Ice, Nether, End and Ocean, for the
  2D view (button in the sidebar, remembered per player) and for the Mini Chessboard block
  itself (sneak + right-click)
- 🤝 **Offer a draw** – the opponent can accept it from the menu
- 🧟 **Play against monsters** – *Play vs Bot* in the team menu or the Mini Chessboard view; pick
  a monster and your color (White, Black or random):

  | Monster | Level | Plays like |
  |---|---|---|
  | Zombie | 1 – Beginner | looks only one move ahead, often blunders – beatable for kids |
  | Skeleton | 2 – Easy | sees simple threats, still makes mistakes |
  | Creeper | 3 – Medium | solid, punishes loose pieces |
  | Enderman | 4 – Hard | calculates deep, rarely makes mistakes |
  | Wither | 5 – Boss | thinks as deep as its 3 seconds allow – a challenge for good players |

  At a big board the monster stands (as a giant) behind its side of the board, looks at the
  board and thinks with particles over its head. It is harmless: it doesn't attack, burn,
  explode, despawn or get pushed, and it leaves when the game is over. Monsters comment on
  check, captures, wins and losses in chat. Defeated monsters get a crown in the selection.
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
| **Sidebar after a draw by agreement** | **Choosing a monster** |
| ![Sidebar](screenshots/sidebar.png) | ![Bot selection](screenshots/bot-select.png) |
| **The Creeper thinking at the big board** | **The Wither in the sidebar** |
| ![Monster at the board](screenshots/bot-big-board.png) | ![Mini board vs. Wither](screenshots/bot-mini-board.png) |
| **8 board styles in the 2D view** | **Mini Chessboard blocks in all styles** |
| ![2D board styles](screenshots/board-styles-2d.png) | ![Block styles](screenshots/mini-board-styles.png) |
| **A board of red and yellow concrete** | |
| ![Colored board](screenshots/big-board-colors.png) | |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) (≥ 0.20.1) for **Minecraft 26.3**.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3 into your `mods` folder.
3. Put `LuckyChess-1.3.0+mc26.3.jar` into your `mods` folder.

Install it on the **client and the server** (both are required). Java 25 is needed, like for
Minecraft 26.3 itself.

## Building a board

1. Place 64 blocks of **two different colors of concrete** in an alternating 8×8 pattern, all at
   the same height – just like a real chessboard. All 16 colors work. Dyed terracotta and
   wool are ignored by default (see [Server settings](#server-settings)).
2. When the last block is placed by hand, the board is detected and the pieces appear.
   White gets the side closer to the player who placed the last block; square a1 (front left
   from White's view) counts as a dark square, whatever its color. Only with white + black
   concrete, a1 is always the black one, as on a real board.
3. Right-click a piece or the board to open the team menu. When both colors are taken, the game
   starts and **White moves first**.
4. **Sneak + right-click** opens the menu at any time (e.g. *Restart game*, *Resign* or
   *Offer draw*).
5. Breaking (or blowing up) a block of the board removes the pieces and ends the game.

## Mini Chessboard

Crafting recipe (crafting table):

```
W B W      W = White Concrete
B S B      B = Black Concrete
W B W      S = Stick
```

- Place it – White sits on the side you placed it from.
- **Right-click** → top-down view. Buttons are on the left (join a team, resign, offer draw,
  restart, 2D/3D view, board style, exit), the scoreboard and move list on the right.
- **Left-click** your piece, then the target square. The mouse wheel zooms (3D) or scrolls the
  move list when the mouse is over the sidebar.
- **Style button** (2D view): every click switches to the next board style.
- **Sneak + right-click** the block → next block style. The style stays on the item when you break
  the block and place it again. A running game continues when you only switch the style.
- The 2D/3D choice and the 2D board style are stored in `config/luckychess-client.properties`.
- **ESC** or **Shift** leaves the view.

## Server settings

`config/luckychess-server.properties` is created on the first start. In singleplayer it is the same
file in your own `config` folder. Changes apply after restarting the server (or reopening the world).

| Option | Default | Meaning |
|---|---|---|
| `allowWoolAndTerracottaBoards` | `false` | `true`: checkerboards of two colors of wool or of dyed terracotta become chessboards, too. Off by default so that decorative floors stay floors. Materials can't be mixed (no wool + concrete). |

Switching the option off doesn't remove boards that already exist.

## Known limitations

- A board built only with commands (`/fill`, `/setblock`) is **not** detected – the last block
  must be placed by a player (Fabric API has no general "block placed" event, so detection hooks
  into placing a block item).
- There is no chess clock and no undo.

## Building from source

```
gradlew build
```

The jar ends up in `build/libs/`. Requires JDK 25.

`gradlew test` runs the unit tests of the chess AI (move generation, every bot only plays legal
moves, 40 bot-vs-bot games, the Wither beats the Zombie, each level beats the one below, time
limits, cancelling). `gradlew build` runs them too.

`gradlew runClientGameTest` starts Minecraft and plays through the mod automatically (board
detection by a real right-click, team menu, highlights appearing and disappearing, moves,
checkmate, move list, Mini Chessboard with mouse clicks in 3D and 2D, the turned board for Black,
draw offer, choosing a monster, the monster appearing, moving and leaving, playing against the
Wither on the Mini Chessboard, save & reload, destroying the board) and stores screenshots in
`build/run/clientGameTest/screenshots/`. Note: this accepts the Minecraft EULA for the test run.

Piece models: `models/original/` are the original Blockbench files, `models/*.bbmodel` the
cleaned-up versions (incl. the king). `tools/convert_models.py` turns them into the Java entity
models, `tools/make_textures.py` and `tools/make_icon.py` generate textures and the icon,
`tools/make_icons.py` the 2D piece icons (straight from the voxel models).

## Changelog

### 1.3.0
- **8 board styles for the 2D view** (Classic, Wood, Marble, Tournament, Ice, Nether, End, Ocean)
  with textured squares. New *Style* button in the Mini Chessboard menu, saved per player.
- **Mini Chessboard block in the same 8 styles:** sneak + right-click switches the style; it is
  kept on the item when the block is broken and placed again.
- **Big boards from any two colors of concrete** in a checkerboard pattern. Existing boards keep
  working.
- New server option `allowWoolAndTerracottaBoards` (default `false`) in
  `config/luckychess-server.properties`: also allows boards of wool or dyed terracotta.
- New 2D piece icons.

**Deutsch:**
- **8 Brett-Stile für die 2D-Ansicht** (Klassisch, Holz, Marmor, Turnier, Eis, Nether, End, Ozean)
  mit Texturen. Neuer Knopf *Stil* im Mini-Schach-Menü, pro Spieler gespeichert.
- **Mini-Schachbrett-Block in denselben 8 Stilen:** Schleichen + Rechtsklick wechselt den Stil; er
  bleibt beim Abbauen und Hinstellen erhalten.
- **Große Bretter aus zwei beliebigen Betonfarben** im Schachmuster. Vorhandene Bretter
  funktionieren weiter.
- Neue Server-Option `allowWoolAndTerracottaBoards` (Standard `false`) in
  `config/luckychess-server.properties`: erlaubt auch Bretter aus Wolle oder gefärbter Terrakotta.
- Neue 2D-Figurensymbole.

### 1.2.0
- **Play against bots:** five Minecraft monsters with clearly different strength – Zombie
  (beginner), Skeleton, Creeper, Enderman and the Wither (boss). Choose the monster and your
  color (White, Black, random) via *Play vs Bot* at the big board and in the Mini Chessboard view.
- **Own chess AI** (no external engine, MIT): minimax with alpha-beta, iterative deepening,
  quiescence search, transposition table, move ordering, evaluation by material and piece
  position. Weaker monsters see less and make deliberate mistakes. It runs in background
  threads with a time limit (0.5 s Zombie … 3 s Wither), so the server never freezes; several bot
  games at once are fine.
- **The monster at the board:** a harmless giant monster behind the board that looks at the board,
  thinks with particles and disappears when the game ends or the board is broken. In the Mini
  Chessboard view it appears as a head with name and level in the sidebar.
- **Monster quips** in chat on check, captures, win, loss and draw (English and German).
- Draw offers: the bot accepts only when it stands clearly worse. Resigning works too.
- **Statistics:** defeated monsters get a crown in the selection (saved per player).
- New rule: **draw by threefold repetition**.
- Unit tests for the AI (`gradlew test`).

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
- **Großes Brett:** 8×8 Felder abwechselnd aus zwei beliebigen Betonfarben bauen – beim letzten
  von Hand gesetzten Block erscheinen alle Figuren. Rechtsklick auf Figur oder Brett →
  *Weiß beitreten* / *Schwarz beitreten*. Eigene Figur anklicken (gelb), grünes Feld anklicken
  (rot = schlagen, blau = letzter Zug). Schleichen + Rechtsklick öffnet das Menü (Neustart,
  Aufgeben, Remis anbieten). Einen Block abbauen beendet das Spiel.
- **Mini-Schachbrett:** Rezept siehe oben (weißer/schwarzer Beton im Schachmuster, Stock in der
  Mitte). Rechtsklick → Draufsicht, mit der Maus spielen, ESC oder Shift zum Verlassen.
  Das Brett dreht sich automatisch (Schwarz unten, wenn du Schwarz spielst). Umschaltbar
  zwischen 3D- und 2D-Ansicht; rechts eine Leiste mit Spielern, geschlagenen Figuren,
  Materialvorteil und Zugliste.
- **Gegen Monster spielen:** *Gegen Bot spielen* im Team-Menü oder in der Mini-Ansicht. Zombie
  (Anfänger), Skelett (leicht), Creeper (mittel), Enderman (schwer) und Wither (Boss); eigene
  Farbe Weiß, Schwarz oder Zufall. Am großen Brett steht das Monster als harmloser Riese hinter
  dem Brett, denkt mit Partikeln nach und kommentiert Schach, Schlagen, Sieg und Niederlage im
  Chat. Besiegte Monster bekommen eine Krone. Die Schach-KI ist selbst programmiert und rechnet
  in eigenen Threads mit Zeitlimit – der Server hängt nie.
- **Server-Einstellung:** `allowWoolAndTerracottaBoards=true` in
  `config/luckychess-server.properties` erlaubt auch Bretter aus Wolle oder gefärbter Terrakotta
  (Standard: aus, damit Deko-Fußböden keine Bretter werden).
- **Brett-Stile:** Klassisch, Holz, Marmor, Turnier, Eis, Nether, End, Ozean. In der 2D-Ansicht
  über den Knopf *Stil*, beim Block selbst mit Schleichen + Rechtsklick.
- **Sprache:** Englisch und Deutsch, je nach eingestellter Spielsprache.
- **Regeln:** alle echten Schachregeln inkl. Rochade, En passant, Umwandlung, Schach, Matt, Patt,
  50-Züge-Regel und dreifache Stellungswiederholung.
- **Einschränkungen:** Ein nur per `/fill` gebautes Brett wird nicht erkannt.
- Diese Mod wurde mit Hilfe von KI (**Claude Code**) programmiert.
