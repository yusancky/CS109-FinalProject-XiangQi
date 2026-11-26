package app;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class BgmManager {

    private static BgmManager instance;
    private MediaPlayer player;
    private double volume = 0.6;

    private BgmManager() {}

    public static BgmManager getInstance() {
        if (instance == null) {
            instance = new BgmManager();
        }
        return instance;
    }

    /** 播放背景音乐，path 为 classpath 路径，如 "/audio/bgm.mp3" */
    public void play(String path) {
        stop();
        var url = getClass().getResource(path);
        if (url == null) {
            System.out.println("找不到音频资源" + path);
            return;
        }
        Media media = new Media(url.toExternalForm());
        player = new MediaPlayer(media);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setVolume(volume);
        player.setOnError(() -> System.err.println("音频错误: " + player.getError()));
        player.play();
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

    public void setVolume(double v) {
        volume = Math.max(0, Math.min(1, v));
        if (player != null) {
            player.setVolume(volume);
        }
    }
}
