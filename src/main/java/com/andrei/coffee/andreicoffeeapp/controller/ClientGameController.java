package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.service.GameplayService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class ClientGameController implements Initializable {

    @FXML private AnchorPane mainPane;
    @FXML private Canvas backgroundCanvas;
    @FXML private Label usernameLabel;
    @FXML private Label pointsLabel;
    @FXML private Label highscoreLabel;

    @FXML private Label scoreLabel;
    @FXML private Label gameOverLabel;
    @FXML private Canvas gameCanvas;

    private User currentUser;
    private GameplayService gameplayService;

    // game settings
    private static final int WIDTH = 27; // grid width for   gameplay
    private static final int HEIGHT = 27; // grid height
    private static final int CELL_SIZE = 20; // size of each block in pixels

    private Timeline gameLoop;
    private GraphicsContext gc;
    private List<Point> snake;
    private Point coffeeBean;
    private Direction currentDir;
    private boolean isGameOver;
    private int score;

    // simple enum to track moving direction
    private enum Direction { UP, DOWN, LEFT, RIGHT }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Platform.runLater(() -> {
            ParticleBackground animation = new ParticleBackground(backgroundCanvas);
            animation.start();
        });

        gameplayService = AppContext.getInstance().getGameplayService();
        gc = gameCanvas.getGraphicsContext2D();

        drawEmptyGrid();
    }

    public void setLoggedInUser(User user) {
        this.currentUser = user;
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            pointsLabel.setText(String.valueOf(currentUser.getLoyaltyPointsBalance()));
            highscoreLabel.setText(String.valueOf(currentUser.getHighscore()));
        }
    }

    // reads keyboard input to change snake direction
    @FXML
    public void onKeyPressed(KeyEvent event) {
        if (isGameOver) return;

        KeyCode code = event.getCode();
        if ((code == KeyCode.W || code == KeyCode.UP) && currentDir != Direction.DOWN) {
            currentDir = Direction.UP;
        } else if ((code == KeyCode.S || code == KeyCode.DOWN) && currentDir != Direction.UP) {
            currentDir = Direction.DOWN;
        } else if ((code == KeyCode.A || code == KeyCode.LEFT) && currentDir != Direction.RIGHT) {
            currentDir = Direction.LEFT;
        } else if ((code == KeyCode.D || code == KeyCode.RIGHT) && currentDir != Direction.LEFT) {
            currentDir = Direction.RIGHT;
        }
    }

    // resets everything and starts the timer
    @FXML
    public void onStartGame(ActionEvent event) {
        if (gameLoop != null) {
            gameLoop.stop();
        }

        snake = new ArrayList<>();
        // start in the middle
        snake.add(new Point(WIDTH / 2, HEIGHT / 2));
        snake.add(new Point(WIDTH / 2, HEIGHT / 2 + 1));
        snake.add(new Point(WIDTH / 2, HEIGHT / 2 + 2));

        currentDir = Direction.UP;
        isGameOver = false;
        score = 0;
        scoreLabel.setText("0");
        gameOverLabel.setVisible(false);

        spawnCoffeeBean();

        // forces the window to listen to our keys again after clicking the button
        mainPane.requestFocus();

        // the game loop updates the screen every 100 milliseconds
        gameLoop = new Timeline(new KeyFrame(Duration.millis(100), e -> runTick()));
        gameLoop.setCycleCount(Animation.INDEFINITE);
        gameLoop.play();
    }

    // runs every frame
    private void runTick() {
        if (isGameOver) {
            gameLoop.stop();
            handleGameOver();
            return;
        }

        // figure out where the head will move
        Point head = snake.get(0);
        int nextX = head.x;
        int nextY = head.y;

        switch (currentDir) {
            case UP: nextY--; break;
            case DOWN: nextY++; break;
            case LEFT: nextX--; break;
            case RIGHT: nextX++; break;
        }

        // check if snake hit the wall
        if (nextX < 0 || nextX >= WIDTH || nextY < 0 || nextY >= HEIGHT) {
            isGameOver = true;
        }

        // check if snake hit its own body
        for (Point part : snake) {
            if (part.x == nextX && part.y == nextY) {
                isGameOver = true;
                break;
            }
        }

        if (isGameOver) return;

        // move the snake forward
        snake.add(0, new Point(nextX, nextY));

        // check if it ate the food
        if (nextX == coffeeBean.x && nextY == coffeeBean.y) {
            score++; // <--- CHANGED: score now increases by exactly 1
            scoreLabel.setText(String.valueOf(score));
            spawnCoffeeBean();
        } else {
            // remove the tail if it didn't eat
            snake.remove(snake.size() - 1);
        }

        drawGraphics();
    }

    // puts the food in a random empty spot
    private void spawnCoffeeBean() {
        Random rand = new Random();
        while (true) {
            int x = rand.nextInt(WIDTH);
            int y = rand.nextInt(HEIGHT);

            boolean onSnake = false;
            for (Point part : snake) {
                if (part.x == x && part.y == y) {
                    onSnake = true;
                    break;
                }
            }
            if (!onSnake) {
                coffeeBean = new Point(x, y);
                break;
            }
        }
    }

    // paints everything to the canvas
    private void drawGraphics() {
        // clear the board (black background)
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH * CELL_SIZE, HEIGHT * CELL_SIZE);

        // draw the coffee bean
        gc.setFill(Color.web("#C4A484")); // light coffee color
        gc.fillOval(coffeeBean.x * CELL_SIZE, coffeeBean.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

        // draw the snake
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            if (i == 0) {
                gc.setFill(Color.web("#8b5a2b")); // dark brown for the head
            } else {
                gc.setFill(Color.web("#a0522d")); // normal brown for body
            }
            gc.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
        }
    }

    private void drawEmptyGrid() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());
        gc.setFill(Color.WHITE);
        gc.fillText("Press Start to play", gameCanvas.getWidth() / 2 - 50, gameCanvas.getHeight() / 2);
    }

    // handles the end of game and updates loyalty points
    private void handleGameOver() {
        gameOverLabel.setVisible(true);

        try {
            // update database
            gameplayService.recordGameplay(currentUser.getId(), "Coffee Snake", score);

            // update local object to refresh UI instantly
            int oldBalance = currentUser.getLoyaltyPointsBalance();
            currentUser.setLoyaltyPointsBalance(oldBalance + score);

            if (score > currentUser.getHighscore()) {
                currentUser.setHighscore(score);
            }

            // refresh labels at the top
            setLoggedInUser(currentUser);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onBackToDashboard(ActionEvent event) {
        if (gameLoop != null) {
            gameLoop.stop();
        }

        try {
            URL resourceUrl = getClass().getResource("/client-dashboard-view.fxml");
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            ClientController clientController = loader.getController();
            clientController.setLoggedInUser(currentUser);

            Scene scene = new Scene(root, 800, 600);
            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Client Dashboard");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // helper class to store grid coordinates
    private static class Point {
        int x, y;
        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}