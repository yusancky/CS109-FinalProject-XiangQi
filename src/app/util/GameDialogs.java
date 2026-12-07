package app.util;

import app.model.Board.GameEndReason;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;

public class GameDialogs {
    public static void finishingAlert(boolean isRedTurn, GameEndReason reason) {
        String message = "";
        switch (reason) {
            case CHECKMATE -> message = isRedTurn ? "将军！红方获胜。" : "将军！黑方获胜。";
            case STALEMATE -> message = "双方和棋！游戏结束。";
            case RESIGN -> message = isRedTurn ? "您已认输！黑方获胜。" : "对方认输！红方获胜。";
            case TIMEOUT -> message = isRedTurn ? "红方超时！黑方获胜。" : "黑方超时！红方获胜。";
            default -> message = "和棋！游戏结束。";
        }
        Alert alert = new Alert(AlertType.NONE);
        alert.getDialogPane().setHeader(null);
        alert.getDialogPane().setContentText(message);
        alert.setTitle("游戏结束");
        ButtonType okButton = new ButtonType("确定", ButtonData.OK_DONE);
        alert.getDialogPane()
             .getButtonTypes()
             .setAll(okButton);
        alert.showAndWait();
    }
}
