# Save file format (version 1)

* Encoding **UTF-8** (a leading byte-order mark is ignored). Invalid UTF-8 is rejected.
* One `key=value` pair per line; the value is everything after the **first** `=`.
* Empty lines and lines starting with `#` are ignored. Duplicate or unknown keys are errors.
* In `humanName`, `\` is written as `\\`, newline as `\n`, carriage return as `\r`, tab as `\t`.
  Any other Unicode character (ç, ş, 中 …) is written as is.
* Card code = rank + suit: ranks `2-9 T J Q K A`, suits `C D H S` (e.g. `TD` = ten of diamonds).

| Key | Example | Meaning |
|---|---|---|
| `format` | `CS2001-WHIST` | file type marker |
| `version` | `1` | format version (other values rejected) |
| `humanName` | `Ayşe` | name of the South player |
| `scoring` | `SHORT` / `LONG` | scoring rule id |
| `strategy` | `BASIC` / `RANDOM` | computer strategy id |
| `history.N` | `H,8,5` | finished hand N: trump suit, tricks N-S, tricks E-W |
| `handNumber` | `3` | current hand (history must contain hands 1..handNumber-1) |
| `dealer` | `EAST` | dealer of the current hand |
| `trump` | `JC` | turned-up card (must be in the dealer's deal) |
| `deal.NORTH` … `deal.WEST` | `3C 7C …` | the 13 cards each seat received |
| `plays` | `S:4C W:2C N:KC E:QC` | moves of the current hand in order (`seat:card`) |

## Validation on load
1. Structure: format, version, numbers, card codes, duplicate/unknown keys.
2. History: tricks add up to 13; the game was not already won before the current hand.
3. Deal: 13 cards per seat, 52 different cards, trump card in the dealer's hand.
4. Moves are replayed with `WhistGame.playCard` → turn order and follow-suit are enforced and the
   trick winners and scores are recomputed rather than trusted.

A brand-new `WhistGame` is built; only if every step succeeds does the GUI replace its current game.
