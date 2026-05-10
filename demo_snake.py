import random
import time
import os

class DemoSnakeGame:
    def __init__(self, width=20, height=15):
        self.width = width
        self.height = height
        self.snake = [(width // 2, height // 2)]
        self.direction = (1, 0)
        self.food = self.generate_food()
        self.score = 0
        self.game_over = False
        self.step_count = 0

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
        print(f'得分: {self.score} | 步数: {self.step_count}')
        print('演示模式：蛇会自动移动')

    def update(self):
        if self.game_over:
            return

        # 简单的AI：随机改变方向或继续前进
        self.step_count += 1
        if self.step_count % 10 == 0:  # 每10步随机改变一次方向
            directions = [(0, -1), (0, 1), (-1, 0), (1, 0)]
            self.direction = random.choice(directions)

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

    def run(self, max_steps=100):
        print("贪吃蛇演示游戏")
        print("这是一个演示版本，蛇会自动移动")
        print("按 Ctrl+C 停止演示")
        time.sleep(2)

        try:
            while not self.game_over and self.step_count < max_steps:
                self.draw()
                self.update()
                time.sleep(0.3)

            self.draw()
            if self.step_count >= max_steps:
                print(f"演示结束！最终得分: {self.score}")
            else:
                print(f"游戏结束！最终得分: {self.score}")
        except KeyboardInterrupt:
            print(f"\n演示被中断！最终得分: {self.score}")

def main():
    game = DemoSnakeGame()
    game.run()

if __name__ == "__main__":
    main()