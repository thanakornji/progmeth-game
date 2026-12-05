package pvz.view;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pvz.model.Difficulty;

/** Entry point. Switches between the start menu and the game screen. */
public class GameApp extends Application {
    private Stage stage;
    private MenuView menu;
    private Difficulty difficulty = Difficulty.NORMAL; // remembered when you come back to the menu

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Robot vs Aliens");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    private void showMenu() {
        menu = new MenuView(difficulty, this::startGame, Platform::exit);
        setScene(menu.createScene());
        menu.start();
    }

    private void startGame(Difficulty chosen) {
        difficulty = chosen;
        menu.stop();
        GameView view = new GameView(chosen, this::showMenu);
        setScene(view.createScene());
        view.start();
    }

    private void setScene(Scene scene) {
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
