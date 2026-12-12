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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import org.json.JSONObject;

/**
 * 把存档文件当成一个 JSONObject 读写，结构由调用方自己组织。
 */
public final class JsonStore {
    private static final Path FILE = applicationDataFile();
    private static final List<Consumer<JSONObject>> SAVE_LISTENERS = new ArrayList<>();
    private static JSONObject data;

    private JsonStore() {}

    /**
     * 返回一个保存成功后调用的监听器入口。
     */
    public static void onSave(Consumer<JSONObject> listener) {
        SAVE_LISTENERS.add(listener);
    }

    /**
     * 返回整个存档的根对象。
     */
    public static JSONObject data() {
        if (data == null) {
            data = Files.exists(FILE) ? read() : new JSONObject();
        }
        return data;
    }

    public static void write() {
        try {
            Files.createDirectories(FILE.getParent());
            Path tmp = Files.createTempFile(FILE.getParent(), "data-", ".tmp");
            Files.writeString(tmp, data().toString(2),
                    StandardCharsets.UTF_8);
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unable to write " + FILE, e);
        }
    }

    private static void notifyListeners() {
        for (Consumer<JSONObject> listener : SAVE_LISTENERS) {
            listener.accept(data());
        }
    }

    public static void save() {
        write();
        notifyListeners();
    }

    private static Path applicationDataFile() {
        Path home = Path.of(System.getProperty("user.home"));
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Path dir;
        if (os.startsWith("mac")) {
            dir = home.resolve("Library").resolve("Application Support");
        } else if (os.startsWith("windows")) {
            String appData = System.getenv("APPDATA");
            dir = appData == null || appData.isBlank()
                    ? home.resolve("AppData").resolve("Roaming")
                    : Path.of(appData);
        } else {
            String xdg = System.getenv("XDG_CONFIG_HOME");
            dir = xdg == null || xdg.isBlank() || !Path.of(xdg).isAbsolute()
                    ? home.resolve(".config")
                    : Path.of(xdg);
        }
        return dir.resolve("CS109-FinalProject-XiangQi").resolve("application-data.json");
    }

    /**
     * 从文件解析根对象。
     */
    private static JSONObject read() {
        try {
            String text = Files.readString(FILE, StandardCharsets.UTF_8);
            return text.isBlank() ? new JSONObject() : new JSONObject(text);
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unable to read " + FILE, e);
        }
    }
}
