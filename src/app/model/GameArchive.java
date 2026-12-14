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

import java.util.ArrayList;
import java.util.List;

import app.util.JsonStore;
import org.json.JSONArray;
import org.json.JSONObject;

public final class GameArchive {
    public static List<Integer> loadOngoing() {
        return load("ongoing");
    }

    public static List<Integer> loadArchive() {
        return load("archive");
    }

    public static void saveOngoing(List<Integer> encodedMoves) {
        if (!UserSession.isLoggedIn()) {
            return;
        }
        section("ongoing").put(UserSession.username, new JSONArray(encodedMoves));
        JsonStore.write();
    }

    public static void whenGameFinish(List<Integer> encodedMoves) {
        if (!UserSession.isLoggedIn()) {
            return;
        }
        section("archive").put(UserSession.username, new JSONArray(encodedMoves));
        section("ongoing").remove(UserSession.username);
        JsonStore.write();
    }

    /*
     * 返回存档节点，不存在时创建。
     */
    private static JSONObject section(String key) {
        JSONObject root = JsonStore.data();
        JSONObject value = root.optJSONObject(key);
        if (value == null) {
            value = new JSONObject();
            root.put(key, value);
        }
        return value;
    }

    private static List<Integer> load(String key) {
        if (!UserSession.isLoggedIn()) {
            return List.of();
        }
        JSONObject value = JsonStore.data().optJSONObject(key);
        JSONArray encoded = value == null ? null : value.optJSONArray(UserSession.username);
        List<Integer> moves = new ArrayList<>();
        if (encoded != null) {
            for (int i = 0; i < encoded.length(); i++) {
                moves.add(encoded.optInt(i, 0));
            }
        }
        return moves;
    }
}
