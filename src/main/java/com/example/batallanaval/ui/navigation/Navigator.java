package com.example.batallanaval.ui.navigation;

import com.example.batallanaval.controller.GameController;
import com.example.batallanaval.controller.GameOverController;
import com.example.batallanaval.domain.persistence.SavedGame;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Displays the application scenes and modal windows. After loading an
 * FXML file, it injects the navigator into {@link Navigable} controllers
 * and provides additional data to {@link SummaryAware}.
 */
public class Navigator {
    private final Stage stage;

    /**
     * Creates a navigator bound to the main application window.
     *
     * @param stage main stage where every scene is displayed
     */
    public Navigator(Stage stage) {
        this.stage = stage;
    }

    /**
     * Displays the welcome scene.
     */
    public void showWelcome() {
        show("/com/example/batallanaval/view/Welcome.fxml");
    }

    /**
     * Displays the game scene.
     */
    public void showGame() {
        show("/com/example/batallanaval/view/Game.fxml");
    }

    /**
     * Displays the game scene configured for a new match with the given nickname.
     *
     * @param nickname player nickname
     */
    public void showGame(String nickname) {
        Object controller = show("/com/example/batallanaval/view/Game.fxml");
        if (controller instanceof GameController gameController) {
            gameController.initNewGame(nickname);
        }
    }

    /**
     * Displays the game-over screen with an explicit win/loss result.
     *
     * @param playerWon      {@code true} if the player sank the entire enemy fleet
     * @param nickname       player nickname
     * @param sunkEnemyShips number of enemy ships sunk by the player
     */
    public void showGameOver(boolean playerWon, String nickname, int sunkEnemyShips) {
        Object controller = show("/com/example/batallanaval/view/GameOver.fxml");
        if (controller instanceof GameOverController gameOverController) {
            gameOverController.setResult(playerWon, nickname, sunkEnemyShips);
        } else if (controller instanceof SummaryAware summaryAware) {
            String fallback = playerWon
                    ? "¡Felicidades, " + nickname + "! Ganaste la partida."
                    : "Derrota: " + nickname + ", perdiste la partida (" + sunkEnemyShips + "/10 barcos hundidos).";
            summaryAware.setSummary(fallback);
        }
    }

    /**
     * Displays the game scene restoring a previously saved match.
     *
     * @param savedGame saved match state and player stats
     */
    public void showGame(SavedGame savedGame) {
        Object controller = show("/com/example/batallanaval/view/Game.fxml");
        if (controller instanceof GameController gameController) {
            gameController.initResumedGame(savedGame);
        }
    }

    /**
     * Displays the game-over screen with the message to show the player.
     *
     * @param message text shown on the game-over screen
     */
    public void showGameOver(String message) {
        Object controller = show("/com/example/batallanaval/view/GameOver.fxml");

    }

    /**
     * Displays the rules window as a modal dialog owned by the main stage.
     */
    public void showRules() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/batallanaval/view/Rules.fxml")
            );

            Parent root = loader.load();
            Object controller = loader.getController();

            if (controller instanceof Navigable navigable) {
                navigable.setNavigator(this);
            }

            Stage rulesStage = new Stage();
            rulesStage.setTitle("Reglas del Juego");
            rulesStage.initOwner(stage);
            rulesStage.initModality(Modality.APPLICATION_MODAL);
            rulesStage.setResizable(false);
            rulesStage.setScene(createScene(root));
            rulesStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Builds a scene with the global stylesheet attached.
     *
     * @param root root node of the scene
     * @return the configured scene
     */
    private Scene createScene(Parent root) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                getClass().getResource("/com/example/batallanaval/css/style.css").toExternalForm()
        );
        return scene;
    }

    /**
     * Loads an FXML file, links the controller, and displays it on the stage.
     *
     * @param fxml the path to the scene resource
     * @return the controller associated with the FXML, or null if loading fails
     */
    private Object show(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxml)
            );
            Parent root = loader.load();
            Object controller = loader.getController();

            if (controller instanceof Navigable navigable) {
                navigable.setNavigator(this);
            }

            stage.setScene(createScene(root));
            stage.show();
            return controller;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
