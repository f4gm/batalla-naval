package com.example.batallanaval.controller;

import com.example.batallanaval.domain.persistence.FileGameSaveRepository;
import com.example.batallanaval.persistence.FileObjectStore;
import com.example.batallanaval.persistence.FileTextStore;
import com.example.batallanaval.persistence.exception.PersistenceException;
import com.example.batallanaval.service.GameSessionService;
import com.example.batallanaval.ui.navigation.Navigable;
import com.example.batallanaval.ui.navigation.Navigator;
import com.example.batallanaval.ui.navigation.SummaryAware;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.Optional;

/**
 * Controller for the game-over screen.
 * <p>
 * Displays a clear victory or defeat panel with the player's final result
 * and lets the player start a new game or return to the main menu.
 * </p>
 */
public class GameOverController implements Navigable, SummaryAware {

    @FXML
    private VBox resultCard;

    @FXML
    private Label badgeLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private Label summaryLabel;

    @FXML
    private Label statsLabel;

    private Navigator navigator;
    private GameSessionService sessionService;

    /**
     * Initializes the session service after the FXML is loaded.
     */
    @FXML
    public void initialize() {
        sessionService = new GameSessionService(
                new FileGameSaveRepository(new FileObjectStore(), new FileTextStore())
        );
    }

    /**
     * Injects the navigator used to switch scenes.
     *
     * @param navigator application navigator
     */
    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    /**
     * Configures the view from an explicit match outcome.
     *
     * @param playerWon      {@code true} if the player won, {@code false} if defeated
     * @param nickname       player nickname
     * @param sunkEnemyShips enemy ships sunk by the player
     */
    public void setResult(boolean playerWon, String nickname, int sunkEnemyShips) {
        String safeName = (nickname == null || nickname.isBlank()) ? "Jugador" : nickname.trim();
        applyOutcomeStyle(playerWon);

        statsLabel.setVisible(true);
        statsLabel.setManaged(true);
        statsLabel.setText("Barcos enemigos hundidos: " + sunkEnemyShips + "/10");

        if (playerWon) {
            badgeLabel.setText("VICTORIA");
            titleLabel.setText("¡Felicidades, " + safeName + "!");
            summaryLabel.setText("Ganaste la partida. Hundiste los 10 barcos enemigos y dominaste el tablero.");
        } else {
            badgeLabel.setText("DERROTA");
            titleLabel.setText("Perdiste la partida, " + safeName);
            summaryLabel.setText("La máquina hundió toda tu flota antes de que pudieras eliminar sus barcos. ¡Inténtalo de nuevo!");
        }
    }

    /**
     * Fallback compatibility method for {@link SummaryAware}.
     *
     * @param message summary message for victory or defeat
     */
    @Override
    public void setSummary(String message) {
        String text = (message == null) ? "" : message;
        String lower = text.toLowerCase(Locale.ROOT);
        boolean won = lower.contains("felicidades") || lower.contains("victoria") || lower.contains("ganaste");

        applyOutcomeStyle(won);
        badgeLabel.setText(won ? "VICTORIA" : "DERROTA");
        titleLabel.setText(won ? "¡Felicidades, ganaste!" : "Perdiste la partida");
        summaryLabel.setText(text);
        statsLabel.setVisible(false);
        statsLabel.setManaged(false);
    }

    private void applyOutcomeStyle(boolean playerWon) {
        if (playerWon) {
            resultCard.setStyle(
                    "-fx-background-color: #e8f5e9; -fx-border-color: #2e7d32; "
                            + "-fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;"
            );
            badgeLabel.setStyle(
                    "-fx-background-color: #2e7d32; -fx-text-fill: white; "
                            + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 4 14; -fx-background-radius: 20;"
            );
            titleLabel.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
            summaryLabel.setStyle("-fx-text-fill: #1f2937; -fx-font-size: 15px;");
            statsLabel.setStyle("-fx-text-fill: #1b5e20; -fx-font-size: 14px; -fx-font-weight: bold;");
        } else {
            resultCard.setStyle(
                    "-fx-background-color: #ffebee; -fx-border-color: #c62828; "
                            + "-fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;"
            );
            badgeLabel.setStyle(
                    "-fx-background-color: #c62828; -fx-text-fill: white; "
                            + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 4 14; -fx-background-radius: 20;"
            );
            titleLabel.setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
            summaryLabel.setStyle("-fx-text-fill: #1f2937; -fx-font-size: 15px;");
            statsLabel.setStyle("-fx-text-fill: #7f1d1d; -fx-font-size: 14px; -fx-font-weight: bold;");
        }
    }

    /**
     * Deletes the finished save file and starts a new match.
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onPlayAgain(ActionEvent event) {
        if (navigator == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog("Jugador");
        dialog.setTitle("Nueva Partida");
        dialog.setHeaderText("Ingresa tu nickname");
        dialog.setContentText("Capitán:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }
        String nickname = result.get().trim();
        if (nickname.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Batalla Naval");
            alert.setHeaderText("Nickname inválido");
            alert.setContentText("Debes escribir un nickname no vacío.");
            alert.showAndWait();
            return;
        }
        try {
            sessionService.deleteSave();
        } catch (PersistenceException ignored) {
            // La nueva partida sobrescribirá el archivo al iniciar.
        }
        navigator.showGame(nickname);
    }

    /**
     * Navigates back to the welcome screen.
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onBackToMenu(ActionEvent event) {
        if (navigator != null) {
            navigator.showWelcome();
        }
    }
}