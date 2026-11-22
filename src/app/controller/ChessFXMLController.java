package app.controller;

import app.view.BoardPanel;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.transform.Scale;

public class ChessFXMLController {
    @FXML
    private Group boardContainer;

    @FXML
    private Button newGameButton;
    @FXML
    private Button undoButton;
    @FXML
    private Button offerDrawButton;
    @FXML
    private Button resignButton;
    @FXML
    private Button saveButton;
    @FXML
    private Button backToMenuButton;

    /**
     * 将棋盘面板放入 FXML 的棋盘容器，并以棋盘中心为轴放大 1.1 倍。
     *
     * @param boardPanel 要装入的棋盘面板
     */
    public void setupBoardPanel(BoardPanel boardPanel) {
        boardPanel.autosize();
        boardContainer.getChildren().setAll(boardPanel);
        double pivotX = boardPanel.getPrefWidth() / 2;
        double pivotY = boardPanel.getPrefHeight() / 2;
        boardContainer.getTransforms().setAll(new Scale(1.1, 1.1, pivotX, pivotY));
    }

    @FXML
    private void newGame() {
    }

    @FXML
    private void undo() {
    }

    @FXML
    private void offerDraw() {
    }

    @FXML
    private void resign() {
    }

    @FXML
    private void save() {
    }

    @FXML
    private void backToMenu() {
    }
}
