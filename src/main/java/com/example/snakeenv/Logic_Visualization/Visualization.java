package com.example.snakeenv.Logic_Visualization;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class Visualization extends Application {
    private static Logic logic; // we'll set it before launching
    final int WIDTH = 400;
    final int HEIGHT = 400;
    final int BLOCK_SIZE = 20;
    final int GRID_TOP_OFF_SET = 40;

    List<Rectangle> snakeRects = new ArrayList<>();
    Pane snakeLayer;
    Pane grid = new Pane();

    // Use this method to inject logic before launching JavaFX
    public static void setLogic(Logic l) {
        logic = l;
    }

    @Override
    public void start(Stage stage) {
        if (logic == null) {
            throw new IllegalStateException("Logic not set. Call setLogic() before launch.");
        }


        snakeLayer = new Pane();
        grid.getChildren().add(snakeLayer);

        Scene scene = new Scene(grid, WIDTH, HEIGHT + 41, Color.GRAY);
        logic.start();
        logic.init(scene);

        drawGrid(grid);

        AnimationTimer timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (now - lastUpdate >= Logic.DELAY) {
                    if (logic.running) {
                        logic.move();

                        updateSnakeVisuals();
                        drawApples();

                        if (logic.isColliding()) {
                            logic.running = false;
                            gameOver(grid);
                            this.stop();
                        }
                    }
                    lastUpdate = now;
                }
            }
        };

        timer.start();

        // Add title text and line
        Text main_text = new Text("Snake Game");
        main_text.setFont(Font.font("Verdana", 30));
        main_text.setFill(Color.DARKBLUE);
        main_text.setX(105);
        main_text.setY(30);

        Line line = new Line(0, 40, WIDTH, 40);
        line.setStroke(Color.RED);

        grid.getChildren().addAll(main_text, line);

        // Stage operations
        stage.getIcons().add(new Image("snake_icon.png"));
        stage.setResizable(false);
        stage.setTitle("Snake");
        stage.setScene(scene);
        stage.show();
    }

    private void updateSnakeVisuals() {
        List<Point2D> snakeBody = logic.snakeBody;

        // Remove extra rectangles
        while (snakeRects.size() > snakeBody.size()) {
            Rectangle tail = snakeRects.remove(snakeRects.size() - 1);
            snakeLayer.getChildren().remove(tail);
        }

        // Add new rectangles if snake grew
        while (snakeRects.size() < snakeBody.size()) {
            Rectangle rect = new Rectangle(BLOCK_SIZE, BLOCK_SIZE);
            rect.setFill(Color.LIMEGREEN);
            snakeRects.add(rect);
            snakeLayer.getChildren().add(rect);
        }

        // Update positions
        for (int i = 0; i < snakeRects.size(); i++) {
            Point2D point = snakeBody.get(i);
            Rectangle rect = snakeRects.get(i);
            rect.setX(point.getX() * BLOCK_SIZE);
            rect.setY(point.getY() * BLOCK_SIZE + GRID_TOP_OFF_SET);
        }
    }

    private void drawApples() {
        snakeLayer.getChildren().removeIf(node -> "apple".equals(node.getUserData()));

        for (Point2D apple : logic.applePositions) {
            Circle circ = new Circle();
            circ.setCenterX(apple.getX() * BLOCK_SIZE + BLOCK_SIZE / 2.0);
            circ.setCenterY(apple.getY() * BLOCK_SIZE + GRID_TOP_OFF_SET + BLOCK_SIZE / 2.0);
            circ.setRadius(BLOCK_SIZE / 2.0);
            circ.setFill(Color.RED);
            circ.setUserData("apple");
            snakeLayer.getChildren().add(circ);
        }
    }


    private void gameOver(Pane grid) {
        Text gameOver = new Text("GAME OVER");
        gameOver.setFont(Font.font("Verdana", 60));

        //Calculationg width and height in order to center the text perfectly
        double textWidth = gameOver.getLayoutBounds().getWidth();
        double textHeight = gameOver.getLayoutBounds().getHeight();
        double text_x = (WIDTH - textWidth) / 2;
        double text_y = (HEIGHT - textHeight) /2;
        gameOver.setX(text_x);
        gameOver.setY(text_y);

        grid.getChildren().add(gameOver);
    }

    public void drawGrid(Pane grid) {
        final int GRID_TOP_OFF_SET = 40;
        final int WIDTH = 400;
        final int HEIGHT = 400;
        final int BLOCK_SIZE = 20;

        // Horizontal lines
        for (int y = GRID_TOP_OFF_SET; y <= HEIGHT + GRID_TOP_OFF_SET; y += BLOCK_SIZE) {
            Line xline = new Line(0, y, WIDTH, y);
            xline.setStroke(Color.BLACK);
            grid.getChildren().add(xline);
        }

        // Vertical lines
        for (int x = 0; x <= WIDTH; x += BLOCK_SIZE) {
            Line yline = new Line(x, GRID_TOP_OFF_SET, x, HEIGHT + GRID_TOP_OFF_SET);
            yline.setStroke(Color.BLACK);
            grid.getChildren().add(yline);
        }
    }
}