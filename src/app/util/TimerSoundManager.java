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

/**
 * 倒计时读秒音效，修改自 BgmManager。
 */
public final class TimerSoundManager {
    public static final String COUNTDOWN = "/audio/timer/sil_drcls_dpa.wav";

    private static final class Holder {
        private static final TimerSoundManager INSTANCE = new TimerSoundManager();
    }

    private MediaPlayer player;

    public static TimerSoundManager getInstance() {
        return Holder.INSTANCE;
    }

    public void play() {
        var url = TimerSoundManager.class.getResource(COUNTDOWN);
        stop();
        var p = new MediaPlayer(new Media(url.toExternalForm()));
        p.setCycleCount(MediaPlayer.INDEFINITE);
        p.setVolume(BgmManager.getInstance().getVolume());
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
}
