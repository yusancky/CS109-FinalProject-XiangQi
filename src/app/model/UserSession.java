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

import java.io.IOException;

import app.util.JsonStore;
import org.json.JSONObject;

/**
 * 在应用数据中保存当前用户名。
 */
public final class UserSession {
    public static String username = loadUsername();
    public static boolean guestSession;

    private UserSession() {}

    /**
     * 保存当前用户名并结束访客会话。
     *
     * @param value 用户名，{@code null} 表示清除
     */
    public static void setUsername(String value) {
        try {
            JSONObject root = JsonStore.data();
            JSONObject currentUser = root.optJSONObject("currentUser");
            if (currentUser == null) {
                currentUser = new JSONObject();
                root.put("currentUser", currentUser);
            }
            currentUser.put("username", value == null ? "" : value);
            JsonStore.save();
            username = value;
            guestSession = false;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save username", e);
        }
    }

    /**
     * 从应用数据读取用户名，空白或未保存时返回 {@code null}。
     */
    private static String loadUsername() {
        JSONObject currentUser = JsonStore.data().optJSONObject("currentUser");
        String value = currentUser == null ? "" : currentUser.optString("username", "");
        return value.isBlank() ? null : value;
    }
}
