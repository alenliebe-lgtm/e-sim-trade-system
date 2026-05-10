#!/usr/bin/env python3
"""
推箱子 (Sokoban) - 终端版
操作: WASD 或 方向键移动, R 重置关卡, U 撤销, Q 退出, N 下一关
"""
import curses
import copy

# 地图元素
WALL    = '#'
FLOOR   = ' '
PLAYER  = '@'
PLAYER_ON_GOAL = '+'
BOX     = '$'
BOX_ON_GOAL    = '*'
GOAL    = '.'

LEVELS = [
    # 关卡 1 - 入门
    [
        "  #####  ",
        "  #   #  ",
        "  # $ #  ",
        "### . ###",
        "#   @   #",
        "#########",
    ],
    # 关卡 2 - 两个箱子
    [
        "#######",
        "#     #",
        "# .$. #",
        "#  @  #",
        "# .$. #",
        "#     #",
        "#######",
    ],
    # 关卡 3 - 走廊
    [
        "  ######  ",
        "###    #  ",
        "#  $ @ #  ",
        "### $  #  ",
        "  # .. #  ",
        "  ######  ",
    ],
    # 关卡 4 - 经典
    [
        "########",
        "#      #",
        "# .**. #",
        "# $  $ #",
        "#  @@  #",
        "#      #",
        "########",
    ],
    # 关卡 5 - 挑战
    [
        "  #####   ",
        "###   ##  ",
        "#  $   #  ",
        "# . #$ #  ",
        "### .  ###",
        "  #  @   #",
        "  #   ####",
        "  #####   ",
    ],
]

# 重新格式化关卡4（两个玩家符号改成一个）
LEVELS[3] = [
    "########",
    "#      #",
    "# .**. #",
    "# $  $ #",
    "#  @   #",
    "#      #",
    "########",
]


def parse_level(level_lines):
    """解析关卡，返回 (grid, player_pos, boxes, goals)"""
    grid = [list(row) for row in level_lines]
    player = None
    boxes = set()
    goals = set()

    for r, row in enumerate(grid):
        for c, cell in enumerate(row):
            if cell == PLAYER:
                player = (r, c)
                grid[r][c] = FLOOR
            elif cell == PLAYER_ON_GOAL:
                player = (r, c)
                grid[r][c] = GOAL
                goals.add((r, c))
            elif cell == BOX:
                boxes.add((r, c))
                grid[r][c] = FLOOR
            elif cell == BOX_ON_GOAL:
                boxes.add((r, c))
                goals.add((r, c))
                grid[r][c] = GOAL
            elif cell == GOAL:
                goals.add((r, c))

    return grid, player, boxes, goals


def is_won(boxes, goals):
    return boxes == goals


def render(stdscr, grid, player, boxes, goals, level_idx, moves, history_len, cols):
    stdscr.clear()
    height, width = stdscr.getmaxyx()

    # 标题
    title = f"  推箱子  第 {level_idx + 1}/{len(LEVELS)} 关  步数: {moves}  "
    stdscr.addstr(0, 0, title[:width - 1], curses.color_pair(5) | curses.A_BOLD)

    # 渲染地图
    map_start_row = 2
    map_start_col = 2

    for r, row in enumerate(grid):
        for c, cell in enumerate(row):
            pos = (r, c)
            draw_r = map_start_row + r
            draw_c = map_start_col + c * 2  # 每格宽度2，更好看

            if draw_r >= height - 3 or draw_c >= width - 2:
                continue

            if pos == player:
                ch = '😀' if False else '@'  # curses 不支持 emoji
                if pos in goals:
                    stdscr.addstr(draw_r, draw_c, '@ ', curses.color_pair(4) | curses.A_BOLD)
                else:
                    stdscr.addstr(draw_r, draw_c, '@ ', curses.color_pair(3) | curses.A_BOLD)
            elif pos in boxes:
                if pos in goals:
                    stdscr.addstr(draw_r, draw_c, '■ ', curses.color_pair(2) | curses.A_BOLD)
                else:
                    stdscr.addstr(draw_r, draw_c, '□ ', curses.color_pair(1) | curses.A_BOLD)
            elif cell == WALL:
                stdscr.addstr(draw_r, draw_c, '██', curses.color_pair(6))
            elif cell == GOAL:
                stdscr.addstr(draw_r, draw_c, '× ', curses.color_pair(7))
            else:
                stdscr.addstr(draw_r, draw_c, '  ')

    # 操作提示
    hint1 = "WASD/方向键:移动  R:重置  U:撤销  N:下一关  Q:退出"
    hint2 = f"可撤销步数: {history_len}"
    bottom = height - 2
    if bottom > 0 and bottom < height:
        stdscr.addstr(bottom, 0, hint1[:width - 1], curses.color_pair(5))
    if bottom + 1 < height:
        stdscr.addstr(bottom + 1, 0, hint2[:width - 1])

    stdscr.refresh()


