import random
import time

def print_board(snake, food, width=10, height=8, score=0):
    """打印游戏板"""
    print(f"\n得分: {score}")
    print("+" + "-" * width + "+")

    for y in range(height):
        line = "|"
        for x in range(width):
            if (x, y) == snake[0]:
                line += "●"  # 蛇头
            elif (x, y) in snake:
                line += "○"  # 蛇身
            elif (x, y) == food:
                line += "★"  # 食物
            else:
                line += " "
        line += "|"
        print(line)

    print("+" + "-" * width + "+")

def snake_game():
    """简单的贪吃蛇演示"""
    print("贪吃蛇游戏演示")
    print("================")

    # 初始化游戏状态
    snake = [(5, 4)]  # 蛇的初始位置
    direction = (1, 0)  # 初始方向：向右
    food = (2, 3)  # 食物位置
    score = 0

    # 游戏演示步骤
    steps = [
        {"dir": (1, 0), "desc": "向右移动"},
        {"dir": (1, 0), "desc": "继续向右"},
        {"dir": (1, 0), "desc": "继续向右"},
        {"dir": (0, -1), "desc": "向上转弯"},
        {"dir": (0, -1), "desc": "继续向上"},
        {"dir": (0, -1), "desc": "吃到食物！"},
        {"dir": (-1, 0), "desc": "向左转弯"},
        {"dir": (-1, 0), "desc": "继续向左"},
        {"dir": (0, 1), "desc": "向下转弯"},
        {"dir": (0, 1), "desc": "继续向下"},
    ]

    for i, step in enumerate(steps):
        print(f"\n第 {i+1} 步: {step['desc']}")

        # 更新方向
        direction = step["dir"]

        # 移动蛇
        head_x, head_y = snake[0]
        dx, dy = direction
        new_head = (head_x + dx, head_y + dy)

        # 边界处理
        if new_head[0] >= 10: new_head = (0, new_head[1])
        if new_head[0] < 0: new_head = (9, new_head[1])
        if new_head[1] >= 8: new_head = (new_head[0], 0)
        if new_head[1] < 0: new_head = (new_head[0], 7)

        snake.insert(0, new_head)

        # 检查是否吃到食物
        if new_head == food:
            score += 10
            # 生成新食物
            while food in snake:
                food = (random.randint(0, 9), random.randint(0, 7))
        else:
            snake.pop()  # 移除尾部

        # 显示当前状态
        print_board(snake, food, score=score)
        time.sleep(1)

    print("\n演示结束！这是一个简单的贪吃蛇游戏示例。")
    print("在实际游戏中，您可以通过键盘控制蛇的移动方向。")

if __name__ == "__main__":
    snake_game()