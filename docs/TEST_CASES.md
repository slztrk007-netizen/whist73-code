# Test cases

All results below are copied from actual runs of the final version (OpenJDK 21.0.13, Linux, 9 Dec 2026).
Raw output: `docs/evidence/`.

* Core logic – `whist.test.TestRunner`: **22 passed, 0 failed** (AT22 added in the design-evaluation exercise).
* GUI workflows – `whist.gui.GuiWorkflowTest` drives the real window (buttons, dialogs, file chooser,
  status bar) on a virtual display: **13 passed, 0 failed**. Screenshots: `docs/screenshots/gt*.png`.

> Re-run both on your own computer before submission and update this file if anything differs.

## Automated core-logic tests (AT)

| ID | Category | Input / setup | Expected | Actual | Status |
|---|---|---|---|---|---|
| AT01 | normal + invalid | parse `AS`, `td`, `1X`, empty | codes round-trip; bad codes throw | as expected | PASS |
| AT02 | encapsulation | add duplicate, modify `getCards()`, remove missing card | each rejected, size stays 2 | as expected | PASS |
| AT03 | rule | hold 3♠ K♥, ♠ led, play K♥ | `IllegalMoveException`; only 3♠ legal | as expected | PASS |
| AT04 | rule (boundary) | void in led suit | any card legal | as expected | PASS |
| AT05 | ranking | A♠ 2♥ K♠ 3♥, trump ♥ | West (3♥) wins | as expected | PASS |
| AT06 | ranking | 9♠ A♦ K♠ J♠, trump ♥ | K♠ wins, off-suit ace loses | as expected | PASS |
| AT07 | boundary | 6, 7, 13 tricks; scores 4/5, 9/10 | 0, 1, 7 points; targets 5 and 10 | as expected | PASS |
| AT08 | invalid | 14 and −1 tricks | exception | as expected | PASS |
| AT09 | normal | new deal | 13 each, 52 unique, trump with dealer, left of dealer leads | as expected | PASS |
| AT10 | invalid sequence | wrong seat plays | rejected; hand & trick unchanged | as expected | PASS |
| AT11 | invalid, no partial update | revoke attempt | rejected; hand size, turn, log unchanged | as expected | PASS |
| AT12 | polymorphism (both subclasses) | `selectCard` via `Player` refs | Human returns clicked card, Computer uses strategy; choice used once | as expected | PASS |
| AT13 | interface (both impls) | full hand with Basic and Random | always a legal card | as expected | PASS |
| AT14 | strategy | partner winning with A♠ | Basic throws 5♠, not K♠ | as expected | PASS |
| AT15 | normal | play one full hand | 52 plays, 13 tricks, points = tricks − 6 | as expected | PASS |
| AT16 | repeated operations | play hands until game over | winner ≥ target; history rows = hands; no deal after end | as expected | PASS |
| AT17 | save/reload, Unicode | save mid-hand-2 with name "Ayşe Çoban é中", load | identical state; no temp file left | as expected | PASS |
| AT18 | malformed files | 9 corrupt variants | each `SaveFormatException` with message | as expected | PASS |
| AT19 | missing file | load non-existent path | `NoSuchFileException` | as expected | PASS |
| AT20 | write failure | save game with no deal over existing file | `IOException`; old file unchanged | as expected | PASS |
| AT21 | validation | blank / 26-char / padded name | rejected / rejected / trimmed | as expected | PASS |
| AT22 | design change | QuickWhistScoring: points, target 3, full game, save/load | 1 point for 7 tricks; game ends at 3; rule id survives reload | as expected | PASS |

## GUI workflow tests (GT) – automated with `whist.gui.GuiWorkflowTest`

| ID | Input / steps | Expected | Actual | Status |
|---|---|---|---|---|
| GT01 | Start with no save file | New-game dialog, no error | Dialog 'New game' shown | PASS |
| GT02 | Empty name, Start game | Red message 'Player name must not be empty.' | Label: 'Player name must not be empty.', dialog still open: true | PASS |
| GT03 | Click 10♣ when able to follow suit | Status 'Illegal move: You must follow suit...'; card stays | Status: 'Illegal move: You must follow suit: play a diamonds card (♦).'; hand 12 -> 12 | PASS |
| GT04 | Click a card while a computer is to play | Status 'Please wait - it is X's turn.' | Status: 'Please wait - it is West's turn.'; hand 12 -> 12 | PASS |
| GT05 | 'Show selected trick' with no row selected | Error 'Select a trick in the table first.' | Dialog: 'Select a trick in the table first.' | PASS |
| GT06 | Sort by Winner, select first view row, show details | Details of the trick in that row (model row 2) | View row 0 -> trick 2; all 4 cards shown: true | PASS |
| GT07 | Save, start program again, answer Yes | Same hand, turn and score | Status 'Game saved to /tmp/gh/CS2001Whist/whist-save.txt'; restored hand equal: true | PASS |
| GT08 | Play a card, close window, choose Cancel | Save/Discard/Cancel dialog; window stays open | Dialog: 'The current game has unsaved changes. Save before you exit?'; window open: true | PASS |
| GT09 | Open sample-data/malformed_duplicate_card.txt | Error dialog; current game unchanged | Dialog: 'This file is not a valid whist save file. Invalid save data: Card dealt twice: 2C'; game unchanged: true | PASS |
| GT10 | Load game, press Cancel in file dialog | Status 'Open cancelled.'; game unchanged | Status: 'Open cancelled.'; same game object: true | PASS |
| GT11 | Play to the end of hand 1 | Summary dialog; score row added; next dealer deals | 'Hand 1: North-South 7 tricks, East-West 6 tricks. North-South scores 1 point.' ; score rows 1; now hand 2 dealt by NORTH | PASS |
| GT12 | Resize window to minimum (900x600) | Buttons and tabs remain visible/usable | New game=true Save game=true Load game=true Rules and help=true | PASS |
| GT13 | Open sample-data/sample_hand3.txt | Hand 3, score N-S 0 / E-W 3, your turn | Hand '3', score 'N-S 0   E-W 3   (target 5)', turn SOUTH | PASS |

Run it yourself (needs a screen; on Linux without one use `xvfb-run`):
```sh
java -Duser.home=/tmp/whist-gui-test -Dwhist.computerDelayMs=60 \
     -cp build/classes:build/test-classes whist.gui.GuiWorkflowTest sample-data docs/screenshots
```
`user.home` must point to an empty folder so that test GT01 sees a first start.