def show_win_screen(stdscr, level_idx, moves):
    stdscr.clear()
    height, width = stdscr.getmaxyx()
    msgs = [
        "★ 恭喜过关！★",
        f"第 {level_idx + 1} 关完成，共走 {moves} 步",
        "",
        "N - 下一关    R - 重玩    Q - 退出",
    ]
    start_r = height // 2 - len(msgs) // 2
    for i, msg in enumerate(msgs):
        col = max(0, (width - len(msg)) // 2)
        try:
            stdscr.addstr(start_r + i, col, msg, curses.color_pair(2) | curses.A_BOLD)
        except curses.error:
            pass
    stdscr.refresh()


def main(stdscr):
    curses.curs_set(0)
    stdscr.keypad(True)

    # 初始化颜色
    curses.start_color()
    curses.use_default_colors()
    curses.init_pair(1, curses.COLOR_YELLOW, -1)   # 箱子
    curses.init_pair(2, curses.COLOR_GREEN,  -1)   # 箱子到位 / 胜利
    curses.init_pair(3, curses.COLOR_CYAN,   -1)   # 玩家
    curses.init_pair(4, curses.COLOR_MAGENTA,-1)   # 玩家在目标上
    curses.init_pair(5, curses.COLOR_WHITE,  -1)   # 标题/提示
    curses.init_pair(6, curses.COLOR_WHITE,  curses.COLOR_WHITE)  # 墙
    curses.init_pair(7, curses.COLOR_RED,    -1)   # 目标点

    level_idx = 0
    won = False

    def load_level(idx):
        grid, player, boxes, goals = parse_level(LEVELS[idx])
        return grid, player, boxes, goals, 0, []  # grid, player, boxes, goals, moves, history

    grid, player, boxes, goals, moves, history = load_level(level_idx)
    height, width = stdscr.getmaxyx()

    DIRS = {
        ord('w'): (-1, 0), ord('W'): (-1, 0), curses.KEY_UP:    (-1, 0),
        ord('s'): ( 1, 0), ord('S'): ( 1, 0), curses.KEY_DOWN:  ( 1, 0),
        ord('a'): ( 0,-1), ord('A'): ( 0,-1), curses.KEY_LEFT:  ( 0,-1),
        ord('d'): ( 0, 1), ord('D'): ( 0, 1), curses.KEY_RIGHT: ( 0, 1),
    }

    while True:
        if won:
            show_win_screen(stdscr, level_idx, moves)
        else:
            render(stdscr, grid, player, boxes, goals, level_idx, moves, len(history), width)

        key = stdscr.getch()

        # 退出
        if key in (ord('q'), ord('Q')):
            break

        # 重置关卡
        if key in (ord('r'), ord('R')):
            grid, player, boxes, goals, moves, history = load_level(level_idx)
            won = False
            continue

        # 下一关
        if key in (ord('n'), ord('N')):
            if level_idx < len(LEVELS) - 1:
                level_idx += 1
                grid, player, boxes, goals, moves, history = load_level(level_idx)
                won = False
            continue

        # 撤销
        if key in (ord('u'), ord('U')):
            if history:
                player, boxes, moves = history.pop()
            continue

        if won:
            continue

        # 移动
        if key in DIRS:
            dr, dc = DIRS[key]
            nr, nc = player[0] + dr, player[1] + dc

            if nr < 0 or nr >= len(grid) or nc < 0 or nc >= len(grid[nr]):
                continue
            if grid[nr][nc] == WALL:
                continue

            if (nr, nc) in boxes:
                # 推箱子
                bnr, bnc = nr + dr, nc + dc
                if bnr < 0 or bnr >= len(grid) or bnc < 0 or bnc >= len(grid[bnr]):
                    continue
                if grid[bnr][bnc] == WALL or (bnr, bnc) in boxes:
                    continue
                # 保存历史
                history.append((player, frozenset(boxes), moves))
                boxes = boxes - {(nr, nc)} | {(bnr, bnc)}
                player = (nr, nc)
                moves += 1
            else:
                history.append((player, frozenset(boxes), moves))
                player = (nr, nc)
                moves += 1

            if is_won(boxes, goals):
                won = True


def run():
    try:
        curses.wrapper(main)
    except KeyboardInterrupt:
        pass
    print("感谢游玩推箱子！")


if __name__ == '__main__':
    run()
