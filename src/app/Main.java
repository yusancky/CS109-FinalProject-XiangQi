package app;

import javax.swing.SwingUtilities;

import app.controller.ChessController;
import app.model.Board;
import app.view.BoardPanel;
import app.view.ChessFrame;
import app.view.LandingFrame;

/**
 * 程序入口，展示着陆页。
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Runnable startGame = () -> {
                Board board = new Board();
                ChessFrame frame = new ChessFrame(board);
                BoardPanel panel = frame.getBoardPanel();
                ChessController controller = new ChessController(board, panel);
                panel.addMouseListener(controller);
                frame.setVisible(true);
            };
            LandingFrame landing = new LandingFrame(startGame);
            landing.setVisible(true);
        });
    }
}