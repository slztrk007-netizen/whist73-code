# Preparing for individual questions and the live modification task

Practise each of these on your own computer before the assessment.

**Questions you should be able to answer**
1. Trace one card click from `TablePanel.CardMouseHandler.mouseClicked` to the status-bar message.
2. Why is `Player` abstract and not an interface? (shared state: name, seat, hand)
3. Where is the polymorphic call? (`TrickGame.playTurn` → `selectCard`) What happens for each subclass?
4. Why does `ComputerPlayer` *have* a strategy instead of `EasyComputerPlayer extends ComputerPlayer`?
5. How does `playCard` guarantee that a rejected move changes nothing?
6. How does loading guarantee that a bad file does not damage the current game?
7. Why does the computer move run through a `SwingWorker`, and on which thread does `done()` run?
8. What does `convertRowIndexToModel` fix in the Tricks table?
9. How is a Turkish character in the name saved? What about a newline?
10. Who wins: lead 9♠, then A♦, K♠, J♠ with hearts trump? (K♠ – AT06)

**Likely live modifications (try each, then undo)**
- Change the computer delay to 1 second. (`MainFrame.COMPUTER_DELAY_MS`)
- Add a scoring rule "first to 7". (copy `QuickWhistScoring`, add to `RuleCatalog`)
- Make the North player's name "Partner". (`WhistGame.create`)
- Show the number of tricks each partnership has won in the status bar after every trick. (`MainFrame.afterPlay`)
- Make `BasicStrategy` lead its highest card instead of its lowest. (`chooseLead`)
- Add a test that a hand with 8 tricks scores 2 points. (`TestRunner`)
- Debug: break `TrumpRanking.beats` on purpose and find it with the failing tests AT05/AT06.
