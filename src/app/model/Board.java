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
package app.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import app.bridge.com.t68;
import app.model.piece.Piece;
import app.model.piece.impl.Advisor;
import app.model.piece.impl.Cannon;
import app.model.piece.impl.Chariot;
import app.model.piece.impl.Elephant;
import app.model.piece.impl.General;
import app.model.piece.impl.Horse;
import app.model.piece.impl.Soldier;
import app.util.GameDialogs;
import app.util.JsonStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 维护棋盘状态，提供走子的校验与执行。每枚棋子存储在一个按（行，列）索引的二维数组中。
 */
public class Board {
    public enum GameResult {
        ONGOING,
        RED_WIN,
        BLACK_WIN,
        DRAW
    }

    public enum GameEndReason {
        DRAW,
        CHECKMATE,
        STALEMATE,
        RESIGN,
        TIMEOUT
    }

    public enum MoveResult{
        SUCCESS,
        ILLEGAL_MOVE,
        CHECKMATE,
    }

    public boolean isRedTurn = true;
    private GameResult gameResult = GameResult.ONGOING;

    // 棋盘尺寸（交叉点数量）
    public static final int ROWS = 10;
    public static final int COLS = 9;

    // 九宫边界
    public static final int PALACE_COL_MIN = 3;
    public static final int PALACE_COL_MAX = 5;
    public static final int RED_PALACE_ROW_MIN = 7;
    public static final int RED_PALACE_ROW_MAX = 9;
    public static final int BLACK_PALACE_ROW_MIN = 0;
    public static final int BLACK_PALACE_ROW_MAX = 2;

    public static final int NO_SELECTION = -1;

    // 棋子存储，按 [行][列] 索引
    private final Piece[][] pieces = new Piece[ROWS][COLS];

    /**
     * 创建棋盘并摆放初始棋子。
     */
    public Board() {
        initializePieces();
    }

    /**
     * 摆放起始棋子。
     */
    private void initializePieces() {
        pieces[0][0] = new Chariot(false);
        pieces[0][1] = new Horse(false);
        pieces[0][2] = new Elephant(false);
        pieces[0][3] = new Advisor(false);
        pieces[0][4] = new General(false);
        pieces[0][5] = new Advisor(false);
        pieces[0][6] = new Elephant(false);
        pieces[0][7] = new Horse(false);
        pieces[0][8] = new Chariot(false);
        pieces[2][1] = new Cannon(false);
        pieces[2][7] = new Cannon(false);
        pieces[3][0] = new Soldier(false);
        pieces[3][2] = new Soldier(false);
        pieces[3][4] = new Soldier(false);
        pieces[3][6] = new Soldier(false);
        pieces[3][8] = new Soldier(false);
        pieces[6][0] = new Soldier(true);
        pieces[6][2] = new Soldier(true);
        pieces[6][4] = new Soldier(true);
        pieces[6][6] = new Soldier(true);
        pieces[6][8] = new Soldier(true);
        pieces[7][1] = new Cannon(true);
        pieces[7][7] = new Cannon(true);
        pieces[9][0] = new Chariot(true);
        pieces[9][1] = new Horse(true);
        pieces[9][2] = new Elephant(true);
        pieces[9][3] = new Advisor(true);
        pieces[9][4] = new General(true);
        pieces[9][5] = new Advisor(true);
        pieces[9][6] = new Elephant(true);
        pieces[9][7] = new Horse(true);
        pieces[9][8] = new Chariot(true);
    }

    /**
     * 判断给定坐标是否在棋盘范围内。
     *
     * @param row 行索引
     * @param col 列索引
     * @return 若坐标合法则返回 true
     */
    public boolean isInside(int row, int col) {
        return row >= 0
                && row < ROWS
                && col >= 0
                && col < COLS;
    }

    /**
     * 返回指定坐标上的棋子；若为空或越界则返回 null。
     *
     * @param row 行索引
     * @param col 列索引
     * @return （row, col）处的棋子，或 null
     */
    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    /**
     * 记录一次走子，包括起点、终点、行棋方、被吃掉的棋子。
     */
    private static final class Move {
        private final int fromRow;
        private final int fromCol;
        private final int toRow;
        private final int toCol;
        private final boolean redMoved;
        private final Piece capturedPiece;
        private final String notation;

        private Move(
                int fromRow,
                int fromCol,
                int toRow,
                int toCol,
                boolean redMoved,
                Piece capturedPiece,
                Piece[][] boardBeforeMove) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.redMoved = redMoved;
            this.capturedPiece = capturedPiece;
            this.notation = t68.formatMove(boardBeforeMove, fromRow, fromCol, toRow, toCol);
        }

        public int toInt() {
            return (redMoved ? 1 : -1) * (((fromRow * 10 + fromCol) * 10 + toRow) * 10 + toCol);
        }

