import type {
  EffortLevel,
  ModelOption,
} from "@/components/ai/model-picker-effort";

export type ModeId = "pvp" | "pve" | "replay";

export const ENGINE_MODELS = [
  {
    id: "pikafish",
    name: "Pikafish - 皮卡鱼",
    note: "official-pikafish/Pikafish",
  },
  {
    id: "fairy-stockfish",
    name: "Fairy-Stockfish",
    note: "fairy-stockfish/Fairy-Stockfish",
  },
] as const satisfies readonly ModelOption[];

export type EngineId = (typeof ENGINE_MODELS)[number]["id"];

export type EngineSettings = {
  model: EngineId;
  effort: EffortLevel;
  fast: boolean;
};

export type GameOptions =
  | { mode: "pvp" }
  | { mode: "replay" }
  | ({ mode: "pve" } & EngineSettings);

export function buildGameOptions(
  mode: ModeId,
  engine: EngineSettings,
): GameOptions {
  if (mode === "pve") {
    return {
      mode: "pve",
      model: engine.model,
      effort: engine.effort,
      fast: engine.fast,
    };
  }
  return { mode };
}

type JsonBridge = {
  read(): string;
  write(payload: string): void;
};

declare global {
  interface Window {
    jsonBridge?: JsonBridge;
  }
}

const FALLBACK_KEY = "chess-mode-select:database";

function getBridge(): JsonBridge {
  return (
    window.jsonBridge ?? {
      read: () => window.localStorage.getItem(FALLBACK_KEY) ?? "{}",
      write: (payload) => window.localStorage.setItem(FALLBACK_KEY, payload),
    }
  );
}

export type WriteResult = { ok: true } | { ok: false; error: string };

export function writeGameOptions(gameOptions: GameOptions): WriteResult {
  try {
    const bridge = getBridge();
    const text = bridge.read();
    const parsed: unknown = text.trim() ? JSON.parse(text) : {};
    if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
      throw new TypeError("JSON 数据库的根节点必须是对象");
    }

    const db = parsed as Record<string, unknown>;
    db.gameOptions = gameOptions;
    bridge.write(JSON.stringify(db));
    return { ok: true };
  } catch (error) {
    return {
      ok: false,
      error: error instanceof Error ? error.message : String(error),
    };
  }
}
