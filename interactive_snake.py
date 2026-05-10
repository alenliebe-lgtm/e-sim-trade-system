import random
import time
import os
import threading
import sys

class InteractiveSnakeGame:
    def __init__(self, width=20, height=15):
        self.width = width
        self.height = height
        self.snake = [(width // 2, height // 2)]
        self.direction = (1, 0)
        self.food = self.generate_food()
        self.score = 0
        self.game_over = False
        self.input_queue = []
        self.running = True

    def generate_food(self):
        while True:
            food = (random.randint(0, self.width - 1), random.randint(0, self.height - 1))
            if food not in self.snake:
                return food

    def clear_screen(self):
        os.system('cls' if os.name == 'nt' else 'clear')

    def draw(self):
        self.clear_screen()
        print('+' + '-' * self.width + '+')

        for y in range(self.height):
            row = '|'
            for x in range(self.width):
                if (x, y) in self.snake:
                    if (x, y) == self.snake[0]:
                        row += '●'
                    else:
                        row += '○'
                elif (x, y) == self.food:
                    row += '★'
                else:
                    row += ' '
            row += '|'
            print(row)

        print('+' + '-' * self.width + '+')
        print(f'得分: {self.score}')
        print('使用 WASD 控制方向，Q 退出游戏')

    def update(self):
        if self.game_over:
            return

        head_x, head_y = self.snake[0]
        dx, dy = self.direction
        new_head = ((head_x + dx) % self.width, (head_y + dy) % self.height)

        if new_head in self.snake:
            self.game_over = True
            return

        self.snake.insert(0, new_head)

        if new_head == self.food:
            self.score += 10
            self.food = self.generate_food()
        else:
            self.snake.pop()

    def process_input(self):
        while self.input_queue:
            key = self.input_queue.pop(0)
            key = key.lower()

            if key == 'q':
                self.game_over = True
            elif key == 'w' and self.direction != (0, 1):
                self.direction = (0, -1)
            elif key == 's' and self.direction != (0, -1):
                self.direction = (0, 1)
            elif key == 'a' and self.direction != (1, 0):
                self.direction = (-1, 0)
            elif key == 'd' and self.direction != (-1, 0):
                self.direction = (1, 0)

    def input_thread(self):
        while self.running:
            try:
                user_input = input()
                if user_input:
                    self.input_queue.append(user_input[0])
            except:
                pass

    def run(self):
        print("贪吃蛇游戏开始！")
        print("使用 WASD 控制方向，Q 退出游戏")
        print("提示：输入方向后按回车确认")
        print("按回车键开始游戏...")
        input()

        # 启动输入线程
        input_thread = threading.Thread(target=self.input_thread, daemon=True)
        input_thread.start()

        while not self.game_over:
            self.draw()
            self.process_input()
            self.update()
            time.sleep(0.3)

        self.running = False
        self.draw()
        print(f"游戏结束！最终得分: {self.score}")

def main():
    game = InteractiveSnakeGame()
    game.run()

if __name__ == "__main__":
    main()