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
package app.engine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.model.Move;

public final class EnginePlayer {
    private static final long SEARCH_TIMEOUT_SECONDS = 25;

    private final Path executable;
    private final String model;
    private final EngineDifficulty difficulty;

    private Process process;
    private BufferedReader reader;
    private BufferedWriter writer;
    private boolean newGamePending = true;

    private volatile boolean searching;
    private volatile boolean searchCancelled;

    public EnginePlayer(Path executable, String model, EngineDifficulty difficulty) {
        this.executable = executable.toAbsolutePath().normalize();
        this.model = model;
        this.difficulty = difficulty;
    }

    private void send(String command) {
        // 使用 synchronized 避免多线程同时写入
        synchronized (writer) {
            try {
                writer.write(command);
                writer.newLine();
                writer.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private String readLine() {
        try {
            return reader.readLine().trim();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 阻塞直到引擎输出指定行。
     */
    private void await(String expected) {
        while (!readLine().equals(expected)) {}
    }

    public void newGame() {
        newGamePending = true;
    }

    public Move requestMove(List<Integer> encodedMoves) {
        ensureStarted();
        if (newGamePending) {
            send("ucinewgame");
            send("isready");
            await("readyok");
            newGamePending = false;
        }

        String moves = MoveUciConverter.MoveHistoryToUci(encodedMoves, model.equalsIgnoreCase("pikafish") ? 0 : 1);
        send(moves.isEmpty() ? "position startpos" : "position startpos moves " + moves);

        searching = true;
        searchCancelled = false;

        Thread timer = new Thread(
                () -> {
                    try {
                        Thread.sleep(TimeUnit.SECONDS.toMillis(SEARCH_TIMEOUT_SECONDS));
                    } catch (InterruptedException e) {
                        return;
                    }
                    if (searching) {
                        send("stop");
                    }
                },
                "xiangqi-search-timeout");
        timer.setDaemon(true);
        timer.start();

        send("go depth " + difficulty.searchDepth);
        String bestMove;
        while (true) {
            String line = readLine();
            if (line.startsWith("bestmove ")) {
                bestMove = line.split("\\s+")[1];
                break;
            }
        }
        searching = false;

        return !searchCancelled ? MoveUciConverter.UciToMove(bestMove, model.equalsIgnoreCase("pikafish") ? 0 : 1) : null;
    }

    public void cancel() {
        if (searching) {
            searchCancelled = true;
            send("stop");
        }
    }

    public void close() {
        send("quit");
        process.destroy();
    }

    private void ensureStarted() {
        if (process != null && process.isAlive()) {
            return;
        }

        ProcessBuilder builder = new ProcessBuilder(executable.toString());
        builder.directory(executable.getParent().toFile());
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));

        new Thread(() -> {
            try (BufferedReader error = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                while (error.readLine() != null) {}
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        },
                "engine-stderr")
                .start();

        send("uci");
        await("uciok");

        if (model.equalsIgnoreCase("fairy-stockfish")) {
            send("setoption name UCI_Variant value xiangqi");
            send("setoption name Skill Level value " + difficulty.fairyStockfishSkill);
        }

        send("isready");
        await("readyok");
    }
}
