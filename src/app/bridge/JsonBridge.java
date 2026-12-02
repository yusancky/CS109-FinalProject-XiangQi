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
package app.bridge;

import java.io.IOException;
import java.util.List;

import app.util.JsonStore;
import org.json.JSONObject;

/**
 * 向 WebView 的 JavaScript 提供应用数据读写 API。
 */
public final class JsonBridge {
    public String read() {
        return JsonStore.data().toString();
    }

    public void write(String json) throws IOException {
        JSONObject source = new JSONObject(json);
        JSONObject target = JsonStore.data();
        JSONObject previous = new JSONObject(target.toString());
        try {
            replace(target, source);
            JsonStore.save();
        } catch (IOException | RuntimeException e) {
            replace(target, previous);
            throw e;
        }
    }

    /**
     * 使用源对象的内容替换目标对象。
     *
     * @param target 要被替换内容的目标 JSON 对象
     * @param source 提供新内容的源 JSON 对象
     */
    private static void replace(JSONObject target, JSONObject source) {
        for (String key : List.copyOf(target.keySet())) {
            target.remove(key);
        }
        for (String key : source.keySet()) {
            target.put(key, source.get(key));
        }
    }
}
