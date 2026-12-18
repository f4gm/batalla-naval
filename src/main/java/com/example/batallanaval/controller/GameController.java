package com.example.batallanaval.controller;

import com.example.batallanaval.domain.Game;
import com.example.batallanaval.domain.GameStatus;
import com.example.batallanaval.domain.Turn;
import com.example.batallanaval.domain.board.Board;
import com.example.batallanaval.domain.board.Coordinate;
import com.example.batallanaval.domain.exception.InvalidPlacementException;
import com.example.batallanaval.domain.exception.InvalidShotException;
import com.example.batallanaval.domain.persistence.FileGameSaveRepository;
import com.example.batallanaval.domain.persistence.SavedGame;
import com.example.batallanaval.domain.ship.Orientation;
import com.example.batallanaval.domain.ship.Ship;
import com.example.batallanaval.domain.ship.ShipType;
import com.example.batallanaval.domain.shot.Shot;
import com.example.batallanaval.domain.shot.ShotResult;
import com.example.batallanaval.domain.shot.ShotStrategy;
import com.example.batallanaval.persistence.FileObjectStore;
import com.example.batallanaval.persistence.FileTextStore;
import com.example.batallanaval.persistence.exception.PersistenceException;
import com.example.batallanaval.service.GameSessionService;
import com.example.batallanaval.ui.figures.ShipFactory;
import com.example.batallanaval.ui.navigation.Navigable;
import com.example.batallanaval.ui.navigation.Navigator;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Controller for the main game view.
 * <p>
 * Manages board rendering, drag-and-drop fleet placement, rotation, opponent
 * board preview before the match starts, turns/shots, automatic persistence,
 * and navigation to Welcome or Game Over screens.
 * </p>
 */
public class GameController implements Navigable {

    private static final double CELL_SIZE = 34.0;
    private static final double DOCK_CELL_SIZE = 32.0;
    private static final double HEADER_SIZE = 24.0;
    private static final double BOARD_PX = Coordinate.BOARD_SIZE * CELL_SIZE;
    private static final int TOTAL_SHIPS = 10;

    @FXML
    private StackPane rootStack;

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

    private Navigator navigator;
    private GameSessionService sessionService;
    private final Random random = new Random();

    private BoardView playerBoardView;
    private BoardView enemyBoardView;

    private Board playerModelBoard;
    private Board machineModelBoard;
    private Game game;
    private String nickname = "Jugador";

    private final List<DockShip> dockShips = new ArrayList<>();
    private final List<PlacedShip> placedShips = new ArrayList<>();

    private Orientation placementOrientation = Orientation.HORIZONTAL;
    private DockShip selectedDockShip;
    private PlacedShip selectedPlacedShip;
    private Group activeGhost;

    private double dragStartX;
    private double dragStartY;
    private boolean isDraggingPlaced;

    private boolean matchStarted;
    private boolean enemyPreviewVisible;
    private PauseTransition gameOverDelay;

