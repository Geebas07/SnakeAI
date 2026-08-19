package com.example.snakeenv;

import com.example.snakeenv.Logic_Visualization.Logic;
import com.example.snakeenv.Logic_Visualization.Visualization;
import javafx.application.Application;

import static javafx.application.Application.launch;

public class Main {
    public static void main(String[] args) {
        Logic logic = new Logic();
        Visualization.setLogic(logic);
        Application.launch(Visualization.class, args); //visualization needs stage and javafx runtime provides it so thats how to start it here

    }

}
