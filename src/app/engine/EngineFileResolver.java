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

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EngineFileResolver {
    public static Path find(String model, Path engineDirectory) {
        String filename = expectedFilename(model, engineDirectory);
        if (filename == null) {
            return null;
        }
        Path candidate = engineDirectory.resolve(filename);
        if (Files.isRegularFile(candidate)) {
            return candidate.toAbsolutePath().normalize();
        }
        return null;
    }

    public static String expectedFilename(String model, Path engineDirectory) {
        if ("fairy-stockfish".equals(model)) {
            try (DirectoryStream<Path> candidates = Files.newDirectoryStream(engineDirectory, "fairy-stockfish*")) {
                for (Path candidate : candidates) {
                    if (Files.isRegularFile(candidate)) {
                        return candidate.getFileName().toString();
                    }
                }
            } catch (Exception ignored) {
                return null;
            }
            return null;
        } else {
            String osName = System.getProperty("os.name", "").toLowerCase();
            String arch = System.getProperty("os.arch", "").toLowerCase();
            boolean x86_64 = arch.equals("amd64") || arch.equals("x86_64") || arch.equals("x64");
            boolean arm64 = arch.equals("aarch64") || arch.equals("arm64");
            if (!x86_64 && !arm64) {
                return null;
            }
            if (osName.contains("mac") || osName.contains("darwin")) {
                return "Pikafish-MacOS-universal";
            }
            if (osName.contains("windows")) {
                return x86_64 ? "Pikafish-Windows-x86-64-universal" : null;
            }
            if (osName.contains("linux")) {
                return x86_64 ? "Pikafish-Linux-x86-64-universal" : null;
            }
            return null;
        }
    }
}
