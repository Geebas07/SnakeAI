package com.example.snakeenv.ClientEssentials;

import com.example.snakeenv.Logic_Visualization.Logic;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;

public class Client {
    private Logic logic;
    private WebSocketClient wsClient;
    public static volatile String latestAction = "";
    int maxRuns = 5000 ; // number of training runs
    int currentRun = 0;
    int currentRecord = 0;
    long delay = 0; // increase if PC is overloaded

    public Client() throws Exception {
        wsClient = new WebSocketClient(new URI("ws://localhost:8765")) {

            @Override
            public void onOpen(ServerHandshake handshake) {
                new Thread(() -> {
                    System.out.println("Learning started!");
                    long startTime = System.currentTimeMillis();

                    while (currentRun < maxRuns) {
                        // Start new episode
                        logic = new Logic();
                        logic.start();

                        while (logic.running) {
                            try {
                                // Wait for AI to respond with next action
                                latestAction = "";
                                long startWait = System.currentTimeMillis();
                                while (latestAction.isEmpty()) {
                                    Thread.sleep(1);
                                    if (System.currentTimeMillis() - startWait > 1000) {
                                        System.out.println("No response from server for 1s, skipping...");
                                        break;
                                    }
                                }

                                // Move snake according to latestAction
                                logic.move();

                                // Send updated state (after the move)
                                String stateJson = StateSerializer.serializeLogicState(logic);
                                wsClient.send(stateJson);

                                if (delay > 0) Thread.sleep(delay);

                            } catch (Exception e) {
                                e.printStackTrace();
                                break;
                            }
                        }

                        // Episode finished
                        currentRun++;
                        System.out.println("Run: " + currentRun + " | Apples eaten: " + logic.applesEaten);

                        if (logic.applesEaten > currentRecord) {
                            currentRecord = logic.applesEaten;
                        }

                        if (currentRun % 100 == 0) {
                            System.out.println("Runs since start: " + currentRun + " | Record: " + currentRecord);
                        }
                    }

                    long timeElapsed = System.currentTimeMillis() - startTime;
                    System.out.println("Training finished after " + maxRuns + " runs.");
                    System.out.println("Best record: " + currentRecord);
                    System.out.println("Time elapsed: " + (timeElapsed / 1000.0) + "s");
                }).start();
            }

            @Override
            public void onMessage(String message) {
                // Update latest action from Python AI
                latestAction = message.trim();
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("Connection closed: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                System.out.println("Error:");
                ex.printStackTrace();
            }
        };

        wsClient.connectBlocking();
        Thread.sleep(Long.MAX_VALUE);
        wsClient.close();
    }

    public static void main(String[] args) throws Exception {
        new Client();
    }
}
