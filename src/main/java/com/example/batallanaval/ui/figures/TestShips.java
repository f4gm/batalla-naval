package com.example.batallanaval.ui.figures;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * Test application to preview the 2D ship shapes and shot markers in IntelliJ IDEA.
 */
public class TestShips extends Application {

    private static final int ROWS = 10;
    private static final int COLUMNS = 10;
    private static final double CELL_SIZE = 44.0;

    /**
     * Initializes and displays the 10x10 preview board with horizontal ships,
     * vertical ships, and shot state markers.
     *
     * @param stage the primary stage for this application
     */
    @Override
    public void start(Stage stage) {
        Pane board = new Pane();
        board.setPrefSize(COLUMNS * CELL_SIZE, ROWS * CELL_SIZE);
        board.setStyle("-fx-background-color: #0d2538;");

        // 1. Render the 10x10 sea grid cells
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Rectangle cell = new Rectangle(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                cell.setFill(Color.web("#133b5c"));
                cell.setStroke(Color.web("#29628a"));
                board.getChildren().add(cell);
            }
        }

        // 2. Place horizontal ships
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.AIRCRAFT_CARRIER, CELL_SIZE, false), 0, 1);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.SUBMARINE, CELL_SIZE, false), 2, 1);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.DESTROYER, CELL_SIZE, false), 4, 1);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.FRIGATE, CELL_SIZE, false), 6, 1);

        // 3. Place vertical ships
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.AIRCRAFT_CARRIER, CELL_SIZE, true), 1, 8);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.SUBMARINE, CELL_SIZE, true), 2, 6);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.DESTROYER, CELL_SIZE, true), 6, 4);
        placeOnBoard(board, ShipFactory.createShip(ShipFactory.ShipType.FRIGATE, CELL_SIZE, true), 8, 2);

        // 4. Sample shot markers
        placeOnBoard(board, ShipFactory.createWaterMarker(CELL_SIZE), 1, 4);
        placeOnBoard(board, ShipFactory.createHitMarker(CELL_SIZE), 2, 2);
        placeOnBoard(board, ShipFactory.createSunkMarker(CELL_SIZE), 6, 1);

        stage.setTitle("2D Shapes Preview - Battleship");
        stage.setScene(new Scene(board));
        stage.show();
    }

    /**
     * Positions a graphical node at the specified (row, column) coordinate on the board.
     *
     * @param board the parent {@link Pane} representing the board
     * @param shape the 2D {@link Group} to place
     * @param row   target row index (0-9)
     * @param col   target column index (0-9)
     */
    private void placeOnBoard(Pane board, Group shape, int row, int col) {
        shape.setLayoutX(col * CELL_SIZE);
        shape.setLayoutY(row * CELL_SIZE);
        board.getChildren().add(shape);
    }

    /**
     * Launches the JavaFX preview application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}