package whist.persistence;

import java.io.IOException;
import java.nio.file.Path;
import whist.logic.WhistGame;

/** Saves and loads games. Implementations must never leave a half-written file behind. */
public interface GameStore {
    void save(WhistGame game, Path file) throws IOException;

    /** Returns a NEW game object; the caller's current game is not touched if loading fails. */
    WhistGame load(Path file) throws IOException, SaveFormatException;
}
