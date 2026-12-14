package com.example.batallanaval.service.navigation;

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
     * Displays the game-over screen with the message to show the player.
     *
     * @param message text shown on the game-over screen
     */
    public void showGameOver(String message) {
        show("/com/example/batallanaval/view/GameOver.fxml");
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