    /**
     * Initializes both 10x10 boards, the fleet dock, and a default match state.
     */
    @FXML
    public void initialize() {
        sessionService = new GameSessionService(
                new FileGameSaveRepository(new FileObjectStore(), new FileTextStore())
        );

        playerBoardView = buildBoardView(false);
        enemyBoardView = buildBoardView(true);
        mountBoard(playerBoard, playerBoardView.root);
        mountBoard(enemyBoard, enemyBoardView.root);

        initNewGame("Jugador");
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
     * Prepares a fresh match in the fleet placement phase.
     *
     * @param nickname player nickname
     */
    public void initNewGame(String nickname) {
        stopPendingTransition();
        this.nickname = (nickname == null || nickname.trim().isEmpty()) ? "Jugador" : nickname.trim();
        this.matchStarted = false;
        this.enemyPreviewVisible = false;
        this.placementOrientation = Orientation.HORIZONTAL;
        this.selectedDockShip = null;
        this.selectedPlacedShip = null;
        this.game = null;

        this.playerModelBoard = new Board();
        this.machineModelBoard = new Board();
        this.machineModelBoard.placeRandomly(random);

        placedShips.clear();
        clearAllLayers();
        buildFleetDock();

        playerLabel.setText("Capitán: " + this.nickname);
        statusLabel.setText("Arrastra los 10 barcos a tu territorio para iniciar.");
        updateSunkLabel();
        updateRotateButtonText();

        peekEnemy.setText("Ver Tablero Enemigo");
        peekEnemy.setDisable(false);
        rotateButton.setDisable(false);
        startGameButton.setDisable(true);
        playerBoardView.shipsPane.setMouseTransparent(false);
        enemyBoardView.cellsPane.setCursor(Cursor.DEFAULT);
    }

    /**
     * Restores an in-progress match directly into the combat phase.
     *
     * @param savedGame saved game state and player statistics
     */
    public void initResumedGame(SavedGame savedGame) {
        stopPendingTransition();
        this.nickname = savedGame.stats().nickname();
        this.game = sessionService.restoreGame(savedGame.state(), createMachineStrategy());
        this.playerModelBoard = game.getPlayerBoard();
        this.machineModelBoard = game.getMachineBoard();
        this.matchStarted = true;
        this.enemyPreviewVisible = false;
        this.selectedDockShip = null;
        this.selectedPlacedShip = null;

        placedShips.clear();
        fleetDock.getChildren().clear();
        dockShips.clear();
        clearAllLayers();

        playerLabel.setText("Capitán: " + this.nickname);
        rotateButton.setDisable(true);
        peekEnemy.setDisable(true);
        peekEnemy.setText("Ver Tablero Enemigo");
        startGameButton.setDisable(true);
        playerBoardView.shipsPane.setMouseTransparent(true);
        enemyBoardView.cellsPane.setCursor(Cursor.HAND);

        renderShipsFromBoard(playerModelBoard, playerBoardView.shipsPane, false);
        renderShotsFromBoard(playerModelBoard, playerBoardView.shotsPane, null);
        renderShotsFromBoard(machineModelBoard, enemyBoardView.shotsPane, enemyBoardView.shipsPane);
        updateSunkLabel();

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            handleMatchFinished();
        } else if (game.getTurn() == Turn.MACHINE) {
            runMachineTurn();
        } else {
            statusLabel.setText("Partida reanudada. ¡Es tu turno de disparar!");
        }
    }

    /**
     * Navigates back to the welcome screen.
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onBackToMenu(ActionEvent event) {
        stopPendingTransition();
        if (navigator != null) {
            navigator.showWelcome();
        }
    }

    /**
     * Rotates the currently selected placed ship, or toggles orientation for the next ship.
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onRotateShip(ActionEvent event) {
        if (matchStarted) {
            return;
        }
        if (selectedPlacedShip != null) {
            rotatePlacedShip(selectedPlacedShip);
            return;
        }
        placementOrientation = (placementOrientation == Orientation.HORIZONTAL)
                ? Orientation.VERTICAL
                : Orientation.HORIZONTAL;
        updateRotateButtonText();
        statusLabel.setText("Orientación para colocar: "
                + (placementOrientation == Orientation.HORIZONTAL ? "Horizontal" : "Vertical"));
    }

    /**
     * Shows or hides the opponent fleet before the match starts (HU-3).
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onToggleEnemy(ActionEvent event) {
        if (matchStarted) {
            return;
        }
        enemyPreviewVisible = !enemyPreviewVisible;
        enemyBoardView.shipsPane.getChildren().clear();
        if (enemyPreviewVisible) {
            renderShipsFromBoard(machineModelBoard, enemyBoardView.shipsPane, false);
            peekEnemy.setText("Ocultar Tablero Enemigo");
            statusLabel.setText("Mostrando flota enemiga (vista previa).");
        } else {
            peekEnemy.setText("Ver Tablero Enemigo");
            statusLabel.setText("Flota enemiga oculta.");
        }
    }

    /**
     * Locks fleet placement, hides enemy preview, creates the match, and saves initial state.
     *
     * @param event action event triggered by the button
     */
    @FXML
    private void onStartGame(ActionEvent event) {
        if (matchStarted) {
            return;
        }
        if (placedShips.size() < TOTAL_SHIPS) {
            statusLabel.setText("Coloca los " + TOTAL_SHIPS + " barcos antes de iniciar.");
            return;
        }

        matchStarted = true;
        enemyPreviewVisible = false;
        enemyBoardView.shipsPane.getChildren().clear();
        clearGhostDrag();
        selectedDockShip = null;
        selectedPlacedShip = null;
        renderPlacedShips();

        rotateButton.setDisable(true);
        peekEnemy.setDisable(true);
        peekEnemy.setText("Ver Tablero Enemigo");
        startGameButton.setDisable(true);
        playerBoardView.shipsPane.setMouseTransparent(true);
        enemyBoardView.cellsPane.setCursor(Cursor.HAND);

        game = new Game(playerModelBoard, machineModelBoard, createMachineStrategy());
        saveGameSafely();
        statusLabel.setText("¡Partida iniciada! Tu turno: dispara al enemigo.");
    }

