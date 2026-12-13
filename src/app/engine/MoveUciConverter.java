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
package app.engine;

import java.util.List;

import app.model.Move;

public final class MoveUciConverter {
    public static String MoveHistoryToUci(List<Integer> encodedMoves, int rankBase) {
        StringBuilder result = new StringBuilder();
        for (int encoded : encodedMoves) {
            if (!result.isEmpty()) {
                result.append(' ');
            }
            int value = Math.abs(encoded);
            result.append((char) ('a' + value / 100 % 10))
                    .append(rankBase + 9 - value / 1000 % 10);
            result.append((char) ('a' + value % 10))
                    .append(rankBase + 9 - value / 10 % 10);
        }
        return result.toString();
    }

    public static Move UciToMove(String uciMove, int rankBase) {
        char[] chars = uciMove.toCharArray();
        int[] cols = new int[2];
        int[] ranks = new int[2];
        int index = -1;
        for (char ch : chars) {
            if (ch >= 'a' && ch <= 'i') {
                cols[++index] = ch - 'a';
            } else {
                ranks[index] = ranks[index] * 10 + ch - '0';
            }
        }
        return new Move(9 + rankBase - ranks[0], cols[0],
                9 + rankBase - ranks[1], cols[1]);
    }
}
