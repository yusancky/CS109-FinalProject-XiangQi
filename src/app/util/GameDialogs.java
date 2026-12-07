package app.util;

import javax.swing.JFrame;
import javax.swing.JLabel;

import app.model.Board.GameEndReason;

public class GameDialogs {
    public static void finishingAlert(boolean isRedTurn,GameEndReason reason) {
        String message="";
        switch (reason) {
            case CHECKMATE->
                message = isRedTurn ? "将军！红方获胜。" : "将军！黑方获胜。";
            case STALEMATE->
                message = "双方和棋！游戏结束。";
            case RESIGN->
                message = isRedTurn ? "您已认输！黑方获胜。" : "对方认输！红方获胜。";
            case TIMEOUT->
                message = isRedTurn ? "红方超时！黑方获胜。" : "黑方超时！红方获胜。";
            default->
                message = "和棋！游戏结束。";
        }
        JFrame frame = new JFrame();
        JLabel label = new JLabel(message, JLabel.CENTER);
        frame.getContentPane().add(label);
        frame.setSize(300, 200);
        frame.setLocationRelativeTo(null); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
