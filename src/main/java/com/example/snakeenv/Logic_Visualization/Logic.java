package com.example.snakeenv.Logic_Visualization;

import com.example.snakeenv.ClientEssentials.Client;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Logic {
    // Game configuration
    public static final int DELAY = 200_000_000;
    public final double WIDTH = 400;
    public final double PLAYABLE_HEIGHT = 400;
    public final double BLOCK_SIZE = 20;
    public static final int APPLE_AMOUNT = 1;

    // Game state
    private final Random random;
    public List<Point2D> snakeBody = new ArrayList<>();
    public List<Point2D> applePositions = new ArrayList<>();
    public Point2D direction = new Point2D(1, 0);
    public int applesEaten = 0;
    public boolean running;
    public int reward;

    public Logic() {
        random = new Random();
        running = true;
    }
    public void init(Scene scene){
        scene.setOnKeyPressed(this::handleKeyPress);
    }

    public void handleKeyPress(KeyEvent event) {
        KeyCode key = event.getCode();
        if (key == KeyCode.UP && !direction.equals(new Point2D(0, 1))) {
            direction = new Point2D(0, -1);
        } else if (key == KeyCode.DOWN && !direction.equals(new Point2D(0, -1))) {
            direction = new Point2D(0, 1);
        } else if (key == KeyCode.LEFT && !direction.equals(new Point2D(1, 0))) {
            direction = new Point2D(-1, 0);
        } else if (key == KeyCode.RIGHT && !direction.equals(new Point2D(-1, 0))) {
            direction = new Point2D(1, 0);
        }
    }

    public void start() {
        if (!running) return;
        setStartingSnakePosition(random.nextInt(10) + 6, random.nextInt(10) + 6);
        generateApple();
    }

    public void setStartingSnakePosition(double x, double y) {
        snakeBody.clear();
        int STARTING_LENGTH = 1;
        for (int i = 0; i < STARTING_LENGTH; i++) {
            snakeBody.add(new Point2D(x, y));
        }
    }

    public List<Point2D> generateApple() {
        List<Point2D> newApples = new ArrayList<>();
        while (applePositions.size() < APPLE_AMOUNT) {
            int gridX = random.nextInt((int) (WIDTH / BLOCK_SIZE));
            int gridY = random.nextInt((int) (PLAYABLE_HEIGHT / BLOCK_SIZE));
            Point2D newApple = new Point2D(gridX, gridY);

            if (!snakeBody.contains(newApple) && !applePositions.contains(newApple)) {
                applePositions.add(newApple);
                newApples.add(newApple);
            }
        }
        return newApples;
    }

    private Point2D turnLeft(Point2D dir) {
        return new Point2D(-dir.getY(), dir.getX());
    }

    private Point2D turnRight(Point2D dir) {
        return new Point2D(dir.getY(), -dir.getX());
    }

    public void move() {
        //System.out.println("Logic instance hash: " + System.identityHashCode(this));

        // small penalty to encourage faster apple collection
        reward = -1;
        if (snakeBody.isEmpty() || !running) return;

        Point2D head = snakeBody.get(0);

        if (Client.latestAction != null && !Client.latestAction.isEmpty()) {
            switch (Client.latestAction) {
                case "LEFT":
                    direction = turnLeft(direction);
                    break;
                case "RIGHT":
                    direction = turnRight(direction);
                    break;
                case "STRAIGHT":
                    // do nothing
                    break;
            }
        }

        // move snake
        Point2D newHead = head.add(direction);
        snakeBody.add(0, newHead);

        // check for apple
        if (applePositions.contains(newHead)) {
            applesEaten++;
            reward += 10;
            applePositions.remove(newHead);
            generateApple();
        } else {
            snakeBody.remove(snakeBody.size() - 1);
        }

        // check collisions
        if (isColliding()) {
            running = false;
            reward = -10;
            //System.out.println("inside move(): " + running);
        }

    }



    public boolean isColliding() {
        if (snakeBody.isEmpty()) return false;

        Point2D head = snakeBody.get(0);
        int x = (int) head.getX();
        int y = (int) head.getY();
        boolean barrierCollision = !(x >= 0 && y >= 0 && x < (WIDTH / BLOCK_SIZE) && y <= ((PLAYABLE_HEIGHT / BLOCK_SIZE) - 1));
        boolean bodyCollision = snakeBody.size() > 1 && snakeBody.subList(1, snakeBody.size()).contains(head);
        if(barrierCollision){
            System.out.println("Barrier collision");
            return barrierCollision;
        }
        else if(bodyCollision){
            System.out.println("Body collision");
            return bodyCollision;
        }
        else{
            return false;
        }
    }

    public boolean checkDanger(int headX, int headY) {
        boolean barrierCollision = !(headX >= 0 && headY >= 0 && headX < (WIDTH / BLOCK_SIZE) && headY <= ((PLAYABLE_HEIGHT / BLOCK_SIZE) - 1));
        boolean bodyCollision = snakeBody.contains(new Point2D(headX, headY));

        return barrierCollision || bodyCollision;
    }

}
