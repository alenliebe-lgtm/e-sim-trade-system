#!/usr/bin/env python3
# -*- coding: utf-8 -*-
# 贪吃蛇游戏

def main():
    print("=" * 50)
    print("贪吃蛇游戏")
    print("=" * 50)
    print()

    # 显示游戏示例
    print("游戏界面示例:")
    print()
    print("+--------------------+")
    print("|                    |")
    print("|     *              |")
    print("|   OOO@             |")
    print("|                    |")
    print("|                    |")
    print("|                    |")
    print("|                    |")
    print("|                    |")
    print("|                    |")
    print("+--------------------+")
    print("得分: 0")
    print()

    # 游戏说明
    print("游戏说明:")
    print("- @ 表示蛇头")
    print("- O 表示蛇身")
    print("- * 表示食物")
    print()

    print("控制方法:")
    print("- W - 向上移动")
    print("- S - 向下移动")
    print("- A - 向左移动")
    print("- D - 向右移动")
    print("- Q - 退出游戏")
    print()

    print("游戏规则:")
    print("1. 蛇会持续向前移动")
    print("2. 吃到食物后得分增加，蛇身变长")
    print("3. 撞到自己的身体则游戏结束")
    print("4. 支持穿越边界（从一边穿到另一边）")
    print()

    # 游戏逻辑演示
    print("游戏逻辑演示:")
    print()

    # 初始化游戏状态
    snake = [(10, 5), (9, 5), (8, 5)]  # 蛇的初始位置
    food = (15, 3)  # 食物位置
    direction = "右"  # 初始方向
    score = 0
    step = 0

    print(f"初始状态:")
    print(f"* 蛇的位置: {snake}")
    print(f"* 食物位置: {food}")
    print(f"* 移动方向: {direction}")
    print(f"* 当前得分: {score}")
    print()

    # 模拟游戏过程
    moves = [
        {"dir": "右", "desc": "向右移动"},
        {"dir": "右", "desc": "继续向右"},
        {"dir": "右", "desc": "继续向右"},
        {"dir": "上", "desc": "向上转弯"},
        {"dir": "上", "desc": "继续向上"},
        {"dir": "左", "desc": "向左转弯，准备吃食物"},
        {"dir": "左", "desc": "吃到食物！"},
        {"dir": "下", "desc": "向下转弯"},
        {"dir": "右", "desc": "向右移动"},
        {"dir": "右", "desc": "继续向右"}
    ]

    for move in moves:
        step += 1
        print(f"第{step}步: {move['desc']}")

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

        # 边界穿越处理
        if new_head[0] >= 20:
            new_head = (0, new_head[1])
        elif new_head[0] < 0:
            new_head = (19, new_head[1])
        elif new_head[1] >= 10:
            new_head = (new_head[0], 0)
        elif new_head[1] < 0:
            new_head = (new_head[0], 9)

        # 移动蛇
        snake.insert(0, new_head)

        # 检查是否吃到食物
        if new_head == food:
            score += 10
            print(f"  ✓ 吃到食物！得分 +10")
            # 生成新食物
            import random
            attempts = 0
            while food in snake and attempts < 100:
                food = (random.randint(0, 19), random.randint(0, 9))
                attempts += 1
        else:
            snake.pop()  # 移除尾部

        print(f"  * 蛇的位置: {snake}")
        print(f"  * 食物位置: {food}")
        print(f"  * 当前得分: {score}")
        print()

        # 检查游戏结束条件
        if new_head in snake[1:]:
            print("⚠ 游戏结束！蛇撞到了自己！")
            break

    print("演示结束！")
    print()
    print("在实际游戏中，您需要:")
    print("1. 实时控制蛇的移动方向")
    print("2. 避免蛇撞到自己的身体")
    print("3. 尽可能多地吃到食物获得高分")
    print()
    print("祝您游戏愉快！")

if __name__ == "__main__":
    main()