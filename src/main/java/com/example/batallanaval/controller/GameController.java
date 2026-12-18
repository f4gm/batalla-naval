package com.example.batallanaval.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.fxml.FXML;

/**
 * Controller for the main game view.
 * <p>
 * Manages board display, fleet placement controls, and player actions during
 * setup and gameplay.
 * </p>
 */
public class GameController {

    @FXML
    private  StackPane rootStack;

    @FXML
    private Label playerLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label sunkLabel;

    @FXML
    private Pane fleetDock;

    @FXML
    private Button rotateButton;

    @FXML
    private Button peekEnemy;

    @FXML
    private Button startGameButton;

    @FXML
    private VBox playerBoard;

    @FXML
    private VBox enemyBoard;

    @FXML
    private Pane dragOverlay;

    /**
     * Initializes the game view components after the FXML is loaded.
     */
    @FXML
    public void initialize(){

    }

    /**
     * Handles the click event on the "Menu Principal" button.
     *
     * @param event the action event triggered by the button
     */
    @FXML
    private void onBackToMenu(ActionEvent event) {
        // TODO: Navigate back to Welcome view
    }

    /**
     * Handles the click event on the "Rotar Barco" button.
     *
     * @param event the action event triggered by the button
     */
    @FXML
    private void onRotateShip(ActionEvent event) {
        // TODO: Rotate selected ship orientation
    }

    /**
     * Handles the click event on the "Ver Tablero Enemigo" button.
     *
     * @param event the action event triggered by the button
     */
    @FXML
    private void onToggleEnemy(ActionEvent event) {
        // TODO: Show or hide opponent board preview before game starts
    }

    /**
     * Handles the click event on the "Iniciar Partida" button.
     *
     * @param event the action event triggered by the button
     */
    @FXML
    private void onStartGame(ActionEvent event) {
        // TODO: Lock fleet placement and start the match
    }
}

