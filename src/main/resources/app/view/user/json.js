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
function getJsonBridge() {
  if (!window.jsonBridge) {
    throw new Error("JSON bridge is not available");
  }
  return window.jsonBridge;
}

function requireJsonObject(value) {
  if (value === null || typeof value !== "object" || Array.isArray(value)) {
    throw new TypeError("JSON root must be an object");
  }
  return value;
}

function readJson() {
  const text = getJsonBridge().read();
  return requireJsonObject(JSON.parse(text));
}

function writeJson(data) {
  requireJsonObject(data);
  getJsonBridge().write(JSON.stringify(data));
}
