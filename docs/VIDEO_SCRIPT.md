# Demonstration video script (15–20 min, both students on screen/voice)

Record the real program, not slides. Use OBS Studio or the built-in screen recorder.
Before recording: delete `<home>/CS2001Whist/whist-save.txt` so the first start is clean,
and have `sample-data/` open in a file browser. **A** = Student A, **B** = Student B.

| Time | Who | Show | Say (key points) |
|---|---|---|---|
| 0:00–1:00 | A + B | Faces/names, README | Names, IDs, which parts each of you implemented and tested |
| 1:00–2:00 | A | `./build.sh` in a terminal | JDK version, no external libraries, 22 tests pass, JAR built |
| 2:00–3:30 | A | `java -jar whist.jar`, New-game dialog | Empty name → red validation message; then valid name, scoring choice, level |
| 3:30–6:00 | B | Play several tricks | Trump card, leader, turn highlight, dimmed illegal cards; click a wrong-suit card → "Illegal move" message; click during a computer turn → "Please wait" |
| 6:00–7:00 | B | Tricks tab, Score sheet | Sort by Winner, select a row, *Show selected trick* (correct trick after sorting); no selection → error |
| 7:00–8:30 | A | Save game, close, restart, Resume | Same cards and score; then play a card and close → Save/Discard/Cancel → Cancel |
| 8:30–9:30 | A | Load `sample-data/malformed_duplicate_card.txt` and `malformed_illegal_move.txt` | Error explains why; current game unchanged |
| 9:30–10:00 | A | Load `sample_hand3.txt` | Hand 3, score 0–3 restored |
| 10:00–12:30 | B | Source: `Player`, `HumanPlayer`, `ComputerPlayer`, `TrickGame.playTurn()` | Abstract class, inheritance, polymorphic `selectCard` call |
| 12:30–14:00 | A | Source: `PlayStrategy` + 2 impls, `ScoringRule` + impls, `RuleCatalog` | Interfaces, composition (ComputerPlayer has-a strategy) |
| 14:00–15:30 | B | Source: `MainFrame.ActionHandler`, `continueComputerTurns()` | Private inner listener, SwingWorker, event-dispatch thread |
| 15:30–16:30 | A | Source: `TrickGame.playCard`, `TextGameStore.save/load` | Validate-then-apply; temp file; replay-validation on load |
| 16:30–18:00 | B | Design evaluation: `QuickWhistScoring` + New-game combo; run tests | Only one class + one line changed; 22/22 tests |
| 18:00–19:00 | A + B | UML diagram | Why each relationship; limitations |

Tips: increase the IDE font size; keep each part short; both voices must be heard.
