package com.example.batallanaval.controller;

import com.example.batallanaval.domain.persistence.FileGameSaveRepository;
import com.example.batallanaval.domain.persistence.SavedGame;
import com.example.batallanaval.persistence.FileObjectStore;
import com.example.batallanaval.persistence.FileTextStore;
import com.example.batallanaval.persistence.exception.PersistenceException;
import com.example.batallanaval.service.GameSessionService;
import com.example.batallanaval.ui.navigation.Navigable;
import com.example.batallanaval.ui.navigation.Navigator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/**
 * Controller for the welcome screen.
 * <p>
 * Handles starting a new game, resuming an in-progress saved match (HU-6),
 * and opening the rules modal window.
 * </p>
 */
public class WelcomeController implements Navigable {

    private static boolean startupCheckDone = false;

    @FXML
    private Label welcomeText;

    @FXML
    private Button buttonStart;

    @FXML
    private Button buttonRules;

    private Navigator navigator;
    private GameSessionService sessionService;

    /**
     * Initializes JavaFX controls and persistence service after the FXML is loaded.
     */
    @FXML
    public void initialize() {
        sessionService = new GameSessionService(
                new FileGameSaveRepository(new FileObjectStore(), new FileTextStore())
        );
    }

    /**
     * Injects the navigator and checks once on startup for a resumable match.
     *
     * @param navigator application navigator
     */
    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
        if (!startupCheckDone) {
            startupCheckDone = true;
            Platform.runLater(this::promptResumeIfAvailable);
        }
    }

    /**
     * Handles the start button action, offering to resume when a saved game exists.
     *
     * @param event action event triggered by the start button
     */
    @FXML
    private void onStart(ActionEvent event) {
        if (navigator == null) {
            return;
        }
        Optional<SavedGame> saved = findResumableSafely();
        if (saved.isPresent()) {
            askResumeOrNew(saved.get(), true);
        } else {
            startFreshGame();
        }
    }

    /**
     * Handles the rules button action.
     *
     * @param event action event triggered by the rules button
     */
    @FXML
    private void onRules(ActionEvent event) {
        if (navigator != null) {
            navigator.showRules();
        }
    }

    private void promptResumeIfAvailable() {
        if (navigator == null) {
            return;
        }
        Optional<SavedGame> saved = findResumableSafely();
        saved.ifPresent(savedGame -> askResumeOrNew(savedGame, false));
    }

    private void askResumeOrNew(SavedGame savedGame, boolean calledFromStartButton) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Batalla Naval");
        alert.setHeaderText("Se encontró una partida guardada");
        alert.setContentText(
                "Jugador: " + savedGame.stats().nickname()
                        + "\nBarcos enemigos hundidos: " + savedGame.stats().sunkShips() + "/10"
                        + "\n\n¿Deseas continuar la partida anterior o iniciar una nueva?"
        );

        ButtonType continueBtn = new ButtonType("Continuar partida");
        ButtonType newGameBtn = new ButtonType("Nueva partida");
        ButtonType cancelBtn = new ButtonType(
                calledFromStartButton ? "Cancelar" : "Decidir después",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );
        alert.getButtonTypes().setAll(continueBtn, newGameBtn, cancelBtn);

        Optional<ButtonType> choice = alert.showAndWait();
        if (choice.isPresent() && choice.get() == continueBtn) {
            navigator.showGame(savedGame);
        } else if (choice.isPresent() && choice.get() == newGameBtn) {
            startFreshGame();
        }
    }

    private void startFreshGame() {
        Optional<String> nickname = askNickname();
        if (nickname.isEmpty()) {
            return;
        }
        deleteSaveSafely();
        navigator.showGame(nickname.get());
    }

    private Optional<String> askNickname() {
        TextInputDialog dialog = new TextInputDialog("Jugador");
        dialog.setTitle("Nueva Partida");
        dialog.setHeaderText("Ingresa tu nickname");
        dialog.setContentText("Capitán:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return Optional.empty();
        }
        String cleaned = result.get().trim();
        if (cleaned.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Nickname inválido",
                    "Debes escribir un nickname no vacío para iniciar la partida.");
            return Optional.empty();
        }
        return Optional.of(cleaned);
    }

    private Optional<SavedGame> findResumableSafely() {
        try {
            return sessionService.findResumableGame();
        } catch (PersistenceException e) {
            showAlert(Alert.AlertType.WARNING, "Archivo de guardado dañado",
                    "No se pudo leer la última partida guardada. Se iniciará una nueva.");
            return Optional.empty();
        }
    }

    private void deleteSaveSafely() {
        try {
            sessionService.deleteSave();
        } catch (PersistenceException e) {
            showAlert(Alert.AlertType.WARNING, "Aviso de guardado",
                    "No se pudo eliminar el archivo de guardado anterior.");
        }
    }

    private void showAlert(Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle("Batalla Naval");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}