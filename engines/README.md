# External chess engines

This project already supports interaction with XiangQi engines, such as Fairy-Stockfish and Pikafish.

## Installation

Engine binaries are not included in this project. Download the build for your platform and place it in this directory.

> [!TIP]
> If your Pikafish binary distributes its NNUE network as a separate file, also place that network file in this directory.

The resolver currently recognizes these filenames:

|     Engine      |       Platform        |           Exact filename            |
| :-------------: | :-------------------: | :---------------------------------: |
| Fairy-Stockfish | _supported platforms_ |         `fairy-stockfish*`          |
|    Pikafish     |    Windows x86-64     | `Pikafish-Windows-x86-64-universal` |
|    Pikafish     |         macOS         |     `Pikafish-MacOS-universal`      |
|    Pikafish     |     Linux x86-64      |  `Pikafish-Linux-x86-64-universal`  |

> [!TIP]
> On macOS/Linux, downloaded executables may need execute permission. From this directory, run `chmod +x engines/<filename>` (replace the filename with the one you downloaded).

## Legal notice

This project does not include or distribute the binaries, source code, or neural-network files of Fairy-Stockfish, Pikafish, or any third-party chess engine. The project's integration support for the foregoing engines consists solely of protocol-level interaction adaptation and does not constitute redistribution of any engine, nor does it imply any affiliation with, authorization by, or endorsement from the respective rights holders.

Advanced features such as human-versus-engine gameplay require the user to independently obtain and configure an external engine. This project currently provides adaptation for only a subset of chess engines; users may alternatively select other engines that meet the applicable protocol-adaptation requirements, and/or modify the Java source code to adapt other models.

When obtaining, using, or distributing any engine or model, users shall independently comply with all applicable restrictions of such engine or model, including, without limitation, usage constraints, copyright constraints, and game-rule constraints. Any liability arising from a user's violation of the foregoing shall be borne by the user.
