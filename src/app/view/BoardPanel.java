package app.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JComponent;
import javax.swing.JPanel;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 主棋盘视图。它绘制棋盘背景（网格、九宫斜线、河界文字），并为每枚棋子托管一个 {@link PieceView}
 * 组件，按交叉点布局。所有鼠标输入均由本面板处理。
 */
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    // 棋盘几何参数（单位：像素）
    private static final int CELL_SIZE = 52;
    private static final int MARGIN = 36;
    private static final int PIECE_RADIUS = 21;
    private static final int HIT_RADIUS = 23;
    // 棋盘与棋子的主题颜色
    private static final Color BOARD_BACKGROUND = new Color(239, 218, 179);
    private static final Color GRID_LINE = new Color(117, 83, 51);
    private static final Color SELECTION_HIGHLIGHT = new Color(31, 120, 119);
    private static final Color PIECE_FACE = new Color(255, 248, 228);
    private static final Color PIECE_BORDER = new Color(120, 79, 45);
    private static final Color RED_PIECE_TEXT = new Color(177, 43, 39);
    private static final Color BLACK_PIECE_TEXT = new Color(43, 43, 43);
    // 绘制网格与棋子描边时使用的线宽
    private static final float GRID_LINE_WIDTH = 1.5f;
    private static final float PIECE_BORDER_WIDTH = 2f;
    private static final float SELECTION_RING_WIDTH = 3f;
    // 棋子被选中时在周围额外增加的半径
    private static final int SELECTION_RING_PADDING = 5;
    // 河界文字与棋子名称使用的字体
    private static final Font RIVER_FONT = new Font(Font.SERIF, Font.BOLD, 23);
    private static final Font PIECE_FONT = new Font(Font.SERIF, Font.BOLD, 28);
    // 单个棋子组件的尺寸；需足够大以容纳其选中圈
    private static final int PIECE_VIEW_DIAMETER = 2 * (PIECE_RADIUS + SELECTION_RING_PADDING) + (int) SELECTION_RING_WIDTH + 2;
    private final Board board;
    private int highlightedRow = -1;
    private int highlightedCol = -1;
    private final PieceView[][] pieceViews = new PieceView[Board.ROWS][Board.COLS];

    /**
     * 为给定棋盘创建面板，并构建初始棋子视图。
     *
     * @param board 由本面板渲染其状态的棋盘模型
     */
    public BoardPanel(Board board) {
        this.board = board;
        setBackground(BOARD_BACKGROUND);
        setLayout(null);
        setPreferredSize(new Dimension(MARGIN * 2 + CELL_SIZE * (Board.COLS - 1), MARGIN * 2 + CELL_SIZE * (Board.ROWS - 1)));
        syncPieces();
    }

    /**
     * 将像素坐标映射到最近的交叉点；若点在棋盘外或离任何交叉点过远则返回 null。
     *
     * @param x 相对于本面板的像素 x 坐标
     * @param y 相对于本面板的像素 y 坐标
     * @return 最近交叉点的（列，行），若无则返回 null
     */
    public Point getIntersectionAt(int x, int y) {
        int col = (int) Math.round((x - MARGIN) / (double) CELL_SIZE);
        int row = (int) Math.round((y - MARGIN) / (double) CELL_SIZE);
        if (!board.isInside(row, col)) {
            return null;
        }
        int dx = x - screenX(col);
        int dy = y - screenY(row);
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
        if (highlightedRow != -1 && highlightedCol != -1 && pieceViews[highlightedRow][highlightedCol] != null) {
            pieceViews[highlightedRow][highlightedCol].setSelected(false);
        }
        highlightedRow = row;
        highlightedCol = col;
        if (row != -1 && col != -1 && pieceViews[row][col] != null) {
            pieceViews[row][col].setSelected(true);
        }
        repaint();
    }

    /**
     * 依据当前棋盘状态重建所有棋子组件。在启动时以及每次成功走子后调用。
     */
    public void syncPieces() {
        for (Component c : getComponents()) {
            if (c instanceof PieceView) {
                remove(c);
            }
        }
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                pieceViews[row][col] = null;
            }
        }
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null) {
                    continue;
                }
                PieceView view = new PieceView(piece);
                int centerX = screenX(col);
                int centerY = screenY(row);
                view.setBounds(centerX - PIECE_VIEW_DIAMETER / 2, centerY - PIECE_VIEW_DIAMETER / 2, PIECE_VIEW_DIAMETER, PIECE_VIEW_DIAMETER);
                if (row == highlightedRow && col == highlightedCol) {
                    view.setSelected(true);
                }
                add(view);
                pieceViews[row][col] = view;
            }
        }
        revalidate();
        repaint();
    }

    private ArrayList<Point> currentValidPositions = new ArrayList<>();

    public void setValidPositions(ArrayList<Point> positions) {
        this.currentValidPositions = positions;
        repaint();
    }

    /**
     * 绘制棋盘背景（网格、九宫斜线、河界文字）。棋子组件随后由 Swing 作为子组件绘制。
     *
     * @param graphics 用于绘制的图形上下文
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBoard(g);
        g.dispose();
    }

    /**
     * 在棋子组件之上绘制合法落点标记，避免吃子点被敌方棋子遮住。
     *
     * @param graphics 用于绘制的图形上下文
     */
    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (currentValidPositions == null || currentValidPositions.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(SELECTION_HIGHLIGHT);
        for (Point point : currentValidPositions) {
            int x = screenX(point.y);
            int y = screenY(point.x);
            int radius = 5;
            g.fillOval(x - radius, y - radius, radius * 2,
                    radius * 2);
        }
        g.dispose();
    }

    /**
     * 绘制网格线、九宫斜线与河界文字。
     *
     * @param g 用于绘制的图形上下文
     */
    private void drawBoard(Graphics2D g) {
        g.setColor(GRID_LINE);
        g.setStroke(new BasicStroke(GRID_LINE_WIDTH));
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
        g.setFont(RIVER_FONT);
        int riverY = (screenY(4) + screenY(5)) / 2;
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
    private void drawGridLine(Graphics2D g, int fromRow, int fromCol,
            int toRow, int toCol) {
        g.drawLine(screenX(fromCol), screenY(fromRow), screenX(toCol),
                screenY(toRow));
    }

    /**
     * 在给定点的水平中心绘制文字。
     *
     * @param g    用于绘制的图形上下文
     * @param text 要绘制的文字
     * @param x    水平中心的像素坐标
     * @param y    垂直中心的像素坐标
     */
    private static void drawCenteredText(Graphics2D g, String text, int x,
            int y) {
        FontMetrics metrics = g.getFontMetrics();
        int baseline = y + (metrics.getAscent() - metrics.getDescent()) / 2;
        g.drawString(text, x - metrics.stringWidth(text) / 2, baseline);
    }

    /**
     * 将列索引转换为对应的像素 x 坐标。
     *
     * @param col 列索引
     * @return 该列交叉点的像素 x 坐标
     */
    private int screenX(int col) {
        return MARGIN + col * CELL_SIZE;
    }

    /**
     * 将行索引转换为对应的像素 y 坐标。
     *
     * @param row 行索引
     * @return 该行交叉点的像素 y 坐标
     */
    private int screenY(int row) {
        return MARGIN + row * CELL_SIZE;
    }

    /**
     * 将单枚棋子作为独立的 Swing 组件渲染。它绘制棋子面、边框、名称以及可选的选中圈。它对鼠标命中测试透明，因此点击由父级
     * {@code BoardPanel} 处理。
     */
    private static final class PieceView extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Piece piece;
        private boolean selected;

        /**
         * 为给定棋子创建视图。
         *
         * @param piece 由本组件渲染的棋子模型
         */
        PieceView(Piece piece) {
            this.piece = piece;
            setOpaque(false);
        }

        /**
         * 设置本棋子是否处于选中状态，并重新绘制。
         *
         * @param selected 若为 true 则绘制选中圈，否则不绘制
         */
        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        /**
         * 始终返回 false，使本组件永远不会成为鼠标目标，从而让点击穿透到父级面板。
         *
         * @param x 相对于本组件的 x 坐标
         * @param y 相对于本组件的 y 坐标
         * @return false
         */
        @Override
        public boolean contains(int x, int y) {
            return false;
        }

        /**
         * 绘制棋子面、边框、名称以及可选的选中圈。
         *
         * @param graphics 用于绘制的图形上下文
         */
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            if (selected) {
                g.setColor(SELECTION_HIGHLIGHT);
                g.setStroke(new BasicStroke(SELECTION_RING_WIDTH));
                int r = PIECE_RADIUS + SELECTION_RING_PADDING;
                g.drawOval(cx - r, cy - r, r * 2,
                        r * 2);
            }
            g.setColor(PIECE_FACE);
            g.fillOval(cx - PIECE_RADIUS, cy - PIECE_RADIUS, PIECE_RADIUS * 2,
                    PIECE_RADIUS * 2);
            g.setColor(PIECE_BORDER);
            g.setStroke(new BasicStroke(PIECE_BORDER_WIDTH));
            g.drawOval(cx - PIECE_RADIUS, cy - PIECE_RADIUS, PIECE_RADIUS * 2,
                    PIECE_RADIUS * 2);
            g.setColor(piece.isRed() ? RED_PIECE_TEXT : BLACK_PIECE_TEXT);
            g.setFont(PIECE_FONT);
            drawCenteredText(g, piece.getName(), cx, cy);
            g.dispose();
        }
    }
}
