import matplotlib.pyplot as plt
class statistics:

    def reward_episode(episode_rewards):
        plt.clf()
        plt.plot(episode_rewards)
        plt.xlabel("Games")
        plt.ylabel("Total reward")
        plt.title("Reward over episode relationship")
        plt.pause(0.01)