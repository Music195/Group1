# Santa's Delivery Run 🎅 — Project Notes

Group 1 · CS Programming group assignment · notes for the concept presentation (構想発表, Fri 12/18)
(Japanese version: [SantaDeliveryRun_ja.md](SantaDeliveryRun_ja.md))

---

## 1. Our goal

**One sentence:** It is Christmas Eve, and Santa has to collect every present in a snowy maze before time runs out, then climb down the chimney to deliver them.

**Why this idea**
- The template already plays *Joy to the World*, so a Christmas theme fits the music we were given.
- Every required feature (BGM, character, new map, items, goal) has a natural meaning in the story: presents = items, chimney = goal.
- It is easy for the audience to understand in a 5-minute demo: *"collect the presents, then get to the chimney."*
- The parts are independent, so 5 members can work in parallel with few conflicts.

### How to play

| Key / button | Action |
|---|---|
| **E / S / D / F** | Move up / left / down / right (we changed the template's h j k l to E S D F) |
| **func1** | Give up → Game Over screen |
| **func2** | New random maze (new presents, score 0, timer back to 30 s) |

### Rules
1. Santa starts at the top left with **30 seconds**.
2. Each **present 🎁** gives **+100 points** and **+5 seconds**.
3. The **chimney 🏠** starts **locked** (Santa cannot enter it).
4. When **all 5 presents** are collected, the chimney **opens**.
5. Walking into the open chimney = **GAME CLEAR**.
6. If the timer reaches 0 = **GAME OVER**.

### Game flow

```
Start ─► Maze screen (Joy to the World, 30 s countdown)
           │
           ├─ step onto a present ─► +100 pts, +5 s, pickup sound
           │        └─ 5th present ─► chimney opens (open sound)
           │                              └─ enter chimney ─► GAME CLEAR (clear sound, timer stops)
           │
           ├─ func2 ─► new maze, new presents, score 0, timer 30 s
           │
           └─ time = 0 or func1 ─► GAME OVER screen (game-over sound)
                                      └─ 「迷路に戻る」 ─► new maze, BGM restarts
```

---

## 2. Status

| Feature | What it does in our game | Status |
|---|---|---|
| 必須機能1 BGM & SE | Joy to the World in the maze, game-over sound, 5 sound effects (step, wall bump, present, chimney open, clear) | ✅ Done |
| 必須機能2 Character & items | Santa sprite instead of the cat; present, chimney (locked/open) and reindeer images | ✅ Done |
| 必須機能3 New map | func2 generates a new random maze with new presents | ✅ Done |
| 必須機能4 Items | 5 presents on random empty squares; collecting one gives +100 pts and +5 s | ✅ Done |
| 必須機能5 Goal | Entering the open chimney prints `GAME CLEAR` in the terminal | ✅ Done |
| 独自機能1 Locked chimney | The chimney only opens after all presents are collected | ✅ Done |
| 独自機能2 Flying reindeer | Reindeer item = 3 jumps over a wall (Shift + direction) | 📝 Designed, not coded yet |
| Extra | On-screen jump/score counter, Santa glows while he has jumps | 📝 Planned |
| Extra | Game Clear screen, "Grinch dog" that chases Santa | 💡 Ideas for later |

---

## 3. How the code is organized

| File | Role |
|---|---|
| `MapGame.java` | Starts the app |
| `StageDB.java` | Holds the screens (Stage) and the background music (MediaPlayer) |
| `MapData.java` | **Model** of the maze: a grid of numbers (`maps[y][x]`) plus the picture for each square |
| `MoveChara.java` | Santa: position, sprite animation, which squares he may enter |
| `MapGameController.java` | **Controller**: keys, buttons, timer, items, game over / game clear |
| `GameOverController.java` | The 「迷路に戻る」 button on the game-over screen |
| `SoundEffect.java` *(new)* | All short sound effects in one place |
| `MapGame.fxml`, `MapGameOver.fxml` | **View**: screen layouts |

### The map is a grid of numbers

| Number | Constant | Picture |
|---|---|---|
| 0 | `TYPE_SPACE` | `png/snow.png` |
| 1 | `TYPE_WALL` | `png/snowwall.png` |
| 2 | `TYPE_PRESENT` | `png/present.png` |
| 3 | `TYPE_CHIMNEY_CLOSED` | `png/chimney_closed.png` |
| 4 | `TYPE_CHIMNEY_OPEN` | `png/chimney_open.png` |
| 5 | `TYPE_REINDEER` *(planned)* | `png/reindeer.png` |

The position in `mapImageFiles[]` must match the number (index 2 = present, and so on).

### Map building order (in the `MapData` constructor)

```
fillMap(WALL)      → everything is wall
digMap(1, 3)       → dig random paths (a "perfect maze": exactly one path between any two squares)
placeChimney()     → locked chimney on the farthest DEAD END from the start
placeItems(PRESENT, 5) → 5 presents on random empty squares (never on the start square)
setImageViews()    → create the pictures from the numbers
```

The order matters: items must be placed **after** digging (otherwise there is no empty square) and **before** `setImageViews` (otherwise they have no picture).

### Drawing in layers (`drawMap`)

Each square is drawn bottom to top: **snow → wall or item → Santa**. Items and Santa are transparent PNGs, so drawing the snow underneath first means no white box shows behind them.

---

## 4. All changes, feature by feature

### 4.0 Environment setup (before coding)
- **Problem:** JavaFX could not be found. The VS Code settings used Linux (WSL) paths, the downloaded JavaFX SDK was the Linux build, and JavaFX 27 needs Java 25 but only JDK 23 was installed.
- **Fix:** installed JDK 25 (Eclipse Temurin), used the **Windows** JavaFX 27 SDK, and pointed `.vscode/settings.json` and `.vscode/launch.json` at it.
- `.vscode` is in `.gitignore`, so **each member sets their own paths**.

### 4.1 必須機能1 — BGM & SE
| File | Change |
|---|---|
| `StageDB.java` | `getGameOverSound()` implemented (plays `sound/gameover.mp3` once) |
| `SoundEffect.java` (new) | `AudioClip` sound effects: `playStep`, `playBump`, `playGet`, `playOpen`, `playClear` |
| `MapGameController.java` | Step sound when Santa moves, bump sound when he hits a wall; new `gameOver()` method used by both func1 and time-up |
| `GameOverController.java` | Stops the game-over sound before restarting the main BGM |

- `AudioClip` is used for sound effects (instant start, can overlap); `MediaPlayer` for music.
- The sound files were trimmed with ffmpeg: removed silence at the start (sounds felt delayed) and shortened long ones (step 0.28 s, bump 0.6 s, chimney open 2.0 s).

### 4.2 必須機能2 — Character & items
| File | Change |
|---|---|
| `png/santa.png` (new) | 96×128 sprite sheet: 3 walking frames × 4 directions (down, left, right, up), 32×32 each |
| `MoveChara.java` | `SPRITE_SHEET_PATH = "./png/santa.png"` |
| `png/present.png`, `chimney_closed.png`, `chimney_open.png`, `reindeer.png` (new) | 32×32 transparent item icons |
| `png/snow.png`, `png/snowwall.png` (new) | 32×32 snow floor and snowy brick wall |
| `MapData.java` | Floor and wall now use the snow tiles |

- Images were generated with Gemini on a white background, then cleaned with a script: background removed only from the outside (so Santa's white beard stays), cropped, aligned and shrunk to 32×32.
- The game code (`MoveChara`) cuts the sprite sheet into 12 frames by itself; it only needs the sheet to be an exact 3×4 grid.

### 4.3 必須機能3 — New map (func2)
| File | Change |
|---|---|
| `MapGameController.java` | `func2ButtonAction`: new `MapData`, Santa back to (1,1), presents reset, score 0, timer restarted, `gameFinished = false` |
| `MoveChara.java` | New `setMap(mapData, x, y)`: moves the same Santa to the new map (no second sprite/animation is created) |

### 4.4 必須機能4 — Items (presents)
| File | Change |
|---|---|
| `MapData.java` | `TYPE_PRESENT`, `PRESENT_COUNT = 5`, `placeItems()`, floor layer (`floorImageViews`, `getFloorImageView`), `removeItem()` |
| `MoveChara.java` | `isMovable()` now blocks only walls, the locked chimney and the outside of the map (so Santa can step on items) |
| `MapGameController.java` | `checkItem()` after every successful step; layered `drawMap`; `score`, `presentsLeft`; removed the controller's out-of-date copy of the map images |

### 4.5 必須機能5 + 独自機能1 — Locked chimney goal
| File | Change |
|---|---|
| `MapData.java` | `TYPE_CHIMNEY_CLOSED/OPEN`, `placeChimney()` (farthest dead end), `countOpenNeighbors()`, `openChimney()` |
| `MoveChara.java` | Locked chimney blocks Santa like a wall (bump sound) |
| `MapGameController.java` | In `checkItem()`: 5th present → `openChimney()` + open sound; standing on the open chimney → `gameClear()` |
| `MapGameController.java` | `gameClear()`: stops the timer, plays the clear sound, prints `===== GAME CLEAR! =====` and the score; keys are ignored afterwards (`gameFinished`) |

---

## 5. Bugs we found and fixed

| # | Bug | Cause | Fix |
|---|---|---|---|
| 1 | After func1 → 「迷路に戻る」, a surprise Game Over appeared ~30 s later | func1 never stopped the old timer | One `gameOver()` method that always calls `timer.stop()` |
| 2 | Sounds seemed random; moving up jumped 2 squares | `chara.move()` was called twice in `upButtonAction` | Call `move()` once, inside the `if` |
| 3 | Sounds came late | The mp3 files started with 0.1–0.3 s of silence | Trimmed the files with ffmpeg |
| 4 | White square behind Santa | `drawMap` drew Santa *instead of* the floor | Draw in layers: snow → item → Santa |
| 5 | No presents appeared | `placeItems()` was written but never called | Call it in the constructor, after `digMap` and before `setImageViews` |
| 6 | **About 1 in 3 games could not be won** | The locked chimney was sometimes placed in a corridor; in a perfect maze that cuts the maze in two, so some presents became unreachable | Place the chimney only on a **dead end** (exactly 1 open neighbour) |

**Bug 6 — test numbers (good for the presentation):** we generated 1000 random maps and checked, with a search from the start square, whether every present can be reached when the locked chimney counts as a wall.

| | Before fix | After fix |
|---|---|---|
| Chimney not on a dead end | 685 / 1000 | 0 / 1000 |
| Maps with an unreachable present | **332 / 1000** | **0 / 1000** |

Other automated checks: 300 random maps always had exactly 5 presents and a free start square; Santa can step onto a present; walls still block him.

---

## 6. Next: 独自機能2 — the flying reindeer (designed)

**Idea:** Santa's reindeer can fly, so picking up the reindeer lets Santa **jump over walls**.

**Rules**
- One reindeer on each map; picking it up gives **3 jumps**.
- **Shift + direction** = jump. Plain E/S/D/F never jumps.
- A jump goes over **exactly one wall** and lands 2 squares away, only if the landing square is free.
- No jump (and no jump used up) if: the landing square is a wall, outside the map, or the locked chimney. Santa can never end up inside a wall or outside the maze.
- If the square in front is open, Shift + direction is just a normal step (no jump used).
- Landing on a present or the open chimney counts (`checkItem()` after the jump).

**Code plan:** `TYPE_REINDEER = 5` + image + `placeItems(TYPE_REINDEER, 1)` in `MapData`; `jump(dx, dy)` in `MoveChara`; `jumpsLeft`, `jumpAction()` and Shift detection (`event.isShiftDown()`) in the controller; `playJump()` in `SoundEffect`.

**Feedback for the player (planned):** a label `🦌 Jumps: 3` next to the timer, and a golden glow on Santa while he has jumps. A "Santa riding the reindeer" sprite was considered, but it would need 12 new frames and is hard to read at 32×32, so it is a later idea.

---

## 7. Assets and credits

| Asset | Source |
|---|---|
| `sound/JoyToTheWorld.mp3` | OtoLogic (from the template) |
| `sound/gameover.mp3`, `se_*.mp3` | **TODO: write the website for each file** |
| `png/santa.png`, items, snow tiles | Generated with Gemini (AI), cleaned and resized by us |

The assignment requires copyright-free assets, so every source must be written in the report. For AI images, check that the tool's terms allow use in a school project.

---

## 8. For the presentation (構想発表)

The concept presentation should cover: implemented required features, planned original features, and problems we had.

**Suggested talking points**
1. **Concept (30 s):** Santa's Delivery Run — collect all presents, then the chimney. Christmas theme matches the given BGM.
2. **Demo (1–2 min):** move Santa, collect a present (+5 s, sound), show the locked chimney blocking him, collect the last present → chimney opens → GAME CLEAR. Press func2 to show a new maze.
3. **Required features (1 min):** status table in section 2.
4. **Original features (1 min):** locked chimney (done) and flying reindeer (rules in section 6).
5. **Problems & how we solved them (1 min):** JavaFX setup; the chimney bug with the 332 / 1000 → 0 / 1000 numbers (section 5); making AI images usable as 32×32 transparent sprites.

**Possible questions and answers**
- *Why does the chimney only go on a dead end?* → Because the locked chimney blocks Santa; in a corridor it would cut off part of the maze. We tested 1000 maps to prove the fix.
- *Can the reindeer jump let Santa leave the maze?* → No. A jump needs a free square inside the map to land on; the outer wall can never be crossed.
- *Is the game always winnable?* → The maze connects every square, presents are only on reachable squares, and the chimney is on a dead end, so yes. Time is the only challenge.

---

## 9. 付録：必須機能の仕様・設計・テスト（提出用の下書き）

### 必須機能1：BGM と SE
- **仕様：** 迷路画面ではクリスマスらしいBGM、ゲームオーバー時はゲームオーバーらしい音を流す。サンタの動きに合わせて効果音を鳴らす。
- **設計：** 迷路画面表示時に JoyToTheWorld.mp3 をループ再生する。ゲームオーバー画面表示時にBGMを止め、gameover.mp3（約3秒）を1回再生する。「迷路に戻る」を押すと gameover.mp3 を止め、BGMを最初から再生する。サンタが1マス移動したら足音（0.28秒）、壁で移動できなかったら衝突音（0.6秒）を鳴らす。
- **テスト：** 空きマスへ移動すると足音が鳴る／壁に向かうと移動せず衝突音が鳴る／func1・時間切れでBGMが止まりゲームオーバー音が鳴る／「迷路に戻る」で2つの音が同時に鳴らない／音声ファイルが無くてもゲームが止まらない。

### 必須機能2：キャラクターとアイテム
- **仕様：** キャラクターを白猫からサンタに変える。プレゼント・煙突・トナカイのアイテム画像を用意する。
- **設計：** santa.png（96×128、32×32のコマが3列×4行、上から下・左・右・上向き）を読み込み、各方向3コマを0.5秒ごとに切り替える。アイテム画像は32×32の背景透過PNGとする。
- **テスト：** 各方向キーでサンタがその方向を向く／歩くアニメーションが表示される／サンタやアイテムの周りに白い四角が表示されない。

### 必須機能3：新マップの生成
- **仕様：** func2 を押すと新しいランダムな迷路が表示される。
- **設計：** func2 を押すと MapData を新しく生成し、プレゼント5個と煙突を再配置する。サンタを(1,1)に戻し、スコアを0、残り時間を30秒に戻す。
- **テスト：** func2 を押すたびに迷路の形とプレゼントの位置が変わる／常にプレゼントが5個ある／連続で押してもエラーが出ない／新しい迷路でも壁を通り抜けられない。

### 必須機能4：アイテムの配置
- **仕様：** プレゼントを迷路に複数置き、取るとゲーム上で何かが起こる。
- **設計：** 迷路生成後、スタート地点以外のランダムな空きマスにプレゼントを5個置く。サンタがプレゼントのマスに入ると、プレゼントが消え、スコア+100、残り時間+5秒、取得音を鳴らす。
- **テスト：** プレゼントが壁の中やスタート地点に置かれない（300マップで確認）／取ると消えて時間が5秒増える／同じマスに戻っても再び取れない。

### 必須機能5：ゴール（独自機能1：鍵付き煙突を含む）
- **仕様：** サンタがゴールに行くとターミナルにゲームクリアと表示される。ゴールの煙突はプレゼントを全部集めるまで開かない。
- **設計：** スタートから最も遠い行き止まりに鍵付きの煙突を置く。鍵付きの煙突には入れない（衝突音）。プレゼントを5個集めると煙突の画像が開いた煙突に変わり、開錠音を鳴らす。開いた煙突に入るとタイマーを止め、クリア音を鳴らし、「===== GAME CLEAR! =====」とスコアを表示する。クリア後はキー操作を受け付けない。
- **テスト：** 鍵付きの煙突に入れない／4個では開かず5個目で開く／開いた煙突でゲームクリアが表示される／クリア後に時間切れのゲームオーバーにならない／煙突がプレゼントへの道をふさがない（1000マップで修正前332件 → 修正後0件）。
