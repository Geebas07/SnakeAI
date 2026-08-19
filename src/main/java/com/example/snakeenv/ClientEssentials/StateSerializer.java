package com.example.snakeenv.ClientEssentials;

import com.example.snakeenv.Logic_Visualization.Logic;
import com.example.snakeenv.Utils;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StateSerializer {
    private static final Gson gson = new Gson();

    public static String serializeLogicState(Logic logic) { //logic.start and logic.init were used before passing
        // Head position
        int head_x = (int)Math.floor(logic.snakeBody.get(0).getX());
        int head_y = (int)Math.floor(logic.snakeBody.get(0).getY());
        // Apple position
        int apple_x = (int)Math.floor(logic.applePositions.get(0).getX());
        int apple_y = (int)Math.floor(logic.applePositions.get(0).getY());
        // Direction
        int dir_x = (int)Math.floor(logic.direction.getX());
        int dir_y = (int)Math.floor(logic.direction.getY());

        int reward = logic.reward;
        boolean done = !logic.running; //must be ! cause its the exact opposite of running
        // Snake body (as list of [x,y] pairs)
        List<List<Integer>> snakeBody = logic.snakeBody.stream()
                .map(p -> List.of((int)p.getX(), (int)p.getY()))
                .collect(Collectors.toList());

        // Board dimensions
        int width = (int)Math.floor(logic.WIDTH);
        int height = (int)Math.floor(logic.PLAYABLE_HEIGHT);

        // Danger flags
        int dl = logic.checkDanger(head_x - 1, head_y) ? 1 : 0;
        int dr = logic.checkDanger(head_x + 1, head_y) ? 1 : 0;
        int du = logic.checkDanger(head_x, head_y - 1) ? 1 : 0;
        int dd = logic.checkDanger(head_x, head_y + 1) ? 1 : 0;

        // Relative apple position
        int appledx = apple_x - head_x;
        int appledy = apple_y - head_y;

        // Snake length
        int snakeLength = snakeBody.size();
        //Check for null
        Utils.checkNullAndEmptiness(appledx, appledy, apple_x, apple_y, dl,
                dr, du, dd, width, height, snakeLength, snakeBody.get(0), snakeBody,
                done, dir_x, dir_y, head_y, head_x, reward);

        // Pack everything into a JSON object
        Map<String, Object> state = new HashMap<>();
        state.put("head_x_val", head_x);
        state.put("head_y_val", head_y);
        state.put("apple_x_val", apple_x);
        state.put("apple_y_val", apple_y);
        state.put("dir_x_val", dir_x);
        state.put("dir_y_val", dir_y);
        state.put("done", done);
        state.put("snake_body", snakeBody);
        state.put("board_width", width);
        state.put("board_height", height);
        state.put("danger_left", dl);
        state.put("danger_right", dr);
        state.put("danger_up", du);
        state.put("danger_down", dd);
        state.put("apple_dx", appledx);
        state.put("apple_dy", appledy);
        state.put("snake_length", snakeLength);
        state.put("reward", reward);

        //printing the variable values
//      System.out.println("-------------DATA SENT-------------");
//      state.forEach((key, value) -> {
//          System.out.println(key + ": " + value);
//      });

        String json = gson.toJson(state);
        //System.out.println("inside stateserializer: "+logic.running);
        //System.out.println("Client logic hash: " + System.identityHashCode(logic));

        return json;
    }
}
