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
package app.connector.com;

import app.model.Board;
import app.model.piece.Piece;
import app.model.piece.impl.Advisor;
import app.model.piece.impl.Cannon;
import app.model.piece.impl.Chariot;
import app.model.piece.impl.Elephant;
import app.model.piece.impl.General;
import app.model.piece.impl.Horse;
import app.model.piece.impl.Soldier;
import com.t68.xiangqi.Notation;

/**
 * Bridges this application's piece model to the integer-board API used by
 * {@link Notation}.
 */
public final class t68 {
    public static final int COLS = Board.COLS;
    public static final int ROWS = Board.ROWS;

    public static final int KING = 1;
    public static final int ADVISOR = 2;
    public static final int ELEPHANT = 3;
    public static final int HORSE = 4;
    public static final int ROOK = 5;
    public static final int CANNON = 6;
    public static final int PAWN = 7;

    public static final int RED = 1;
    public static final int BLACK = -1;

    private t68() {}

    public static String formatMove(Piece[][] pieces, int fromRow, int fromCol,
            int toRow, int toCol) {
        int[] encodedBoard = new int[ROWS * COLS];
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                encodedBoard[index(row, col)] = encode(pieces[row][col]);
            }
        }
        return Notation.of(encodedBoard, index(fromRow, fromCol), index(toRow, toCol));
    }

    public static int index(int row, int col) {
        return row * COLS + col;
    }

    public static int rowOf(int index) {
        return index / COLS;
    }

    public static int colOf(int index) {
        return index % COLS;
    }

    public static int signOf(int piece) {
        return Integer.compare(piece, 0);
    }

    public static int typeOf(int piece) {
        return Math.abs(piece);
    }

    private static int encode(Piece piece) {
        if (piece == null) {
            return 0;
        }
        int type;
        if (piece instanceof General) {
            type = KING;
        } else if (piece instanceof Advisor) {
            type = ADVISOR;
        } else if (piece instanceof Elephant) {
            type = ELEPHANT;
        } else if (piece instanceof Horse) {
            type = HORSE;
        } else if (piece instanceof Chariot) {
            type = ROOK;
        } else if (piece instanceof Cannon) {
            type = CANNON;
        } else if (piece instanceof Soldier) {
            type = PAWN;
        } else {
            throw new IllegalArgumentException("Unsupported Xiangqi piece: " + piece.getClass());
        }
        return piece.isRed ? type : -type;
    }
}
