import asyncio
import websockets
import json
import random
import pickle
import math
import matplotlib.pyplot as plt
import os
from statistics import statistics
base_path = os.getcwd()
q_table_path = os.path.join(base_path, "q_table.pkl")

#check the file
print("Current working directory:", os.getcwd())
print("Looking for:", q_table_path)
print("File exists?", os.path.exists(q_table_path))

if os.path.exists(q_table_path):
    with open(q_table_path, "rb") as f:
        q_table = pickle.load(f)
    print(f"Loaded Q-table with {len(q_table)} entries.")
else:
    q_table = {}
    print("No existing Q-table found. Starting fresh.")

#global values
last_state = None
last_action = None
alpha = 0.1
gamma = 0.9
actions = ["STRAIGHT", "LEFT", "RIGHT"]
last_distance = None
current_reward_sum = 0
episode_rewards = []

def get_q(state, action):
    return q_table.get((state, action), 0.0) #0.0 as default if not exist

def choose_action(state, epsilon=0.01):
    if random.random() < epsilon:
        return random.choice(actions)
    q_values = [get_q(state, a) for a in actions]
    max_q = max(q_values)
    return actions[q_values.index(max_q)]

def update_q(old_state, action, reward, new_state):
    old_q = get_q(old_state, action)
    future_q = max(get_q(new_state, a) for a in actions)
    q_table[(old_state, action)] = old_q + alpha * (reward + gamma * future_q - old_q)

async def handler(websocket):
    print("connected")
    global last_state, last_action, last_distance, current_reward_sum
    async for message in websocket:
        try:
            state = json.loads(message)
        except json.JSONDecodeError:
            continue

        #json keys
        keys = ["apple_dx", "apple_dy",
                "dir_x_val", "dir_y_val",
                "danger_up", "danger_down", "danger_left", "danger_right"]

        #assigning json values to variables
        (apple_dx, apple_dy,
         dir_x_val, dir_y_val,
         danger_up, danger_down, danger_left, danger_right) = (state[k] for k in keys)

        state_tuple = (apple_dx, apple_dy,
                       danger_up, danger_down, danger_left, danger_right,
                       dir_x_val, dir_y_val)

        #if the values don t exist in json then assing default
        reward = state.get("reward", -0.1)
        done = state.get("done", False)

        #reward for getting closer to the apple
        current_distance = math.sqrt(apple_dx ** 2 + apple_dy ** 2)
        if last_distance is not None:
            if current_distance < last_distance:
                reward += 1.2  # got closer
            elif current_distance > last_distance:
                reward -= 1.5   # moved away
        last_distance = current_distance

        current_reward_sum += reward

        if last_state is not None:
            update_q(last_state, last_action, reward, state_tuple)

        action = choose_action(state_tuple)
        last_state = state_tuple
        last_action = action
        #print(done)

        print("Action: ", action)
        if done:
            print("Episode finished")
            with open(q_table_path, "wb") as f:
                pickle.dump(q_table, f)
            last_state = None
            last_action = None
            last_distance = None
            episode_rewards.append(current_reward_sum)

            if len(episode_rewards) %20 == 0:
                statistics.reward_episode(episode_rewards)

        await websocket.send(action)

async def main():
    async with websockets.serve(handler, "localhost", 8765):
        await asyncio.Future()

asyncio.run(main())



#todo divide rewards for learning and rewards for training cause they need to be different