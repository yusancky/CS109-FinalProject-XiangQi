package app;

import java.io.IOException;
import java.io.UncheckedIOException;

import app.controller.ChessController;
import app.controller.ChessFXMLController;
import app.model.Board;
import app.view.BoardPanel;
import app.view.LandingFrame;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * 程序入口，展示着陆页。
 */
public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        Runnable startGame = () -> {
            Parent root;
            ChessFXMLController fxmlController;
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/view/chess_frame.fxml"));
                root = loader.load();
                fxmlController = loader.getController();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }

            Board board = new Board();
            BoardPanel panel = new BoardPanel(board);
            fxmlController.setupBoardPanel(panel);
            panel.setOnMouseClicked(new ChessController(board, panel));

            Stage stage = new Stage();
            stage.setTitle("中国象棋");
            stage.setScene(new Scene(root, 1200, 800));
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();
        };
        new LandingFrame(startGame).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
