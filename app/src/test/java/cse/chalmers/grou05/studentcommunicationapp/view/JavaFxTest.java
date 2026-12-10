package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.application.Platform;

// For tests of views: JavaFX has to be started once before any controls can be made.
public final class JavaFxTest {
    private JavaFxTest() {}

    public static void start() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Another test class has already started it, that's fine.
        }
    }
}
