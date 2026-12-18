package com.example.batallanaval.ui.figures;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

/**
 * Factory class for generating 2D geometric shapes representing the ship fleet
 * and shot markers on 10x10 game boards using JavaFX primitives.
 */
public class ShipFactory {

    /**
     * Available vessel types in the game categorized by their length in grid cells.
     */
    public enum ShipType {
        AIRCRAFT_CARRIER(4),
        SUBMARINE(3),
        DESTROYER(2),
        FRIGATE(1);

        private final int cells;

        /**
         * Constructs a ship type with the specified grid cell length.
         *
         * @param cells number of grid cells occupied by the ship
         */
        ShipType(int cells) {
            this.cells = cells;
        }

        /**
         * Returns the number of grid cells occupied by this ship type.
         *
         * @return ship length in cells
         */
        public int getCells() {
            return cells;
        }
    }

    /**
     * Creates a 2D ship shape based on its type, cell size, and orientation.
     *
     * @param type     the type of ship to build
     * @param cellSize the size in pixels of each square grid cell
     * @param vertical {@code true} for vertical orientation; {@code false} for horizontal
     * @return a {@link Group} containing the 2D primitives aligned to the board grid
     */
    public static Group createShip(ShipType type, double cellSize, boolean vertical) {
        Group ship = switch (type) {
            case AIRCRAFT_CARRIER -> buildAircraftCarrier(cellSize);
            case SUBMARINE -> buildSubmarine(cellSize);
            case DESTROYER -> buildDestroyer(cellSize);
            case FRIGATE -> buildFrigate(cellSize);
        };

        if (vertical) {
            // Rotates 90 degrees around the center of the first cell [0,0]
            // so the ship stays accurately aligned within the board column.
            ship.getTransforms().add(new Rotate(90, cellSize / 2.0, cellSize / 2.0));
        }

        return ship;
    }

    /**
     * Builds a 4-cell Aircraft Carrier (polygonal hull, dashed runway, control tower, and helipad).
     *
     * @param c size of a single grid cell in pixels
     * @return graphical {@link Group} of the aircraft carrier in horizontal orientation
     */
    private static Group buildAircraftCarrier(double c) {
        double w = c * 4;
        double h = c;

        Polygon hull = new Polygon(
                w * 0.04, h * 0.22,
                w * 0.82, h * 0.14,
                w * 0.96, h * 0.32,
                w * 0.96, h * 0.68,
                w * 0.82, h * 0.86,
                w * 0.04, h * 0.78
        );
        hull.setFill(Color.web("#455a64"));
        hull.setStroke(Color.web("#cfd8dc"));
        hull.setStrokeWidth(1.5);

        Polygon runway = new Polygon(
                w * 0.08, h * 0.34,
                w * 0.88, h * 0.26,
                w * 0.91, h * 0.64,
                w * 0.08, h * 0.68
        );
        runway.setFill(Color.web("#37474f"));

        Line runwayLine = new Line(w * 0.12, h * 0.51, w * 0.86, h * 0.45);
        runwayLine.setStroke(Color.WHITE);
        runwayLine.setStrokeWidth(1.4);
        runwayLine.getStrokeDashArray().addAll(6.0, 4.0);

        Rectangle controlTower = new Rectangle(w * 0.52, h * 0.12, w * 0.14, h * 0.20);
        controlTower.setArcWidth(4);
        controlTower.setArcHeight(4);
        controlTower.setFill(Color.web("#78909c"));
        controlTower.setStroke(Color.web("#eceff1"));

        Circle helipad = new Circle(w * 0.24, h * 0.50, h * 0.16);
        helipad.setFill(Color.TRANSPARENT);
        helipad.setStroke(Color.web("#ffd54f"));
        helipad.setStrokeWidth(1.5);

        return new Group(hull, runway, runwayLine, controlTower, helipad);
    }

    /**
     * Builds a 3-cell Submarine (rounded hull, tail fins, sail, and hatches).
     *
     * @param c size of a single grid cell in pixels
     * @return graphical {@link Group} of the submarine in horizontal orientation
     */
    private static Group buildSubmarine(double c) {
        double w = c * 3;
        double h = c;

        Polygon tailFins = new Polygon(
                w * 0.05, h * 0.18,
                w * 0.16, h * 0.34,
                w * 0.16, h * 0.66,
                w * 0.05, h * 0.82
        );
        tailFins.setFill(Color.web("#37474f"));
        tailFins.setStroke(Color.web("#90a4ae"));

        Rectangle hull = new Rectangle(w * 0.08, h * 0.24, w * 0.86, h * 0.52);
        hull.setArcWidth(h * 0.52);
        hull.setArcHeight(h * 0.52);
        hull.setFill(Color.web("#546e7a"));
        hull.setStroke(Color.web("#cfd8dc"));
        hull.setStrokeWidth(1.5);

        Rectangle sail = new Rectangle(w * 0.44, h * 0.34, w * 0.20, h * 0.32);
        sail.setArcWidth(10);
        sail.setArcHeight(10);
        sail.setFill(Color.web("#78909c"));
        sail.setStroke(Color.web("#eceff1"));

        Circle hatch1 = new Circle(w * 0.25, h * 0.50, h * 0.06, Color.web("#b0bec5"));
        Circle hatch2 = new Circle(w * 0.33, h * 0.50, h * 0.06, Color.web("#b0bec5"));
        Circle hatch3 = new Circle(w * 0.74, h * 0.50, h * 0.06, Color.web("#b0bec5"));

        return new Group(tailFins, hull, sail, hatch1, hatch2, hatch3);
    }

