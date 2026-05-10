import random
import time
import os
import sys

# 跨平台键盘输入处理
if os.name == 'nt':  # Windows
    import msvcrt
else:  # Unix/Linux/Mac
    import tty
    import termios
    import select

class SnakeGame:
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

    def draw(self):
        """绘制游戏界面"""
        os.system('clear' if os.name == 'posix' else 'cls')  # 清屏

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

    def get_key(self):
        """获取键盘输入"""
        if os.name == 'nt':  # Windows
            if msvcrt.kbhit():
                return msvcrt.getch().decode('utf-8')
        else:  # Unix/Linux/Mac
            # 设置非阻塞输入
            fd = sys.stdin.fileno()
            old_settings = termios.tcgetattr(fd)
            try:
                tty.setraw(sys.stdin.fileno())
                if sys.stdin in select.select([sys.stdin], [], [], 0)[0]:
                    return sys.stdin.read(1)
            finally:
                termios.tcsetattr(fd, termios.TCSADRAIN, old_settings)
        return None

    def handle_input(self):
        """处理键盘输入"""
        try:
            key = self.get_key()
            if key:
                key = key.lower()
                if key == 'q':
                    self.game_over = True
                elif key == 'w' and self.direction != (0, 1):
                    self.direction = (0, -1)  # 上
                elif key == 's' and self.direction != (0, -1):
                    self.direction = (0, 1)   # 下
                elif key == 'a' and self.direction != (1, 0):
                    self.direction = (-1, 0)  # 左
                elif key == 'd' and self.direction != (-1, 0):
                    self.direction = (1, 0)   # 右
        except:
            pass  # 忽略无法读取输入的情况

    def run(self):
        """运行游戏主循环"""
        print("贪吃蛇游戏开始！")
        print("使用 WASD 控制方向，Q 退出游戏")
        time.sleep(2)

        while not self.game_over:
            self.draw()
            self.handle_input()
            self.update()
            time.sleep(0.2)  # 控制游戏速度

        self.draw()
        print(f"游戏结束！最终得分: {self.score}")

def main():
    game = SnakeGame()
    game.run()

if __name__ == "__main__":
    main()