import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

// JavaFX window: maze on the left, live structure monitor on the right.
// Controls: arrow keys move, Z or U undo, R restart.
public class MainApp extends Application {

    private static final int CELL = 38;

    private GameModel model;
    private Canvas canvas;
    private Label statusLabel;
    private ListView<String> stackView;
    private ListView<String> queueView;
    private ListView<String> logView;
    private Timeline timer;

    @Override
    public void start(Stage stage) {
        model = new GameModel();

        canvas = new Canvas(model.maze().cols() * CELL, model.maze().rows() * CELL);
        canvas.setFocusTraversable(true);   // park focus here, not on a control

        statusLabel = new Label();
        statusLabel.setWrapText(true);

        stackView = new ListView<>();
        queueView = new ListView<>();
        logView = new ListView<>();
        stackView.setPrefHeight(120);
        queueView.setPrefHeight(120);
        logView.setPrefHeight(160);
        stackView.setFocusTraversable(false);
        queueView.setFocusTraversable(false);
        logView.setFocusTraversable(false);

        Button undoButton = new Button("Undo");
        undoButton.setOnAction(e -> { model.undo(); refresh(); });
        Button restartButton = new Button("Restart");
        restartButton.setOnAction(e -> restart());

        Label title = new Label("Structure Monitor");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox monitor = new VBox(6,
                title,
                new Label("Stack - undo history (top first)"), stackView,
                new Label("Queue - guard patrol (front first)"), queueView,
                new Label("Linked List - move log & keys (newest first)"), logView,
                statusLabel,
                new HBox(8, undoButton, restartButton),
                new Label("Arrows: move   Z/U: undo   R: restart\n"
                        + "Take the key, dodge the guard,\nreach the server."));
        monitor.setPadding(new Insets(10));
        monitor.setPrefWidth(300);

        BorderPane root = new BorderPane();
        root.setCenter(canvas);
        root.setRight(monitor);

        Scene scene = new Scene(root);
        // Use an event filter, not a handler: the focused control (a ListView)
        // would swallow the arrow keys before a handler on the scene could see them.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            KeyCode code = e.getCode();
            if (code == KeyCode.UP)         model.move(-1, 0);
            else if (code == KeyCode.DOWN)  model.move(1, 0);
            else if (code == KeyCode.LEFT)  model.move(0, -1);
            else if (code == KeyCode.RIGHT) model.move(0, 1);
            else if (code == KeyCode.Z || code == KeyCode.U) model.undo();
            else if (code == KeyCode.R) { restart(); e.consume(); return; }
            else return;
            e.consume();
            refresh();
        });

        // The guard walks on his own clock.
        timer = new Timeline(new KeyFrame(Duration.millis(650), e -> {
            model.tickGuard();
            refresh();
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        stage.setTitle("Hacker Maze - Data Structures Project");
        stage.setScene(scene);
        stage.show();
        canvas.requestFocus();
        refresh();
    }

    private void restart() {
        model = new GameModel();
        timer.play();
        refresh();
    }

    // Redraw the maze and update the monitor panel.
    private void refresh() {
        draw();

        stackView.getItems().setAll(model.undoStackSnapshot(50));
        queueView.getItems().setAll(model.patrolQueueSnapshot(50));
        logView.getItems().setAll(model.moveLogSnapshot(50));

        if (model.state() == GameModel.State.WON) {
            statusLabel.setText("YOU WIN! You reached the server. Press R to play again.");
            timer.stop();
        } else if (model.state() == GameModel.State.CAUGHT) {
            statusLabel.setText("CAUGHT by the guard! Press Z to undo or R to restart.");
            timer.stop();
        } else if (!model.hasKey()) {
            statusLabel.setText("Find the key (gold). The server is locked without it.");
        } else {
            statusLabel.setText("Key in hand. Now cross the guard's corridor to the server.");
        }
    }

    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        Maze maze = model.maze();

        for (int r = 0; r < maze.rows(); r++) {
            for (int c = 0; c < maze.cols(); c++) {
                int x = c * CELL, y = r * CELL;
                int cell = maze.get(r, c);
                if (cell == Maze.WALL) {
                    g.setFill(Color.web("#1f2a44"));
                } else {
                    g.setFill(Color.web("#eef2f7"));
                }
                g.fillRect(x, y, CELL, CELL);
                g.setStroke(Color.web("#d0d7e2"));
                g.strokeRect(x, y, CELL, CELL);

                if (cell == Maze.SERVER) {
                    g.setFill(model.hasKey() ? Color.web("#2e7d32") : Color.web("#90a4ae"));
                    g.fillRect(x + 6, y + 6, CELL - 12, CELL - 12);
                } else if (cell == Maze.KEY) {
                    g.setFill(Color.web("#f9a825"));
                    g.fillOval(x + 9, y + 9, CELL - 18, CELL - 18);
                }
            }
        }

        // Guard in red.
        Position gp = model.guard().position();
        g.setFill(Color.web("#c62828"));
        g.fillOval(gp.col * CELL + 5, gp.row * CELL + 5, CELL - 10, CELL - 10);

        // Player in cyan, drawn last so he is always on top.
        Position p = model.player();
        g.setFill(Color.web("#00838f"));
        g.fillOval(p.col * CELL + 8, p.row * CELL + 8, CELL - 16, CELL - 16);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
