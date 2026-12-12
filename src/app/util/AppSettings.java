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
package app.util;

import app.model.UserSession;
import org.json.JSONObject;

/**
 * 读写入口为 settings。
 */
public final class AppSettings {
    public static final double DEFAULT_VOLUME = 0.6;
    public static final boolean DEFAULT_USE_QWQ_SKIN = false;

    /** 启动 WebView 前，确保 JSON 存在 settings 节点。 */
    public static void ensureExists() {
        JSONObject root = JsonStore.data();
        JSONObject settings = root.optJSONObject("settings");
        if (settings == null) {
            settings = new JSONObject();
            root.put("settings", settings);
        }
        Object storedVolume = settings.opt("volume");
        if (!(storedVolume instanceof Number)) {
            settings.put("volume", DEFAULT_VOLUME);
        }
        if (!(settings.opt("useQwqSkin") instanceof Boolean)) {
            settings.put("useQwqSkin", DEFAULT_USE_QWQ_SKIN);
        }
        JsonStore.write();
    }

    /** 当前音量。 */
    public static double getVolume() {
        if (!UserSession.isLoggedIn()) {
            return DEFAULT_VOLUME;
        }
        JSONObject settings = JsonStore.data().optJSONObject("settings");
        Object volume = settings == null ? null : settings.opt("volume");
        if (volume instanceof Number) {
            double value = ((Number) volume).doubleValue();
            return value;
        }
        return DEFAULT_VOLUME;
    }

    /** 将当前音量应用到正在运行的应用。 */
    public static void applyVolume() {
        BgmManager.getInstance().setVolume(getVolume());
    }

    /** 是否使用 Q 版棋子皮肤。 */
    public static boolean getUseQwqSkin() {
        if (!UserSession.isLoggedIn()) {
            return DEFAULT_USE_QWQ_SKIN;
        }
        JSONObject settings = JsonStore.data().optJSONObject("settings");
        Object value = settings == null ? null : settings.opt("useQwqSkin");
        return value instanceof Boolean && (Boolean) value;
    }
}
