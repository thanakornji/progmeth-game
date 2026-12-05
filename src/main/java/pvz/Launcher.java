package pvz;

import pvz.view.GameApp;

/** Plain main class (does NOT extend Application) so the fat jar starts without JavaFX module errors. */
public class Launcher {
    public static void main(String[] args) {
        GameApp.main(args);
    }
}
