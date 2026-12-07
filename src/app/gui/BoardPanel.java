/**
 * Copyright 2026 yusancky
 * Copyright 2026 li-ziliu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package app.gui;

import java.awt.Point;
import java.util.ArrayList;

import app.model.Board;
import app.model.piece.Piece;
import app.util.AppSettings;
import app.util.Svg;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * 主棋盘视图。它绘制棋盘背景（网格、九宫斜线、河界文字），并处理鼠标输入。
 */
public final class BoardPanel extends Pane {
    // 棋盘几何参数（单位：像素）
    private static final int CELL_SIZE = 52;
    private static final int MARGIN = 36;
    private static final int PIECE_RADIUS = 21;
    private static final int HIT_RADIUS = 23;
    private static final int LAST_MOVE_ORIGIN_RADIUS = 6;
    private static final int BOARD_WIDTH = MARGIN * 2 + CELL_SIZE * (Board.COLS - 1);
    private static final int BOARD_HEIGHT = MARGIN * 2 + CELL_SIZE * (Board.ROWS - 1);
    // 棋盘与棋子的主题颜色
    public static final Color BOARD_BACKGROUND = Color.rgb(239, 218, 179);
    private static final Color GRID_LINE = Color.rgb(117, 83, 51);
    private static final Color SELECTION_HIGHLIGHT = Color.rgb(31, 120, 119);
    private static final Color LAST_MOVE_HIGHLIGHT = Color.rgb(236, 183, 9);
    private static final Color TARGETED_PIECE_HIGHLIGHT = Color.rgb(243, 122, 9);
    private static final Color PIECE_FACE = Color.rgb(255, 248, 228);
    private static final Color PIECE_BORDER = Color.rgb(120, 79, 45);
    public static final String RED_PIECE_COLOR = "#B12B27";
    public static final String BLACK_PIECE_COLOR = "#2B2B2B";
    private static final Color RED_PIECE_TEXT = Color.web(RED_PIECE_COLOR);
    private static final Color BLACK_PIECE_TEXT = Color.web(BLACK_PIECE_COLOR);
    // 绘制网格与棋子描边时使用的线宽
    private static final float GRID_LINE_WIDTH = 1.5f;
    private static final float PIECE_BORDER_WIDTH = 2f;
    private static final float SELECTION_RING_WIDTH = 3f;
    private static final float HIGHLIGHT_RING_WIDTH = 4f;
    // 棋子被选中时在周围额外增加的半径
    private static final int SELECTION_RING_PADDING = 5;
    // 河界文字与棋子名称使用的字体
    private static final Font RIVER_FONT = Font.font("Serif", FontWeight.BOLD, 23);
    private static final Font PIECE_FONT = Font.font("Serif", FontWeight.BOLD, 28);

    private final Board board;
    private final Canvas canvas;
    private int highlightedRow = Board.NO_SELECTION;
    private int highlightedCol = Board.NO_SELECTION;

    private Group qwqSkinGroup = new Group();
    private boolean useQwqSkin;

    /**
     * 为给定棋盘创建面板，并绘制初始棋盘。
     *
     * @param board 由本面板渲染其状态的棋盘模型
     */
    public BoardPanel(Board board) {
        this.board = board;
        useQwqSkin = AppSettings.getUseQwqSkin();
        setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        canvas = new Canvas(BOARD_WIDTH, BOARD_HEIGHT);
        getChildren().addAll(canvas, qwqSkinGroup);
        syncPieces();
    }

    public Board getBoard() {
        return this.board;
    }

    /**
     * 将像素坐标映射到最近的交叉点；若点在棋盘外或离任何交叉点过远则返回 null。
     *
     * @param x 相对于本面板的像素 x 坐标
     * @param y 相对于本面板的像素 y 坐标
     * @return 最近交叉点的（列，行），若无则返回 null
     */
    public Point getIntersectionAt(double x, double y) {
        int col = (int) Math.round((x - MARGIN) / (double) CELL_SIZE);
        int row = (int) Math.round((y - MARGIN) / (double) CELL_SIZE);
        if (!board.isInside(row, col)) {
            return null;
        }
        double dx = x - screenX(col);
        double dy = y - screenY(row);
        if (dx * dx + dy * dy > HIT_RADIUS * HIT_RADIUS) {
            return null;
        }
        return new Point(col, row);
    }

