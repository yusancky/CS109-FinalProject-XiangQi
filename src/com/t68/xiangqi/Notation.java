package com.t68.xiangqi;

import app.connector.com.t68;

/**
 * 中文标准纵线记谱（纯文本、最紧凑的传统棋谱写法）。
 *
 * <p>格式：棋子名 + 起始纵线 + 动作 + 数字，例如「炮二平五」「马8进7」「前车进一」。
 * <ul>
 *   <li>红方纵线用汉字数字 一~九，从红方右手边起算（col 8 = 一，col 0 = 九）</li>
 *   <li>黑方纵线用阿拉伯数字 1~9，从黑方右手边起算（col 0 = 1，col 8 = 9）</li>
 *   <li>平 = 目标纵线号；进/退 = 直行子记步数、斜行子（马相仕）记目标纵线号</li>
 *   <li>同一方同类型棋子处于同一纵线时，以「前/后」（或 前中后、一二三四五）替代纵线号</li>
 * </ul>
 *
 * <p>另提供 ICCS 坐标串（如 h2e2），一行即可保存全部着法，便于导入其他棋软。
 */
public final class Notation {

    private static final String[] CN = {"一", "二", "三", "四", "五", "六",
            "七", "八", "九"};

    private static final String[][] NAMES = {
        {},
        {"", "帅", "将"}, // KING
        {"", "仕", "士"}, // ADVISOR
        {"", "相", "象"}, // ELEPHANT
        {"", "马", "马"}, // HORSE
        {"", "车", "车"}, // ROOK
        {"", "炮", "炮"}, // CANNON
        {"", "兵", "卒"} // PAWN
    };

    private Notation() {}

    /** 走子前调用：传入当前棋盘，生成该步的标准记谱文本 */
    public static String of(int[] board, int from, int to) {
        int piece = board[from];
        int who = t68.signOf(piece);
        int type = t68.typeOf(piece);
        if (who == 0 || type < 1 || type > 7) {
            return "??";
        }

        int fr = t68.rowOf(from);
        int fc = t68.colOf(from);
        int tr = t68.rowOf(to);
        int tc = t68.colOf(to);

        String name = NAMES[type][who == t68.RED ? 1 : 2];
        // 两种开头不能混用：
        //   普通纵线号 → 棋子名在后，如「炮二」「马8」
        //   前/后标记   → 棋子名在后，如「前炮」「后马」（标记必须在棋子名之前）
        String mark = sameFileMark(board, piece, fc, fr, who);
        String head = (mark != null) ? (mark + name) : (name + fileNumber(who, fc));

        String action;
        String number;
        if (tr == fr) {
            action = "平";
            number = fileNumber(who, tc);
        } else {
            boolean forward = who == t68.RED ? (tr < fr) : (tr > fr);
            action = forward ? "进" : "退";
            if (type == t68.HORSE || type == t68.ELEPHANT || type == t68.ADVISOR) {
                number = fileNumber(who, tc); // 斜行子记目标纵线
            } else {
                number = numeral(who, Math.abs(tr - fr)); // 直行子记步数
            }
        }
        return head + action + number;
    }

    /** 纵线号：红 9-col，黑 col+1 */
    private static String fileNumber(int who, int col) {
        int n = who == t68.RED ? (t68.COLS - col) : (col + 1);
        return numeral(who, n);
    }

    private static String numeral(int who, int n) {
        if (n < 1 || n > 9) {
            return "?";
        }
        return who == t68.RED ? CN[n - 1] : String.valueOf(n);
    }

    /**
     * 同一纵线上若有多个同方同类型棋子，返回「前/后」等标记；否则返回 null。
     * 红方「前」= 行号较小（更靠近对方）；黑方「前」= 行号较大。
     */
    private static String sameFileMark(int[] board, int piece, int col,
            int row, int who) {
        int count = 0;
        for (int r = 0; r < t68.ROWS; r++) {
            if (board[t68.index(r, col)] == piece) {
                count++;
            }
        }
        if (count <= 1) {
            return null;
        }

        int order = 0; // 0-based，0 = 最前
        for (int r = 0; r < t68.ROWS; r++) {
            if (row == r) {
                break;
            }
            if (board[t68.index(r, col)] == piece) {
                if (who == t68.RED) {
                    order++; // 红：行号小的在前
                }
            }
        }
        if (who == t68.BLACK) {
            // 黑：行号大的在前，重新数一遍
            order = 0;
            for (int r = t68.ROWS - 1; r >= 0; r--) {
                if (row == r) {
                    break;
                }
                if (board[t68.index(r, col)] == piece) {
                    order++;
                }
            }
        }

        if (count == 2) {
            return order == 0 ? "前" : "后";
        }
        if (count == 3) {
            return order == 0
                    ? "前"
                    : (order == 1 ? "中" : "后");
        }
        // 4 个及以上（多兵同列）：按前后顺序用汉字数字
        return order < 9 ? CN[order] : "末";
    }

    /** ICCS 坐标：文件 a-i 从左到右（红方视角），行 0-9 从红方底线到黑方底线 */
    public static String iccs(int from, int to) {
        return square(from) + square(to);
    }

    private static String square(int index) {
        int r = t68.rowOf(index);
        int c = t68.colOf(index);
        return String.valueOf((char) ('a' + c)) + (t68.ROWS - 1 - r);
    }
}
