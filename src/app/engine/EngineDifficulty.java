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

public enum EngineDifficulty {
    MINIMAL(-20, 1),
    LOW(-8, 4),
    MEDIUM(5, 7),
    HIGH(10, 12),
    MAX(15, 20),
    ULTRA(20, 30);

    public final int fairyStockfishSkill;
    public final int searchDepth;

    EngineDifficulty(int fairyStockfishSkill, int searchDepth) {
        this.fairyStockfishSkill = fairyStockfishSkill;
        this.searchDepth = searchDepth;
    }
}
