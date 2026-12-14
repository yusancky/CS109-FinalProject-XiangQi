# CS109-FinalProject-XiangQi

This project implements a JavaFX XiangQi (Chinese chess) game. It is our Final Project for SUSTech CS109 2026 Fall.

## Build and Run

```bash
./gradlew run
```

Please refer to [engines/README.md](engines/README.md) for information about the game engines.

## Third-Party Libraries

This project uses the following third-party libraries, declared in `build.gradle`:

- [JavaFX](https://openjfx.io/) 27.0.1 — modules `javafx.controls`, `javafx.fxml`, `javafx.media`, `javafx.web` (GPL-2.0 with Classpath Exception)
- [fxsvgimage](https://github.com/hervegirod/fxsvgimage) 1.9.1 — BSD 3-Clause / Apache-2.0
- [JSON-java](https://github.com/stleary/JSON-java) 20260814 — Public Domain

The build also uses the [JavaFX Gradle Plugin](https://github.com/openjfx/javafx-gradle-plugin) 0.1.0 (BSD 3-Clause) and Gradle 9.9.1 (Apache-2.0). Java sources are formatted in CI with [Netflix jfmt](https://github.com/Netflix/jfmt) 0.9.0 (Apache-2.0).

The libraries above are not listed in [NOTICE](NOTICE): that file covers third-party source code and resources included in this repository, sometimes with modifications. The libraries here are resolved by Gradle at build time rather than bundled with the repository, so their licenses are documented in this section instead.

## AI Usage Statement

See [AI_USAGE_STATEMENT.md](AI_USAGE_STATEMENT.md) for how AI assistants were used in this project.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for the full license text. [NOTICE](NOTICE) lists the project's copyright holders and the source, copyright holder, license, and any changes made to each third-party code or resource included in this repository.
