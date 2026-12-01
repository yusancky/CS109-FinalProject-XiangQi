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
