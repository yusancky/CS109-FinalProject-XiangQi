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

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;

/**
 * 背景音乐管理器。
 */
public final class BgmManager {
    public static final String DEFAULT_BGM = "/audio/bgm/ThreeVariationsOfPlumBlossom.wav";

    private static final class Holder {
        private static final BgmManager INSTANCE = new BgmManager();
    }

    private MediaPlayer player;
    private double volume = 0.6;

    public static BgmManager getInstance() {
        return Holder.INSTANCE;
    }

    public boolean isPlaying() {
        return player != null && player.getStatus() == Status.PLAYING;
    }

    public void play() {
        String path = DEFAULT_BGM;
        var url = BgmManager.class.getResource(path);
        stop();
        var p = new MediaPlayer(new Media(url.toExternalForm()));
        p.setCycleCount(MediaPlayer.INDEFINITE);
        p.setVolume(volume);
        p.play();
        player = p;
    }

    public void stop() {
        if (player != null) {
            player.stop();
            player.dispose();
            player = null;
        }
    }

    public void pause() {
        if (player != null) {
            player.pause();
        }
    }

    public void resume() {
        if (player != null) {
            player.play();
        }
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double value) {
        volume = Math.max(0, Math.min(1, value));
        if (player != null) {
            player.setVolume(volume);
        }
    }
}