    private void handleEnemyCellClick(Coordinate target) {
        if (!matchStarted || game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }
        if (game.getTurn() != Turn.PLAYER) {
            return;
        }
        if (machineModelBoard.hasShot(target)) {
            statusLabel.setText("Ya disparaste en " + formatCoord(target) + ". Elige otra casilla.");
            return;
        }

        ShotResult result;
        try {
            result = game.playerShoot(target);
        } catch (InvalidShotException | IllegalStateException e) {
            statusLabel.setText(e.getMessage());
            return;
        }

        renderShotsFromBoard(machineModelBoard, enemyBoardView.shotsPane, enemyBoardView.shipsPane);
        updateSunkLabel();
        saveGameSafely();

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            handleMatchFinished();
            return;
        }

        switch (result) {
            case WATER -> {
                statusLabel.setText("Agua en " + formatCoord(target) + ". Turno de la máquina...");
                runMachineTurn();
            }
            case HIT -> statusLabel.setText("¡Tocado en " + formatCoord(target) + "! Vuelves a disparar.");
            case SUNK -> statusLabel.setText("¡Hundiste un barco en " + formatCoord(target) + "! Vuelves a disparar.");
        }
    }

    private void runMachineTurn() {
        List<Shot> shots = game.playMachineTurn();
        renderShotsFromBoard(playerModelBoard, playerBoardView.shotsPane, null);
        saveGameSafely();

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            handleMatchFinished();
            return;
        }
        statusLabel.setText("La máquina realizó " + shots.size()
                + (shots.size() == 1 ? " disparo" : " disparos")
                + ". ¡Es tu turno!");
    }

    private void handleMatchFinished() {
        enemyBoardView.cellsPane.setCursor(Cursor.DEFAULT);
        updateSunkLabel();

        boolean playerWon = game.getStatus() == GameStatus.PLAYER_WON;
        if (!playerWon) {
            renderShipsFromBoard(machineModelBoard, enemyBoardView.shipsPane, false);
            renderShotsFromBoard(machineModelBoard, enemyBoardView.shotsPane, null);
        }

        statusLabel.setText(playerWon
                ? "¡Victoria! Hundiste toda la flota enemiga."
                : "Derrota: la máquina hundió tu flota.");

        int sunk = countSunkShips(machineModelBoard);

        gameOverDelay = new PauseTransition(Duration.seconds(playerWon ? 0.9 : 1.1));
        gameOverDelay.setOnFinished(ev -> {
            if (navigator != null) {
                navigator.showGameOver(playerWon, nickname, sunk);
            }
        });
        gameOverDelay.play();
    }

    private void buildFleetDock() {
        fleetDock.getChildren().clear();
        dockShips.clear();

        record DockEntry(ShipType type, double x, double y) {}
        List<DockEntry> layout = List.of(
                new DockEntry(ShipType.CARRIER, 10, 12),
                new DockEntry(ShipType.SUBMARINE, 10, 56),
                new DockEntry(ShipType.SUBMARINE, 10, 100),
                new DockEntry(ShipType.DESTROYER, 10, 144),
                new DockEntry(ShipType.DESTROYER, 86, 144),
                new DockEntry(ShipType.DESTROYER, 10, 188),
                new DockEntry(ShipType.FRIGATE, 10, 232),
                new DockEntry(ShipType.FRIGATE, 50, 232),
                new DockEntry(ShipType.FRIGATE, 90, 232),
                new DockEntry(ShipType.FRIGATE, 130, 232)
        );

        for (DockEntry entry : layout) {
            Group node = createInteractiveShip(entry.type(), DOCK_CELL_SIZE, Orientation.HORIZONTAL);
            node.setLayoutX(entry.x());
            node.setLayoutY(entry.y());
            node.setCursor(Cursor.OPEN_HAND);

            DockShip dockShip = new DockShip(entry.type(), node);
            bindDockEvents(dockShip);
            dockShips.add(dockShip);
            fleetDock.getChildren().add(node);
        }
    }

    private void bindDockEvents(DockShip dockShip) {
        dockShip.node.setOnMousePressed(e -> {
            if (matchStarted || e.getButton() != MouseButton.PRIMARY || dockShip.placed) {
                return;
            }
            e.consume();
            selectDockShip(dockShip);
            dockShip.node.setCursor(Cursor.CLOSED_HAND);
            startGhostDrag(dockShip.type, placementOrientation, e);
        });

        dockShip.node.setOnMouseDragged(e -> {
            if (matchStarted || e.getButton() != MouseButton.PRIMARY || dockShip.placed) {
                return;
            }
            e.consume();
            updateGhostDrag(dockShip.type, placementOrientation, e, null);
        });

        dockShip.node.setOnMouseReleased(e -> {
            if (matchStarted || e.getButton() != MouseButton.PRIMARY || dockShip.placed) {
                return;
            }
            e.consume();
            dockShip.node.setCursor(Cursor.OPEN_HAND);
            Coordinate start = getBoardCoordinate(e);
            clearGhostDrag();

            if (start == null) {
                return;
            }
            try {
                playerModelBoard.placeShip(dockShip.type, start, placementOrientation);
                PlacedShip placed = new PlacedShip(dockShip, dockShip.type, start, placementOrientation);
                placedShips.add(placed);
                dockShip.placed = true;
                dockShip.node.setVisible(false);
                selectedDockShip = null;
                selectedPlacedShip = placed;
                renderPlacedShips();
                updatePlacementProgress();
            } catch (InvalidPlacementException ex) {
                statusLabel.setText(ex.getMessage());
            }
        });
    }

    private void bindPlacedEvents(PlacedShip entry, Group node) {
        node.setOnMousePressed(e -> {
            if (matchStarted) {
                return;
            }
            e.consume();
            if (e.getButton() == MouseButton.SECONDARY) {
                rotatePlacedShip(entry);
                return;
            }
            if (e.getButton() == MouseButton.PRIMARY) {
                selectPlacedShip(entry);
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                isDraggingPlaced = false;
            }
        });

        node.setOnMouseDragged(e -> {
            if (matchStarted || e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            e.consume();
            if (!isDraggingPlaced) {
                if (Math.hypot(e.getSceneX() - dragStartX, e.getSceneY() - dragStartY) > 4.0) {
                    isDraggingPlaced = true;
                    node.setOpacity(0.25);
                    startGhostDrag(entry.type, entry.orientation, e);
                }
            }
            if (isDraggingPlaced) {
                updateGhostDrag(entry.type, entry.orientation, e, entry);
            }
        });

        node.setOnMouseReleased(e -> {
            if (matchStarted || e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            e.consume();
            if (!isDraggingPlaced) {
                return;
            }
            isDraggingPlaced = false;
            Coordinate target = getBoardCoordinate(e);
            clearGhostDrag();
            node.setOpacity(1.0);

            if (target == null) {
                returnShipToDock(entry);
                return;
            }
            moveOrRotatePlacedShip(entry, target, entry.orientation);
        });
    }

    private void rotatePlacedShip(PlacedShip entry) {
        Orientation newOrientation = (entry.orientation == Orientation.HORIZONTAL)
                ? Orientation.VERTICAL
                : Orientation.HORIZONTAL;
        moveOrRotatePlacedShip(entry, entry.start, newOrientation);
    }

    private void moveOrRotatePlacedShip(PlacedShip entry, Coordinate newStart, Orientation newOrientation) {
        Board candidate = buildBoardExcluding(entry);
        try {
            candidate.placeShip(entry.type, newStart, newOrientation);
            entry.start = newStart;
            entry.orientation = newOrientation;
            playerModelBoard = candidate;
            selectedPlacedShip = entry;
            renderPlacedShips();
            statusLabel.setText("Barco reubicado en " + formatCoord(newStart) + ".");
        } catch (InvalidPlacementException ex) {
            statusLabel.setText("No se puede colocar ahí: " + ex.getMessage());
        }
    }

    private void returnShipToDock(PlacedShip entry) {
        placedShips.remove(entry);
        playerModelBoard = buildBoardExcluding(entry);
        entry.dockShip.placed = false;
        entry.dockShip.node.setVisible(true);
        if (selectedPlacedShip == entry) {
            selectedPlacedShip = null;
        }
        renderPlacedShips();
        updatePlacementProgress();
        statusLabel.setText("Barco devuelto al muelle.");
    }

    private Board buildBoardExcluding(PlacedShip excluded) {
        Board board = new Board();
        for (PlacedShip placed : placedShips) {
            if (placed == excluded) {
                continue;
            }
            try {
                board.placeShip(placed.type, placed.start, placed.orientation);
            } catch (InvalidPlacementException ex) {
                throw new IllegalStateException("Estado interno inválido en el tablero", ex);
            }
        }
        return board;
    }

    private boolean canPlace(ShipType type, Coordinate start, Orientation orientation, PlacedShip excluded) {
        Board temp = buildBoardExcluding(excluded);
        try {
            temp.placeShip(type, start, orientation);
            return true;
        } catch (InvalidPlacementException e) {
            return false;
        }
    }

    private void startGhostDrag(ShipType type, Orientation orientation, MouseEvent e) {
        clearGhostDrag();
        activeGhost = ShipFactory.createShip(toVisualType(type), CELL_SIZE, orientation == Orientation.VERTICAL);
        activeGhost.setOpacity(0.75);
        activeGhost.setMouseTransparent(true);
        dragOverlay.getChildren().add(activeGhost);
        moveGhostTo(e);
    }

    private void updateGhostDrag(ShipType type, Orientation orientation, MouseEvent e, PlacedShip excluded) {
        if (activeGhost == null) {
            return;
        }
        moveGhostTo(e);
        Coordinate start = getBoardCoordinate(e);
        drawPlacementPreview(type, start, orientation, excluded);
    }

    private void moveGhostTo(MouseEvent e) {
        Point2D local = dragOverlay.sceneToLocal(e.getSceneX(), e.getSceneY());
        activeGhost.setLayoutX(local.getX() - CELL_SIZE / 2.0);
        activeGhost.setLayoutY(local.getY() - CELL_SIZE / 2.0);
    }

    private void clearGhostDrag() {
        if (activeGhost != null) {
            dragOverlay.getChildren().remove(activeGhost);
            activeGhost = null;
        }
        playerBoardView.previewPane.getChildren().clear();
    }

    private void drawPlacementPreview(ShipType type, Coordinate start, Orientation orientation, PlacedShip excluded) {
        playerBoardView.previewPane.getChildren().clear();
        if (start == null) {
            return;
        }
        boolean valid = canPlace(type, start, orientation, excluded);
        Color fill = valid ? Color.rgb(76, 175, 80, 0.45) : Color.rgb(244, 67, 54, 0.45);
        Color stroke = valid ? Color.web("#81c784") : Color.web("#e57373");

        for (int i = 0; i < type.getSize(); i++) {
            int r = start.row() + (orientation == Orientation.VERTICAL ? i : 0);
            int c = start.col() + (orientation == Orientation.HORIZONTAL ? i : 0);
            if (r >= 0 && r < Coordinate.BOARD_SIZE && c >= 0 && c < Coordinate.BOARD_SIZE) {
                Rectangle rect = new Rectangle(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                rect.setFill(fill);
                rect.setStroke(stroke);
                playerBoardView.previewPane.getChildren().add(rect);
            }
        }
    }

    private void renderPlacedShips() {
        playerBoardView.shipsPane.getChildren().clear();
        DropShadow selectedGlow = new DropShadow(10, Color.web("#ffd54f"));

        for (PlacedShip entry : placedShips) {
            Group node = createInteractiveShip(entry.type, CELL_SIZE, entry.orientation);
            node.setLayoutX(entry.start.col() * CELL_SIZE);
            node.setLayoutY(entry.start.row() * CELL_SIZE);
            if (!matchStarted) {
                node.setCursor(Cursor.OPEN_HAND);
                if (entry == selectedPlacedShip) {
                    node.setEffect(selectedGlow);
                }
                bindPlacedEvents(entry, node);
            }
            playerBoardView.shipsPane.getChildren().add(node);
        }
    }

    private void renderShipsFromBoard(Board board, Pane shipsPane, boolean onlySunk) {
        shipsPane.getChildren().clear();
        for (Ship ship : board.getShips()) {
            if (onlySunk && !ship.isSunk()) {
                continue;
            }
            Coordinate start = getStartCoordinate(ship);
            boolean vertical = isVertical(ship);
            Group node = ShipFactory.createShip(toVisualType(ship.getType()), CELL_SIZE, vertical);
            node.setLayoutX(start.col() * CELL_SIZE);
            node.setLayoutY(start.row() * CELL_SIZE);
            shipsPane.getChildren().add(node);
        }
    }

    private void renderShotsFromBoard(Board board, Pane shotsPane, Pane revealSunkShipsPane) {
        if (revealSunkShipsPane != null) {
            renderShipsFromBoard(board, revealSunkShipsPane, true);
        }
        shotsPane.getChildren().clear();

        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                Coordinate coord = new Coordinate(row, col);
                if (!board.hasShot(coord)) {
                    continue;
                }
                Optional<Ship> shipOpt = board.getShipAt(coord);
                Group marker;
                if (shipOpt.isEmpty()) {
                    marker = ShipFactory.createWaterMarker(CELL_SIZE);
                } else if (shipOpt.get().isSunk()) {
                    marker = ShipFactory.createSunkMarker(CELL_SIZE);
                } else {
                    marker = ShipFactory.createHitMarker(CELL_SIZE);
                }
                marker.setLayoutX(col * CELL_SIZE);
                marker.setLayoutY(row * CELL_SIZE);
                shotsPane.getChildren().add(marker);
            }
        }
    }

    private void selectDockShip(DockShip dockShip) {
        selectedPlacedShip = null;
        selectedDockShip = dockShip;
        DropShadow glow = new DropShadow(10, Color.web("#ffd54f"));
        for (DockShip d : dockShips) {
            d.node.setEffect(d == selectedDockShip ? glow : null);
        }
        renderPlacedShips();
    }

    private void selectPlacedShip(PlacedShip entry) {
        selectedDockShip = null;
        selectedPlacedShip = entry;
        for (DockShip d : dockShips) {
            d.node.setEffect(null);
        }
        renderPlacedShips();
    }

    private void updatePlacementProgress() {
        int remaining = TOTAL_SHIPS - placedShips.size();
        startGameButton.setDisable(remaining > 0);
        if (remaining == 0) {
            statusLabel.setText("¡Flota completa! Presiona Iniciar Partida.");
        } else {
            statusLabel.setText("Barcos restantes por colocar: " + remaining);
        }
    }

    private void updateRotateButtonText() {
        rotateButton.setText(placementOrientation == Orientation.HORIZONTAL
                ? "Rotar Barco (H)"
                : "Rotar Barco (V)");
    }

    private void updateSunkLabel() {
        sunkLabel.setText("Barcos enemigos hundidos: " + countSunkShips(machineModelBoard) + "/" + TOTAL_SHIPS);
    }

    private void clearAllLayers() {
        clearGhostDrag();
        playerBoardView.shipsPane.getChildren().clear();
        playerBoardView.shotsPane.getChildren().clear();
        enemyBoardView.shipsPane.getChildren().clear();
        enemyBoardView.shotsPane.getChildren().clear();
    }

    private void mountBoard(VBox container, Node boardNode) {
        if (container.getChildren().size() > 1) {
            container.getChildren().remove(1, container.getChildren().size());
        }
        container.getChildren().add(boardNode);
    }

    private BoardView buildBoardView(boolean interactiveEnemy) {
        Pane root = new Pane();
        double totalSize = HEADER_SIZE + BOARD_PX;
        root.setPrefSize(totalSize, totalSize);
        root.setMinSize(totalSize, totalSize);
        root.setMaxSize(totalSize, totalSize);

        for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
            Label header = new Label(String.valueOf((char) ('A' + col)));
            header.setAlignment(Pos.CENTER);
            header.setPrefSize(CELL_SIZE, HEADER_SIZE);
            header.setLayoutX(HEADER_SIZE + col * CELL_SIZE);
            header.setLayoutY(0);
            root.getChildren().add(header);
        }

        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            Label header = new Label(String.valueOf(row + 1));
            header.setAlignment(Pos.CENTER);
            header.setPrefSize(HEADER_SIZE, CELL_SIZE);
            header.setLayoutX(0);
            header.setLayoutY(HEADER_SIZE + row * CELL_SIZE);
            root.getChildren().add(header);
        }

        Pane cellsPane = new Pane();
        Pane previewPane = new Pane();
        Pane shipsPane = new Pane();
        Pane shotsPane = new Pane();

        for (Pane layer : List.of(cellsPane, previewPane, shipsPane, shotsPane)) {
            layer.setPrefSize(BOARD_PX, BOARD_PX);
        }
        previewPane.setMouseTransparent(true);
        shotsPane.setMouseTransparent(true);
        if (interactiveEnemy) {
            shipsPane.setMouseTransparent(true);
        }

        for (int row = 0; row < Coordinate.BOARD_SIZE; row++) {
            for (int col = 0; col < Coordinate.BOARD_SIZE; col++) {
                Rectangle cell = new Rectangle(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                cell.setFill(Color.web("#133b5c"));
                cell.setStroke(Color.web("#29628a"));
                cell.setStrokeType(StrokeType.INSIDE);
                cell.setStrokeWidth(1.0);

                if (interactiveEnemy) {
                    Coordinate coord = new Coordinate(row, col);
                    cell.setOnMouseEntered(e -> {
                        if (matchStarted && game != null && game.getStatus() == GameStatus.IN_PROGRESS
                                && !machineModelBoard.hasShot(coord)) {
                            cell.setFill(Color.web("#1d5885"));
                        }
                    });
                    cell.setOnMouseExited(e -> cell.setFill(Color.web("#133b5c")));
                    cell.setOnMouseClicked(e -> handleEnemyCellClick(coord));
                }
                cellsPane.getChildren().add(cell);
            }
        }

        StackPane gridStack = new StackPane(cellsPane, previewPane, shipsPane, shotsPane);
        gridStack.setLayoutX(HEADER_SIZE);
        gridStack.setLayoutY(HEADER_SIZE);
        gridStack.setPrefSize(BOARD_PX, BOARD_PX);
        root.getChildren().add(gridStack);

        return new BoardView(root, cellsPane, previewPane, shipsPane, shotsPane);
    }

    private Group createInteractiveShip(ShipType type, double cellSize, Orientation orientation) {
        Group visual = ShipFactory.createShip(
                toVisualType(type), cellSize, orientation == Orientation.VERTICAL
        );
        Rectangle hitBox = new Rectangle(0, 0, type.getSize() * cellSize, cellSize);
        hitBox.setFill(Color.TRANSPARENT);
        visual.getChildren().add(0, hitBox);
        return visual;
    }

    private Coordinate getBoardCoordinate(MouseEvent e) {
        Point2D pt = playerBoardView.cellsPane.sceneToLocal(e.getSceneX(), e.getSceneY());
        if (pt.getX() < 0 || pt.getY() < 0 || pt.getX() >= BOARD_PX || pt.getY() >= BOARD_PX) {
            return null;
        }
        int row = (int) (pt.getY() / CELL_SIZE);
        int col = (int) (pt.getX() / CELL_SIZE);
        return new Coordinate(row, col);
    }

    private Coordinate getStartCoordinate(Ship ship) {
        return ship.getCells().stream()
                .min(Comparator.comparingInt(Coordinate::row).thenComparingInt(Coordinate::col))
                .orElseThrow();
    }

    private boolean isVertical(Ship ship) {
        List<Coordinate> cells = ship.getCells();
        return cells.size() > 1 && cells.get(0).col() == cells.get(1).col();
    }

    private ShipFactory.ShipType toVisualType(ShipType domainType) {
        return switch (domainType) {
            case CARRIER -> ShipFactory.ShipType.AIRCRAFT_CARRIER;
            case SUBMARINE -> ShipFactory.ShipType.SUBMARINE;
            case DESTROYER -> ShipFactory.ShipType.DESTROYER;
            case FRIGATE -> ShipFactory.ShipType.FRIGATE;
        };
    }

    private ShotStrategy createMachineStrategy() {
        // Si ya tienes una clase concreta en domain.shot (ej. RandomShotStrategy),
        // puedes reemplazar este bloque por: return new RandomShotStrategy();
        return board -> {
            List<Coordinate> available = new ArrayList<>();
            for (int r = 0; r < Coordinate.BOARD_SIZE; r++) {
                for (int c = 0; c < Coordinate.BOARD_SIZE; c++) {
                    Coordinate coord = new Coordinate(r, c);
                    if (!board.hasShot(coord)) {
                        available.add(coord);
                    }
                }
            }
            if (available.isEmpty()) {
                throw new IllegalStateException("No quedan casillas disponibles para disparar.");
            }
            return available.get(random.nextInt(available.size()));
        };
    }

    private void saveGameSafely() {
        if (game == null) {
            return;
        }
        try {
            sessionService.save(game, nickname);
        } catch (PersistenceException e) {
            System.err.println("Error al guardar la partida: " + e.getMessage());
        }
    }

    private int countSunkShips(Board board) {
        return (int) board.getShips().stream().filter(Ship::isSunk).count();
    }

    private String formatCoord(Coordinate c) {
        return String.valueOf((char) ('A' + c.col())) + (c.row() + 1);
    }

    private void stopPendingTransition() {
        if (gameOverDelay != null) {
            gameOverDelay.stop();
            gameOverDelay = null;
        }
    }

    private record BoardView(Pane root, Pane cellsPane, Pane previewPane, Pane shipsPane, Pane shotsPane) {}

    private static class DockShip {
        final ShipType type;
        final Group node;
        boolean placed;

        DockShip(ShipType type, Group node) {
            this.type = type;
            this.node = node;
        }
    }

    private static class PlacedShip {
        final DockShip dockShip;
        final ShipType type;
        Coordinate start;
        Orientation orientation;

        PlacedShip(DockShip dockShip, ShipType type, Coordinate start, Orientation orientation) {
            this.dockShip = dockShip;
            this.type = type;
            this.start = start;
            this.orientation = orientation;
        }
    }
}