    /**
     * 高亮指定交叉点上的棋子；若坐标为负则清除高亮。
     *
     * @param row 要高亮棋子的行，或负数以清除
     * @param col 要高亮棋子的列，或负数以清除
     */
    public void showSelection(int row, int col) {
        highlightedRow = row;
        highlightedCol = col;
        syncPieces();
    }

    /**
     * 依据当前棋盘状态，重绘绘制棋盘背景（网格、九宫斜线、河界文字）、棋子与合法落点。
     */
    public void syncPieces() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BOARD_BACKGROUND);
        g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        paintComponent(g);
        if (useQwqSkin) {
            qwqSkinGroup.setVisible(true);
            renderQwqSkin();
        } else {
            qwqSkinGroup.setVisible(false);
            drawPieces(g);
        }
        if (highlightedRow != Board.NO_SELECTION && highlightedCol != Board.NO_SELECTION) {
            int radius = PIECE_RADIUS + SELECTION_RING_PADDING;
            g.setStroke(SELECTION_HIGHLIGHT);
            g.setLineWidth(SELECTION_RING_WIDTH);
            g.strokeOval(screenX(highlightedCol) - radius, screenY(highlightedRow) - radius, radius * 2,
                    radius * 2);
        }
        drawLastMove(g);
        paintChildren(g);
    }

    public void renderQwqSkin() {
        qwqSkinGroup.getChildren().clear();
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null) {
                    continue;
                }
                String color = piece.isRed ? "red" : "black";
                String svgPath = "/images/pieces/" + piece.getClass().getSimpleName() + "-" + color + ".svg";
                Image image = new Svg(svgPath).toImage(PIECE_RADIUS * 2, piece.isRed ? RED_PIECE_COLOR : BLACK_PIECE_COLOR, "transparent");
                ImageView imageView = new ImageView();
                imageView.setImage(image);
                imageView.setX(screenX(col) - PIECE_RADIUS);
                imageView.setY(screenY(row) - PIECE_RADIUS);
                qwqSkinGroup.getChildren().add(imageView);
            }
        }
    }

    private ArrayList<Point> currentValidPositions = new ArrayList<>();

    public void setValidPositions(ArrayList<Point> positions) {
        this.currentValidPositions = positions;
        syncPieces();
    }

    /**
     * 在棋子之上绘制合法落点标记，避免吃子点被敌方棋子遮住。
     *
     * @param g 用于绘制的图形上下文
     */
    private void paintChildren(GraphicsContext g) {
        if (currentValidPositions == null || currentValidPositions.isEmpty()) {
            return;
        }
        g.setFill(SELECTION_HIGHLIGHT);
        g.setStroke(TARGETED_PIECE_HIGHLIGHT);
        g.setLineWidth(HIGHLIGHT_RING_WIDTH);
        for (Point point : currentValidPositions) {
            int row = point.x;
            int col = point.y;
            double x = screenX(col);
            double y = screenY(row);
            if (board.getPieceAt(row, col) == null) {
                int radius = 5;
                g.fillOval(x - radius, y - radius, radius * 2,
                        radius * 2);
            } else {
                int dRadius = useQwqSkin ? 2 : -1;
                int radius = PIECE_RADIUS + dRadius;
                g.strokeOval(x - radius, y - radius, radius * 2,
                        radius * 2);
            }
        }
    }

    /**
     * 标记上一步的起点及走子棋子。
     */
    private void drawLastMove(GraphicsContext g) {
        int[] move = board.getLastMoveCoordinates();
        if (move == null) {
            return;
        }

        double fromX = screenX(move[1]);
        double fromY = screenY(move[0]);
        g.setFill(LAST_MOVE_HIGHLIGHT);
        g.fillOval(fromX - LAST_MOVE_ORIGIN_RADIUS, fromY - LAST_MOVE_ORIGIN_RADIUS, LAST_MOVE_ORIGIN_RADIUS * 2,
                LAST_MOVE_ORIGIN_RADIUS * 2);

        int toRadius = PIECE_RADIUS + SELECTION_RING_PADDING - 2;
        double toX = screenX(move[3]);
        double toY = screenY(move[2]);
        g.setStroke(LAST_MOVE_HIGHLIGHT);
        g.setLineWidth(HIGHLIGHT_RING_WIDTH);
        g.strokeOval(toX - toRadius, toY - toRadius, toRadius * 2,
                toRadius * 2);
    }

    /**
     * 绘制棋盘背景（网格、九宫斜线、河界文字）。
     *
     * @param g 用于绘制的图形上下文
     */
    private void paintComponent(GraphicsContext g) {
        g.setStroke(GRID_LINE);
        g.setLineWidth(GRID_LINE_WIDTH);
        for (int row = 0; row < Board.ROWS; row++) {
            drawGridLine(g, row, 0, row, Board.COLS - 1);
        }
        for (int col = 0; col < Board.COLS; col++) {
            if (col == 0 || col == Board.COLS - 1) {
                drawGridLine(g, 0, col, Board.ROWS - 1, col);
            } else {
                drawGridLine(g, 0, col, 4, col);
                drawGridLine(g, 5, col, Board.ROWS - 1, col);
            }
        }
        drawGridLine(g, 0, 3, 2, 5);
        drawGridLine(g, 0, 5, 2, 3);
        drawGridLine(g, 7, 3, 9, 5);
        drawGridLine(g, 7, 5, 9, 3);
        g.setFill(GRID_LINE);
        g.setFont(RIVER_FONT);
        double riverY = (screenY(4) + screenY(5)) / 2;
        drawCenteredText(g, "楚 河", screenX(2), riverY);
        drawCenteredText(g, "汉 界", screenX(6), riverY);
    }

    /**
     * 在两个交叉点之间绘制一条网格线。
     *
     * @param g       用于绘制的图形上下文
     * @param fromRow 起始行
     * @param fromCol 起始列
     * @param toRow   结束行
     * @param toCol   结束列
     */
    private void drawGridLine(GraphicsContext g, int fromRow, int fromCol,
            int toRow, int toCol) {
        g.strokeLine(screenX(fromCol), screenY(fromRow), screenX(toCol),
                screenY(toRow));
    }

    /**
     * 绘制棋子面、边框、名称以及可选的选中圈。
     *
     * @param g 用于绘制的图形上下文
     */
    private void drawPieces(GraphicsContext g) {
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null) {
                    continue;
                }
                g.setFill(PIECE_FACE);
                g.fillOval(screenX(col) - PIECE_RADIUS, screenY(row) - PIECE_RADIUS, PIECE_RADIUS * 2,
                        PIECE_RADIUS * 2);
                g.setStroke(PIECE_BORDER);
                g.setLineWidth(PIECE_BORDER_WIDTH);
                g.strokeOval(screenX(col) - PIECE_RADIUS, screenY(row) - PIECE_RADIUS, PIECE_RADIUS * 2,
                        PIECE_RADIUS * 2);
                g.setFill(piece.isRed ? RED_PIECE_TEXT : BLACK_PIECE_TEXT);
                g.setFont(PIECE_FONT);
                drawCenteredText(g, piece.name, screenX(col), screenY(row));
            }
        }
    }

    /**
     * 在给定点的水平中心绘制文字。
     *
     * @param g    用于绘制的图形上下文
     * @param text 要绘制的文字
     * @param x    水平中心的像素坐标
     * @param y    垂直中心的像素坐标
     */
    private static void drawCenteredText(GraphicsContext g, String text, double x,
            double y) {
        double fontSize = g.getFont().getSize();
        double width = text.length() * fontSize;
        g.fillText(text, x - width / 2, y + fontSize / 3);
    }

    /**
     * 将列索引转换为对应的像素 x 坐标。
     *
     * @param col 列索引
     * @return 该列交叉点的像素 x 坐标
     */
    private double screenX(int col) {
        return MARGIN + col * CELL_SIZE;
    }

    /**
     * 将行索引转换为对应的像素 y 坐标。
     *
     * @param row 行索引
     * @return 该行交叉点的像素 y 坐标
     */
    private double screenY(int row) {
        return MARGIN + row * CELL_SIZE;
    }
}
