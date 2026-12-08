# chess-mode-select

This is a standalone React + TypeScript + Vite demo page for selecting player-versus-player, player-versus-engine, and replay modes. When player-versus-engine is selected, the engine, reasoning effort, and `fast` mode can be configured.

## Running

```bash
npm ci
npm run dev
npm run build
```

`npm run build` generates `dist/index.html` (using  `vite-plugin-singlefile` to inline CSS and JavaScript into this HTML file).

## Data

After confirming, the page overwrites the `gameOptions` field in the JSON database. The field structure is as follows:

```ts
type GameOptions =
  | { mode: "pvp" }
  | { mode: "replay" }
  | { mode: "pve"; model: string; effort: string; fast: boolean };
```

The page prefers `window.jsonBridge` for reading and writing JSON data. The interface is defined as follows:

```ts
interface JsonBridge {
  read(): string;
  write(payload: string): void;
}
```

If `window.jsonBridge` is unavailable, the page uses `localStorage` with the key `chess-mode-select:database`. This fallback is only for local preview.

The page does not restore the selection from `gameOptions` at startup.

## License

Copyright (c) 2026 yusancky

The source code of this page is licensed under the MIT License. See [LICENSE](LICENSE) for the full license text.

Third-party components, their sources, licenses, and local modifications are documented in [NOTICE.md](NOTICE.md).
