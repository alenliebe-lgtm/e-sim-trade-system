import random
import time
import os

class BasicSnakeGame:
    def __init__(self):
        self.width = 10
        self.height = 8
        self.snake = [(5, 4)]  # 起始位置
        self.direction = (1, 0)  # 向右
        self.food = self.create_food()
        self.score = 0
        self.game_over = False

    def create_food(self):
        while True:
            x = random.randint(0, self.width - 1)
            y = random.randint(0, self.height - 1)
            if (x, y) not in self.snake:
                return (x, y)

    def clear_screen(self):
        print('\n' * 50)  # 简单的清屏替代方案

    def draw_board(self):
        self.clear_screen()
        print(f"得分: {self.score}")
        print("+" + "-" * self.width + "+")

        for y in range(self.height):
            line = "|"
            for x in range(self.width):
                if (x, y) == self.snake[0]:
                    line += "●"  # 蛇头
                elif (x, y) in self.snake:
                    line += "○"  # 蛇身
                elif (x, y) == self.food:
                    line += "★"  # 食物
                else:
                    line += " "
            line += "|"
            print(line)

        print("+" + "-" * self.width + "+")
        print("演示模式 - 蛇会自动移动")

    def move_snake(self):
        if self.game_over:
            return

        # 简单的自动移动逻辑
        head_x, head_y = self.snake[0]
        dx, dy = self.direction
        new_head = (head_x + dx, head_y + dy)

        # 边界检查 - 穿越边界
        if new_head[0] >= self.width:
            new_head = (0, new_head[1])
        elif new_head[0] < 0:
            new_head = (self.width - 1, new_head[1])
        elif new_head[1] >= self.height:
            new_head = (new_head[0], 0)
        elif new_head[1] < 0:
            new_head = (new_head[0], self.height - 1)

        # 检查是否撞到自己
        if new_head in self.snake:
            self.game_over = True
            return

        # 移动蛇
        self.snake.insert(0, new_head)

        # 检查是否吃到食物
        if new_head == self.food:
            self.score += 10
            self.food = self.create_food()
            # 随机改变方向
            directions = [(0, 1), (0, -1), (1, 0), (-1, 0)]
            self.direction = random.choice(directions)
        else:
            self.snake.pop()  # 移除尾部

    def run(self):
        print("贪吃蛇游戏 - 演示版本")
        print("蛇会自动移动，按 Ctrl+C 停止")
        time.sleep(2)

        try:
            for step in range(50):  # 限制步数
                if self.game_over:
                    break

                self.draw_board()
                self.move_snake()
                time.sleep(0.5)

            self.draw_board()
            print(f"游戏结束！最终得分: {self.score}")

        except KeyboardInterrupt:
            print(f"\n游戏被中断！最终得分: {self.score}")

if __name__ == "__main__":
    game = BasicSnakeGame()
    game.run()