package whist.test;

import java.util.Objects;

/** Minimal assertion helpers for the dependency-free test runner. */
final class Check {
    private Check() { }

    static void isTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void equal(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " - expected <" + expected + "> but was <" + actual + ">");
        }
    }

    interface ThrowingRunnable { void run() throws Exception; }

    static <T extends Throwable> T throwsType(Class<T> type, ThrowingRunnable code, String message) {
        try {
            code.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return type.cast(t);
            throw new AssertionError(message + " - expected " + type.getSimpleName() + " but got " + t, t);
        }
        throw new AssertionError(message + " - expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
