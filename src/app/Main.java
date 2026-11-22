package app;

import app.controller.ChessController;
import app.model.Board;
import app.view.BoardPanel;
import app.view.ChessFrame;
import app.view.LandingFrame;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * 程序入口，展示着陆页。
 */
public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        Runnable startGame = () -> {
            Board board = new Board();
            BoardPanel panel = new BoardPanel(board);
            ChessFrame frame = new ChessFrame(panel);
            ChessController controller = new ChessController(board, panel);
            panel.setOnMouseClicked(controller);
            frame.show();
        };
        new LandingFrame(startGame).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
