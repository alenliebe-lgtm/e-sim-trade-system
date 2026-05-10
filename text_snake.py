# 贪吃蛇游戏 - 文本版本

def print_game_state():
    """显示贪吃蛇游戏的基本状态"""
    print("=" * 40)
    print("贪吃蛇游戏")
    print("=" * 40)

    # 游戏板示例
    board = """
+----------+
|    ★     |
|          |
|   ○●     |
|   ○      |
|          |
|          |
+----------+
    """

    print(board)
    print("游戏说明:")
    print("- ● 表示蛇头")
    print("- ○ 表示蛇身")
    print("- ★ 表示食物")
    print("- 蛇吃到食物后会变长")
    print("- 撞到自己的身体会游戏结束")
    print("")
    print("控制方法:")
    print("- W: 向上移动")
    print("- S: 向下移动")
    print("- A: 向左移动")
    print("- D: 向右移动")
    print("")

def show_game_rules():
    """显示游戏规则"""
    print("游戏规则:")
    print("1. 蛇会持续向前移动")
    print("2. 吃到食物(★)后得分增加")
    print("3. 蛇身会变长")
    print("4. 撞到边界可以穿越到对面")
    print("5. 撞到自己的身体则游戏结束")
    print("")

def demo_snake_movement():
    """演示蛇的移动"""
    print("蛇的移动演示:")
    print()

    # 初始状态
    snake = [(5, 4), (4, 4), (3, 4)]  # 蛇的身体坐标
    food = (2, 3)  # 食物坐标
    direction = "右"
    score = 0

    print(f"初始状态 - 方向: {direction}, 得分: {score}")
    print(f"蛇的位置: {snake}")
    print(f"食物位置: {food}")
    print()

    # 模拟几步移动
    moves = [
        {"dir": "右", "action": "向右移动"},
        {"dir": "右", "action": "继续向右"},
        {"dir": "上", "action": "向上转弯"},
        {"dir": "上", "action": "吃到食物！"},
        {"dir": "左", "action": "向左转弯"}
    ]

    for i, move in enumerate(moves, 1):
        print(f"第{i}步: {move['action']}")
        direction = move["dir"]

        # 计算新蛇头位置
        head_x, head_y = snake[0]
        if direction == "右":
            new_head = (head_x + 1, head_y)
        elif direction == "左":
            new_head = (head_x - 1, head_y)
        elif direction == "上":
            new_head = (head_x, head_y - 1)
        else:  # 下
            new_head = (head_x, head_y + 1)

        # 移动蛇
        snake.insert(0, new_head)

        # 检查是否吃到食物
        if new_head == food:
            score += 10
            print(f"  吃到食物！得分: {score}")
            # 生成新食物
            import random
            while food in snake:
                food = (random.randint(0, 9), random.randint(0, 7))
        else:
            snake.pop()  # 移除尾部

        print(f"  蛇的位置: {snake}")
        print(f"  食物位置: {food}")
        print()

if __name__ == "__main__":
    print_game_state()
    show_game_rules()
    demo_snake_movement()

    print("这是一个贪吃蛇游戏的文本演示版本。")
    print("在实际的游戏中，您可以通过键盘实时控制蛇的移动。")