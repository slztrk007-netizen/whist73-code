# Technical report outline (10–15 pages, submit as PDF)

1. Problem and scope (½ p) – whist rules, what is implemented, what is not.
2. Functional requirements (1 p) – deal, follow suit, trump, scoring, save/load, unsaved-changes warning.
3. Architecture (1 p) – packages model / rules / player / logic / persistence / gui and their dependencies.
4. UML model (1–2 p) – docs/uml.png + why: Player is-a (Human/Computer), WhistGame is-a TrickGame,
   ComputerPlayer *has-a* PlayStrategy (composition instead of a subclass per difficulty), TrickGame has 4 Players.
5. OOP concepts (2 p) – encapsulation (Hand, Trick, validated constructors), abstract classes, polymorphism
   (`playTurn()` → `selectCard`), interfaces (PlayStrategy ×2, ScoringRule ×2), short code excerpts.
6. GUI design (1–2 p) – screenshots, layout managers, private inner ActionHandler, JTable + row sorter,
   SwingWorker for computer turns.
7. Business rules and validation (1 p) – validate-then-apply in `playCard`.
8. Persistence (1 p) – format, temp-file save, replay-validation on load.
9. Testing (2 p) – TEST_CASES.md table, how to run.
10. Design evaluation (1 p) – DESIGN_EVALUATION.md results.
11. Limitations and future work (½ p) – computer opponents for all seats, hand replay.
12. Individual contributions + AI statement (appendix).
