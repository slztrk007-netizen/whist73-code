# CS2001 Term Project – Whist (Java Swing)

**Group:** 73  
**Project:** 73 – Whist  
**Students:** Ümmü Şeyma ÇOBAN (ID 250201030, assigned number 32) and Sıla ÖZTÜRK (ID 240201077, assigned number 73)  
**Demonstration video:** `Video/Video_Project.mp4` in the submission package (not stored in the Git repository because of its size)

A classic four-player whist card game. You play South with a computer partner (North)
against two computer opponents (East and West).

## Requirements

| Item | Version |
|---|---|
| JDK | 17 or newer (tested with OpenJDK 21.0.13, compiled with `--release 17`) |
| External libraries | **None** – only the Java standard library (Swing, NIO) |
| Test framework | Built-in runners `whist.test.TestRunner` and `whist.gui.GuiWorkflowTest` (no JUnit needed) |

## Build, test and run

**Linux / macOS**
```sh
./build.sh          # compiles, runs the 22 automated tests, creates whist.jar
java -jar whist.jar
```
**Windows**
```bat
build.bat
java -jar whist.jar
```
**IntelliJ IDEA / Eclipse:** mark `src/main/java` as *Sources* and `src/test/java` as *Test Sources*;
run `whist.WhistApp` (application) or `whist.test.TestRunner` (tests).

### Running the tests only
```sh
javac --release 17 -d build/classes $(find src/main/java -name "*.java")
javac --release 17 -cp build/classes -d build/test-classes $(find src/test/java -name "*.java")
java -cp build/classes:build/test-classes whist.test.TestRunner
```
Each test prints `PASS`/`FAIL`; the exit code is 1 if any test fails (22 tests).

### GUI workflow tests (13 tests, need a screen)
```sh
java -Duser.home=/tmp/whist-gui-test -Dwhist.computerDelayMs=60 \
     -cp build/classes:build/test-classes whist.gui.GuiWorkflowTest sample-data docs/screenshots
```
On a Linux server without a screen prefix the command with `xvfb-run -a`.

## Sample workflow
1. Start the program. Enter your name, choose *Short whist* (or *Long* / *Quick*) and *Normal*, click **Start game**.
2. Watch the computer players; when your name is highlighted, click a bright card (dimmed cards are illegal).
3. Try clicking a card of the wrong suit – the status bar explains why it is rejected.
4. Open **Tricks this hand**, sort by *Winner*, select a row and click **Show selected trick**.
5. **Game › Save**, close the program (no warning now), start again and answer **Yes** to resume.
6. **Game › Open** `sample-data/malformed_illegal_move.txt` – an error is shown and the current game is unchanged.
7. After 13 tricks a summary appears; the **Score sheet** tab shows running totals.

## Project structure
```
src/main/java/whist/
  WhistApp.java     entry point (starts Swing on the event-dispatch thread)
  model/            Card, Rank, Suit, Deck, Hand, Trick, Seat, Partnership, PlayContext, IllegalMoveException
  rules/            PlayRule, FollowSuitRule, TrickRanking, TrumpRanking, ScoringRule,
                    TricksOverSixScoring, ShortWhistScoring, LongWhistScoring,
                    QuickWhistScoring, RuleCatalog
  player/           Player (abstract), HumanPlayer, ComputerPlayer, PlayStrategy, BasicStrategy, RandomStrategy
  logic/            TrickGame (abstract), WhistGame, PlayResult, HandResult, PlayRecord
  persistence/      GameStore, TextGameStore, SaveFormatException
  gui/              MainFrame, TablePanel, CardPainter, NewGameDialog, TrickTableModel, ScoreTableModel
src/test/java/whist/test/   TestRunner, Check (core-logic tests)
src/test/java/whist/gui/    GuiWorkflowTest (drives the real window)
sample-data/        valid and deliberately malformed save files
docs/               UML, save format, test cases, design evaluation, statements, screenshots, evidence/
report/             technical report (PDF for submission, DOCX for editing)
```

## Storage
* Default file: `<user home>/CS2001Whist/whist-save.txt` (any other path via *Save as*).
* Format: UTF-8 text, `key=value` lines – see [docs/SAVE_FORMAT.md](docs/SAVE_FORMAT.md).
* The file stores the deal and the list of moves; loading **replays every move through the normal rules**,
  so a tampered file cannot create an impossible state.
* Saving writes a temporary file first and then replaces the old file.

## Known limitations
* Only South is human; the other three seats are always computer players.
* No honours scoring, no bidding variants; trump is always the last card dealt.
* The computer strategy is rule-based, not a strong card-counting AI.
* Card suits are drawn with Unicode symbols; a very old system font may lack them.

## Licences and reused assets
No third-party code, images or libraries are used. Cards are drawn with Java2D.
