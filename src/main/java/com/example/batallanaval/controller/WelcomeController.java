package com.example.batallanaval.controller;

import com.example.batallanaval.ui.navigation.Navigable;
import com.example.batallanaval.ui.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Controller for the welcome screen.
 * <p>
 * Handles the initial actions available to the player, such as starting the
 * game flow or opening the rules window.
 * </p>
 */
public class WelcomeController implements Navigable {

    @FXML
    private Label welcomeText;

    @FXML
    private Button buttonStart;

    @FXML
    private Button buttonRules;

    private Navigator navigator;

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
     * Handles the start button action.
     *
     * @param event action event triggered by the start button
     */
    @FXML
    private void onStart(ActionEvent event){
    }

    /**
     * Handles the rules button action.
     *
     * @param event action event triggered by the rules button
     */
    @FXML
    private void onRules(ActionEvent event){
    }

    /**
     * Initializes JavaFX controls after the FXML is loaded.
     */
    @FXML
    public void initialize(){

    }
}
