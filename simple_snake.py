import random
import time
import os
import sys

class SimpleSnakeGame:
    def __init__(self, width=20, height=15):
        self.width = width
        self.height = height
        self.snake = [(width // 2, height // 2)]  # 蛇的初始位置
        self.direction = (1, 0)  # 初始向右移动
        self.food = self.generate_food()
        self.score = 0
        self.game_over = False

    def generate_food(self):
        """生成食物位置"""
        while True:
            food = (random.randint(0, self.width - 1), random.randint(0, self.height - 1))
            if food not in self.snake:
                return food

    def clear_screen(self):
        """清屏"""
        os.system('cls' if os.name == 'nt' else 'clear')

    def draw(self):
        """绘制游戏界面"""
        self.clear_screen()

        # 绘制上边界
        print('+' + '-' * self.width + '+')

        # 绘制游戏区域
        for y in range(self.height):
            row = '|'
            for x in range(self.width):
                if (x, y) in self.snake:
                    if (x, y) == self.snake[0]:
                        row += '●'  # 蛇头
                    else:
                        row += '○'  # 蛇身
                elif (x, y) == self.food:
                    row += '★'  # 食物
                else:
                    row += ' '
            row += '|'
            print(row)

        # 绘制下边界
        print('+' + '-' * self.width + '+')
        print(f'得分: {self.score}')
        print('使用 WASD 控制方向，Q 退出游戏')

    def update(self):
        """更新游戏状态"""
        if self.game_over:
            return

        # 获取新的蛇头位置
        head_x, head_y = self.snake[0]
        dx, dy = self.direction
        new_head = ((head_x + dx) % self.width, (head_y + dy) % self.height)

        # 检查是否撞到自己
        if new_head in self.snake:
            self.game_over = True
            return

        # 移动蛇
        self.snake.insert(0, new_head)

        # 检查是否吃到食物
        if new_head == self.food:
            self.score += 10
            self.food = self.generate_food()
        else:
            self.snake.pop()  # 移除尾部

    def get_input(self):
        """获取用户输入（简化版本）"""
        # 由于无法使用getch，我们使用一个简化的输入方法
        # 在实际游戏中，这里应该使用非阻塞输入
        return None  # 返回None表示没有输入

    def handle_input(self):
        """处理键盘输入"""
        # 简化版本：通过改变方向来演示游戏
        # 在实际使用中，这里应该处理真实的键盘输入
        pass

    def run(self):
        """运行游戏主循环"""
        print("贪吃蛇游戏开始！")
        print("使用 WASD 控制方向，Q 退出游戏")
        print("按回车键开始游戏...")
        input()

        while not self.game_over:
            self.draw()
            self.handle_input()
            self.update()
            time.sleep(0.3)  # 控制游戏速度

        self.draw()
        print(f"游戏结束！最终得分: {self.score}")

def main():
    game = SimpleSnakeGame()
    game.run()

if __name__ == "__main__":
    main()