    /**
     * Builds a 2-cell Destroyer (pointed bow hull, central bridge, and turret).
     *
     * @param c size of a single grid cell in pixels
     * @return graphical {@link Group} of the destroyer in horizontal orientation
     */
    private static Group buildDestroyer(double c) {
        double w = c * 2;
        double h = c;

        Polygon hull = new Polygon(
                w * 0.06, h * 0.24,
                w * 0.72, h * 0.20,
                w * 0.95, h * 0.50,
                w * 0.72, h * 0.80,
                w * 0.06, h * 0.76
        );
        hull.setFill(Color.web("#607d8b"));
        hull.setStroke(Color.web("#eceff1"));
        hull.setStrokeWidth(1.5);

        Rectangle cabin = new Rectangle(w * 0.28, h * 0.30, w * 0.26, h * 0.40);
        cabin.setArcWidth(6);
        cabin.setArcHeight(6);
        cabin.setFill(Color.web("#90a4ae"));
        cabin.setStroke(Color.web("#263238"));

        Circle turret = new Circle(w * 0.66, h * 0.50, h * 0.12, Color.web("#cfd8dc"));
        Line cannon = new Line(w * 0.66, h * 0.50, w * 0.83, h * 0.50);
        cannon.setStroke(Color.web("#eceff1"));
        cannon.setStrokeWidth(2.2);

        return new Group(hull, cabin, turret, cannon);
    }

    /**
     * Builds a 1-cell Frigate (compact patrol boat with cabin and radar).
     *
     * @param c size of a single grid cell in pixels
     * @return graphical {@link Group} of the frigate in horizontal orientation
     */
    private static Group buildFrigate(double c) {
        double w = c;
        double h = c;

        Polygon hull = new Polygon(
                w * 0.12, h * 0.26,
                w * 0.64, h * 0.22,
                w * 0.90, h * 0.50,
                w * 0.64, h * 0.78,
                w * 0.12, h * 0.74
        );
        hull.setFill(Color.web("#78909c"));
        hull.setStroke(Color.web("#eceff1"));
        hull.setStrokeWidth(1.5);

        Rectangle cabin = new Rectangle(w * 0.28, h * 0.34, w * 0.24, h * 0.32);
        cabin.setArcWidth(4);
        cabin.setArcHeight(4);
        cabin.setFill(Color.web("#b0bec5"));

        Circle radar = new Circle(w * 0.62, h * 0.50, h * 0.10, Color.web("#ffd54f"));

        return new Group(hull, cabin, radar);
    }

    /**
     * Creates the 2D marker for a missed shot: Water (X).
     *
     * @param c size of a single grid cell in pixels
     * @return a {@link Group} containing two crossed lines forming an X
     */
    public static Group createWaterMarker(double c) {
        double margin = c * 0.22;
        Line line1 = new Line(margin, margin, c - margin, c - margin);
        Line line2 = new Line(c - margin, margin, margin, c - margin);

        for (Line line : new Line[]{line1, line2}) {
            line.setStroke(Color.web("#ff5252"));
            line.setStrokeWidth(3.0);
        }
        return new Group(line1, line2);
    }

    /**
     * Creates the 2D marker for a partial hit: Hit.
     *
     * @param c size of a single grid cell in pixels
     * @return a {@link Group} representing an orange and red impact blast
     */
    public static Group createHitMarker(double c) {
        double mid = c / 2.0;
        Polygon blast = new Polygon(
                mid, c * 0.12,
                c * 0.62, c * 0.36,
                c * 0.88, mid,
                c * 0.62, c * 0.64,
                mid, c * 0.88,
                c * 0.38, c * 0.64,
                c * 0.12, mid,
                c * 0.38, c * 0.36
        );
        blast.setFill(Color.web("#ff6d00"));
        blast.setStroke(Color.web("#ffd600"));
        blast.setStrokeWidth(1.5);

        Circle core = new Circle(mid, mid, c * 0.16, Color.web("#d50000"));
        return new Group(blast, core);
    }

    /**
     * Creates the 2D marker indicating that a ship has been Sunk.
     *
     * @param c size of a single grid cell in pixels
     * @return a {@link Group} with a semi-transparent red background and destruction marker
     */
    public static Group createSunkMarker(double c) {
        Rectangle background = new Rectangle(2, 2, c - 4, c - 4);
        background.setArcWidth(6);
        background.setArcHeight(6);
        background.setFill(Color.rgb(183, 28, 28, 0.55));
        background.setStroke(Color.web("#ff8a80"));
        background.setStrokeWidth(1.5);

        Group fire = createHitMarker(c);
        return new Group(background, fire);
    }
}