        @Override
        public String toString() {
            return notation;
        }
    }

    /**
     * 将存档中的整数走法解码为内部 Move。
     */
    private Move toMove(int moveInt) {
        return new Move(
                Math.abs(moveInt) / 1000 % 10,
                Math.abs(moveInt) / 100 % 10,
                Math.abs(moveInt) / 10 % 10,
                Math.abs(moveInt) % 10,
                moveInt > 0,
                null,
                pieces);
    }

    /**
     * 将存档中的整数走法还原到当前棋盘。
     *
     * @param moveInt 存档中的走法整数，正数表示红方走子
     * @return 若走法与当前回合一致且合法、已执行则返回 true
     */
    public MoveResult restoreMove(int moveInt) {
        Move move = toMove(moveInt);
        if (move.redMoved != isRedTurn) {
            return MoveResult.ILLEGAL_MOVE;
        }
        return tryMove(move.fromRow, move.fromCol, move.toRow, move.toCol);
    }

    public final ObservableList<Move> moveHistory = FXCollections.observableArrayList();

    /**
     * 判断在给定走子逻辑应用后，两将是否照面；不修改棋盘。红将必在己方九宫，找到它后沿同列向上，
     * 遇到的第一个棋子若是黑将则说明照面，否则被挡住或已到棋盘上边界。
     *
     * @param fromRow   走子起点行
     * @param fromCol   走子起点列
     * @param toRow     走子终点行
     * @param toCol     走子终点列
     * @param applyMove 是否按走子后的局面判断；为 false 时忽略起点终点，按当前局面判断
     * @return 两将是否照面
     */
    private boolean generalsFace(int fromRow, int fromCol, int toRow,
            int toCol, boolean applyMove) {
        int redRow = NO_SELECTION;
        int redCol = NO_SELECTION;
        for (int row = RED_PALACE_ROW_MIN; row <= RED_PALACE_ROW_MAX; row++) {
            for (int col = PALACE_COL_MIN; col <= PALACE_COL_MAX; col++) {
                Piece p = pieceForCheck(row, col, fromRow, fromCol, toRow, toCol,
                        applyMove);
                if (p instanceof General && p.isRed) {
                    redRow = row;
                    redCol = col;
                }
            }
        }
        if (redRow == NO_SELECTION) {
            return false;
        }
        for (int row = redRow - 1; row >= 0; row--) {
            Piece p = pieceForCheck(row, redCol, fromRow, fromCol, toRow, toCol,
                    applyMove);
            if (p == null) {
                continue;
            }
            return p instanceof General && !p.isRed;
        }
        return false;
    }

    /**
     * 返回校验时指定格子上的“逻辑棋子”：applyMove 为 true 时按走子后的状态看待，否则按当前状态。
     */
    private Piece pieceForCheck(
            int row,
            int col,
            int fromRow,
            int fromCol,
            int toRow,
            int toCol,
            boolean applyMove) {
        if (applyMove) {
            if (row == fromRow && col == fromCol) {
                return null;
            }
            if (row == toRow && col == toCol) {
                return pieces[fromRow][fromCol];
            }
        }
        return pieces[row][col];
    }

    /**
     * 判断指定走子后的局面中，movingSide 的将是否能被对方棋子直接吃到。
     * 此方法会临时应用走子并恢复原局面，因此不会改变棋盘状态或走子历史。
     */
    private boolean isGeneralCapturable(int fromRow, int fromCol, int toRow,
            int toCol) {
        Piece movingPiece = pieces[fromRow][fromCol];
        Piece capturedPiece = pieces[toRow][toCol];
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = movingPiece;
        try {
            int generalRow = NO_SELECTION;
            int generalCol = NO_SELECTION;
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    Piece piece = pieces[row][col];
                    if (piece instanceof General && piece.isRed == movingPiece.isRed) {
                        generalRow = row;
                        generalCol = col;
                    }
                }
            }
            if (generalRow == NO_SELECTION) {
                return false;
            }
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    Piece piece = pieces[row][col];
                    if (piece != null && piece.isRed != movingPiece.isRed && piece.canMove(this, row, col, generalRow, generalCol)) {
                        return true;
                    }
                }
            }
            return false;
        } finally {
            pieces[fromRow][fromCol] = movingPiece;
            pieces[toRow][toCol] = capturedPiece;
        }
    }

    /**
     * 判断当前回合方是否至少存在一个不会暴露己方将帅的合法走法。
     */
    public boolean hasAnySafeMove() {
        if (isGameOver()) {
            return false;
        }
        for (int fromRow = 0; fromRow < ROWS; fromRow++) {
            for (int fromCol = 0; fromCol < COLS; fromCol++) {
                Piece piece = pieces[fromRow][fromCol];
                if (piece == null || piece.isRed != isRedTurn) {
                    continue;
                }
                for (int toRow = 0; toRow < ROWS; toRow++) {
                    for (int toCol = 0; toCol < COLS; toCol++) {
                        if (isLegalMove(fromRow, fromCol, toRow, toCol)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * 设置对局结果。
     *
     * @param isRed  胜方是否为红方
     * @param reason 结束原因
     */
    public void finishGame(boolean isRed, GameEndReason reason) {
        if (isGameOver()) {
            return;
        }
        gameResult = switch (reason) {
                    case DRAW -> GameResult.DRAW;
                    case CHECKMATE, STALEMATE, RESIGN, TIMEOUT -> isRed ? GameResult.RED_WIN : GameResult.BLACK_WIN;
                };
        GameDialogs.finishingAlert(isRedTurn, switch (reason) {
            case RESIGN -> GameEndReason.RESIGN;
            case TIMEOUT -> GameEndReason.TIMEOUT;
            case CHECKMATE -> GameEndReason.CHECKMATE;
            case STALEMATE -> GameEndReason.STALEMATE;
            case DRAW -> GameEndReason.DRAW;
        });
        if (UserSession.username != null && !UserSession.username.isBlank()) {
            List<Integer> moves = new ArrayList<>(moveHistory.size());
            for (Move move : moveHistory) {
                moves.add(move.toInt());
            }
            String time = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
            JSONObject root = JsonStore.data();
            JSONObject archives = root.optJSONObject("archives");
            if (archives == null) {
                archives = new JSONObject();
                root.put("archives", archives);
            }
            JSONObject userArchives = archives.optJSONObject(UserSession.username);
            if (userArchives == null) {
                userArchives = new JSONObject();
                archives.put(UserSession.username, userArchives);
            }
            userArchives.put(time, new JSONArray(moves));
            JsonStore.save();
        }
    }

    public boolean isGameOver() {
        return gameResult != GameResult.ONGOING;
    }

    public GameResult getGameResult() {
        return gameResult;
    }

    /**
     * 当前回合方认输。
     */
    public void resign() {
        finishGame(!isRedTurn, GameEndReason.RESIGN);
    }

    /**
     * 判断一次走法是否完整合法。这是高亮提示与实际执行共用的唯一规则入口，不修改棋盘。
     *
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 该走法在真实执行时是否会被接受
     */
    public boolean isLegalMove(int fromRow, int fromCol, int toRow,
            int toCol) {
        if (isGameOver()) {
            return false;
        }
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }
        Piece piece = getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return false;
        }
        if (piece.isRed != isRedTurn) {
            return false;
        }
        // 己方占用已由 Piece.canMove 内部统一拦截，敌方棋子此处允许吃子。
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        return !generalsFace(fromRow, fromCol, toRow, toCol, true) && !isGeneralCapturable(fromRow, fromCol, toRow, toCol);
    }

    /**
     * 校验并在合法时执行一次走子：复用 {@link #isLegalMove} 完成全部规则判断，然后更新棋盘数组。
     *
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若走子已执行则返回 true
     */
    public MoveResult tryMove(int fromRow, int fromCol, int toRow,
                           int toCol) {
        if (!isLegalMove(fromRow, fromCol, toRow, toCol)) {
            return MoveResult.ILLEGAL_MOVE;
        }
        Piece piece = pieces[fromRow][fromCol];
        Piece eatenPiece = pieces[toRow][toCol];
        Move move = new Move(fromRow, fromCol, toRow, toCol, isRedTurn, eatenPiece,
                pieces);
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;
        moveHistory.add(move);
        isRedTurn = !isRedTurn;
        if (!hasAnySafeMove()) {
            return MoveResult.CHECKMATE;
        }
        return MoveResult.SUCCESS;
    }

    /**
     * 返回最近一次走子的起点和终点坐标，若尚未走子则返回 null。
     *
     * @return 依次包含起点行、起点列、终点行、终点列的数组
     */
    public int[] getLastMoveCoordinates() {
        if (moveHistory.isEmpty()) {
            return null;
        }
        Move lastMove = moveHistory.getLast();
        return new int[] {lastMove.fromRow, lastMove.fromCol, lastMove.toRow, lastMove.toCol};
    }

    /**
     * 撤销最近一次走子，恢复棋子、行棋方以及对局状态。
     */
    public void withdrawMove() {
        if (!moveHistory.isEmpty()) {
            Move lastMove = moveHistory.removeLast();
            pieces[lastMove.fromRow][lastMove.fromCol] = pieces[lastMove.toRow][lastMove.toCol];
            pieces[lastMove.toRow][lastMove.toCol] = lastMove.capturedPiece;
            isRedTurn = lastMove.redMoved;
            gameResult = GameResult.ONGOING;
        }
    }
}
