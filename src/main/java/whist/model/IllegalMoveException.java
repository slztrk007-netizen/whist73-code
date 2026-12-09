package whist.model;

/** Thrown when a play breaks a game rule. The game state is not changed when this is thrown. */
public class IllegalMoveException extends Exception {
    public IllegalMoveException(String message) { super(message); }
}
