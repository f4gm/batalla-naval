package com.example.batallanaval.controller;

import com.example.batallanaval.service.navigation.Navigable;
import com.example.batallanaval.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class WelcomeController implements Navigable {

    @FXML
    private Label welcomeText;

    @FXML
    private Button buttonStart;

    @FXML
    private Button buttonRules;

    private Navigator navigator;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void onStart(ActionEvent event){
    }

    @FXML
    private void onRules(ActionEvent event){
    }

    @FXML
    public void initialize(){

    }



}
