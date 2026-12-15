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
package app.gui;

import java.util.List;
import java.util.Optional;

import app.Main;
import app.model.Board;
import app.model.Board.GameEndReason;
import app.model.Board.GameResult;
import app.model.GameArchive;
import app.util.Svg;
import app.util.TimerSoundManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ChessFXMLController {
    private Board board;
    private BoardPanel boardPanel;
    private ChessController chessController;
    private boolean isReplay;
    private List<Integer> replayMoves = List.of();
    private int step;
    private GameEndHandler gameEndHandler;

    private static final int MOVE_TIME_SECONDS = 30;
    private int remainingSeconds = MOVE_TIME_SECONDS;
    private Timeline timer;
    private Timeline timerBoxAnimation;
    private boolean timePaused;

    private static final Duration COLLAPSE_ANIMATION_DURATION = Duration.millis(250);
    private static final double TABLE_EXPANDED_MAX_HEIGHT = 500;
    private static final double TIMER_BOX_EXPANDED_HEIGHT = 50;

    @FXML
    private Group boardContainer;

    @FXML
    private ImageView blackPlayerAvatar;

    @FXML
    private ImageView redPlayerAvatar;

    @FXML
    private ImageView timeIcon;

    @FXML
    private ImageView timerDigit1;

    @FXML
    private ImageView timerDigit2;

    @FXML
    private HBox timerBox;

    @FXML
    private TableView<MoveHistoryRow> moveHistoryTable;

    @FXML
    private TableColumn<MoveHistoryRow, Number> moveNumberColumn;

    @FXML
    private TableColumn<MoveHistoryRow, String> moveRedColumn;

    @FXML
    private TableColumn<MoveHistoryRow, String> moveBlackColumn;

    private final ObservableList<MoveHistoryRow> moveHistoryRows = FXCollections.observableArrayList();

    @FXML
    private HBox moveHistoryTableControl;

    @FXML
    private ImageView moveHistoryTableControlLeft;

    @FXML
    private Label moveHistoryTableControlLabel;

    @FXML
    private ImageView moveHistoryTableControlRight;

    private Image arrowUp;

    private Image arrowDown;

    private boolean moveHistoryTableExpanded = true;

    private Timeline tableAnimation;

    private static class MoveHistoryRow {
        public final int moveNumber;
        public final String redMove;
        public final String blackMove;

        private MoveHistoryRow(int moveNumber, String redMove, String blackMove) {
            this.moveNumber = moveNumber;
            this.redMove = redMove;
            this.blackMove = blackMove;
        }
    }

    @FXML
    private Button newGameButton;

    @FXML
    private Button undoButton;

    @FXML
    private Button offerDrawButton;

    @FXML
    private Button resignButton;

    @FXML
    private Button backToMenuButton;

    @FXML
    private Button previousMoveButton;

    @FXML
    private Button nextMoveButton;

    /**
     * 将棋盘面板放入 FXML 的棋盘容器，并以棋盘中心为轴放大 1.1 倍。
     *
     * @param boardPanel      要装入的棋盘面板
     * @param chessController 处理棋盘交互的控制器
     */
    public void setupBoardPanel(BoardPanel boardPanel, ChessController chessController, boolean isReplay,
            List<Integer> moves) {
        this.isReplay = isReplay;
        if (isReplay) {
            this.replayMoves = List.copyOf(moves);
            this.step = 0;
        }
        this.boardPanel = boardPanel;
        this.board = boardPanel.getBoard();
        this.chessController = chessController;
        this.gameEndHandler = new GameEndHandler(board, chessController, !isReplay && !chessController.isPve());
        chessController.setIsReplay(isReplay);
        boardPanel.setOnMouseClicked(this.chessController);
        boardPanel.autosize();
        boardContainer.getChildren().setAll(boardPanel);
        double pivotX = boardPanel.getPrefWidth() / 2;
        double pivotY = boardPanel.getPrefHeight() / 2;
        boardContainer.getTransforms().setAll(new Scale(1.1, 1.1, pivotX, pivotY));

        setupAvatars();
        setupMoveHistoryTable();
        if (!isReplay) {
            setupTimer();
        }
    }

    /**
     * 装入棋盘，启动复盘模式。
     *
     * @param boardPanel      要装入的棋盘面板
     * @param chessController 处理棋盘交互的控制器
     * @param moves           存档中的走法序列
     */
    public void setupReplay(BoardPanel boardPanel, ChessController chessController, List<Integer> moves) {
        setupBoardPanel(boardPanel, chessController, true, moves);

        for (Node node : List.<Node>of(timerBox, newGameButton, undoButton, offerDrawButton, resignButton)) {
            node.setVisible(false);
            node.setManaged(false);
        }
        for (Button button : List.of(previousMoveButton, nextMoveButton)) {
            button.setVisible(true);
            button.setManaged(true);
        }

        updateReplay();
    }

    private void setupAvatars() {
        String redIcon = chessController.isPve() && chessController.isAiRed()
                ? "boss"
                : "character";
        String blackIcon = chessController.isPve() && !chessController.isAiRed()
                ? "boss"
                : "character";
        redPlayerAvatar.setImage(new Svg("/images/icons/avatars-default/" + redIcon + ".svg")
                .toImage(64, "#ED6C00", "#EFDBB3"));
        blackPlayerAvatar.setImage(new Svg("/images/icons/avatars-default/" + blackIcon + ".svg")
                .toImage(64, "#003F43", "#EFDBB3"));
    }

    private void setupMoveHistoryTable() {
        arrowUp = new Svg("/images/icons/ui/arrow-up.svg").toImage(64, "#003F43", "#EFDBB3");
        arrowDown = new Svg("/images/icons/ui/arrow-down.svg").toImage(64, "#003F43", "#EFDBB3");
        moveHistoryTableControlLeft.setImage(arrowUp);
        moveHistoryTableControlLabel.setText("收起棋谱栏");
        moveHistoryTableControlRight.setImage(arrowUp);
        moveHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        moveHistoryTable.setItems(moveHistoryRows);
        moveNumberColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().moveNumber));
        moveRedColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().redMove));
        moveBlackColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().blackMove));
        board.moveHistory.addListener((ListChangeListener<Object>) change -> {
            refreshMoveHistoryTable();
            refreshGameActionButtons();
            if (!isReplay && !chessController.isPve()) {
                GameArchive.saveOngoing(board.getEncodedMoves());
            }
        });
        refreshMoveHistoryTable();
        refreshGameActionButtons();
    }

    private void refreshMoveHistoryTable() {
        moveHistoryRows.clear();
        for (int i = 0; i < board.moveHistory.size(); i += 2) {
            Object redMove = board.moveHistory.get(i);
            Object blackMove = i + 1 < board.moveHistory.size() ? board.moveHistory.get(i + 1) : null;
            moveHistoryRows.add(
                    new MoveHistoryRow(i / 2 + 1, redMove.toString(),
                            blackMove == null ? "" : blackMove.toString()));
        }
    }

    private void refreshGameActionButtons() {
        boolean buttonsDisabled = board.isGameOver() || board.moveHistory.size() < 2 || chessController.isAiTurn();
        undoButton.setDisable(buttonsDisabled);
        offerDrawButton.setDisable(buttonsDisabled);
        resignButton.setDisable(buttonsDisabled);
    }

    private void updateReplay() {
        boardPanel.syncPieces();
        chessController.clearSelection();
        previousMoveButton.setDisable(step == 0 || step == replayMoves.size());
        nextMoveButton.setDisable(step == replayMoves.size());
        refreshGameActionButtons();
        gameEndHandler.onBoardUpdated();
    }

    @FXML
    private void previousMove() {
        board.withdrawMove();
        step--;
        updateReplay();
    }

    @FXML
    private void nextMove() {
        if (!board.restoreMove(replayMoves.get(step))) {
            return;
        }
        step++;
        updateReplay();
    }

    @FXML
    private void toggleMoveHistoryTable() {
        moveHistoryTableExpanded = !moveHistoryTableExpanded;
        boolean show = moveHistoryTableExpanded;
        var arrow = show ? arrowUp : arrowDown;
        moveHistoryTableControlLeft.setImage(arrow);
        moveHistoryTableControlLabel.setText(show ? "收起棋谱栏" : "展开棋谱栏");
        moveHistoryTableControlRight.setImage(arrow);

        if (tableAnimation != null) {
            tableAnimation.stop();
        }
        if (show) {
            moveHistoryTable.setVisible(true);
            moveHistoryTable.setManaged(true);
        }
        tableAnimation = new Timeline(
                new KeyFrame(COLLAPSE_ANIMATION_DURATION,
                        new KeyValue(moveHistoryTable.maxHeightProperty(), show ? TABLE_EXPANDED_MAX_HEIGHT : 0, Interpolator.EASE_BOTH)));
        tableAnimation.setOnFinished(event -> {
            if (!show) {
                moveHistoryTable.setVisible(false);
                moveHistoryTable.setManaged(false);
            }
        });
        tableAnimation.play();
    }

    private void setupTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> refreshTimer()));
        timer.setCycleCount(Timeline.INDEFINITE);
        resetTimer();
    }

    public void resetTimer() {
        if (board.isGameOver()) {
            stopTimer();
        }
        refreshGameActionButtons();
        gameEndHandler.onBoardUpdated();
        if (board.isGameOver()) {
            return;
        }
        TimerSoundManager.getInstance().stop();
        remainingSeconds = MOVE_TIME_SECONDS;
        updateTimerDisplay();
        animateTimerBox(true);
        timer.playFromStart();
    }

    private void refreshTimer() {
        if (board.isGameOver()) {
            stopTimer();
            return;
        }
        if (timePaused) {
            return;
        }
        remainingSeconds--;
        updateTimerDisplay();
        if (remainingSeconds == 4) {
            TimerSoundManager.getInstance().play();
        }
        if (remainingSeconds <= 0) {
            stopTimer();
            boardPanel.syncPieces();
            board.finishGame(!board.isRedTurn, GameEndReason.TIMEOUT);
            chessController.engineCancelGame();
            refreshGameActionButtons();
            gameEndHandler.onBoardUpdated();
        }
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            TimerSoundManager.getInstance().stop();
            animateTimerBox(false);
        }
    }

    private void animateTimerBox(boolean show) {
        if (show && timerBox.isManaged() && timerBox.getMaxHeight() >= TIMER_BOX_EXPANDED_HEIGHT) {
            return;
        }
        if (!show && !timerBox.isManaged()) {
            return;
        }
        if (timerBoxAnimation != null) {
            timerBoxAnimation.stop();
        }
        if (show) {
            timerBox.setVisible(true);
            timerBox.setManaged(true);
        } else {
            timerBox.setVisible(false);
        }
        timerBoxAnimation = new Timeline(new KeyFrame(COLLAPSE_ANIMATION_DURATION,
                new KeyValue(timerBox.maxHeightProperty(), show ? TIMER_BOX_EXPANDED_HEIGHT : 0, Interpolator.EASE_BOTH)));
        timerBoxAnimation.setOnFinished(event -> {
            if (!show) {
                timerBox.setManaged(false);
            }
        });
        timerBoxAnimation.play();
    }

    private void updateTimerDisplay() {
        String color = board.isRedTurn ? BoardPanel.RED_PIECE_COLOR : BoardPanel.BLACK_PIECE_COLOR;
        timeIcon.setImage(new Svg("/images/icons/ui/time.svg").toImage(50, color, "transparent"));
        timerDigit1.setImage(new Svg("/images/icons/digits/digit-" + (remainingSeconds / 10) + ".svg")
                .toImage(50, color, "transparent"));
        timerDigit2.setImage(new Svg("/images/icons/digits/digit-" + (remainingSeconds % 10) + ".svg")
                .toImage(50, color, "transparent"));
    }

    @FXML
    private void newGame() {
        chessController.engineCancelGame();
        chessController.clearSelection();
        while (!board.moveHistory.isEmpty()) {
            board.withdrawMove();
        }
        board.setGameResult(GameResult.ONGOING);
        board.setEndReason(null);
        boardPanel.syncPieces();
        chessController.engineRestartGame();
        resetTimer();
    }

    @FXML
    public void undo() {
        if (!chessController.isPve()) {
            timePaused = true;
            Alert alert = new Alert(AlertType.CONFIRMATION, "您同意悔棋吗?");
            Optional<ButtonType> result = alert.showAndWait();
            timePaused = false;
            if (!(result.isPresent() && result.get() == ButtonType.OK)) {
                return;
            }
        }
        if (board == null || board.isGameOver()) {
            return;
        }
        chessController.engineCancelGame();
        chessController.clearSelection();
        board.withdrawMove();
        board.withdrawMove();
        boardPanel.syncPieces();
        chessController.engineRestartGame();
        resetTimer();
    }

    @FXML
    private void offerDraw() {
        if (!chessController.isPve()) {
            timePaused = true;
            Alert alert = new Alert(AlertType.CONFIRMATION, "您同意和棋吗?");
            Optional<ButtonType> result = alert.showAndWait();
            timePaused = false;
            if (!(result.isPresent() && result.get() == ButtonType.OK)) {
                return;
            }
        }
        if (board == null || board.isGameOver()) {
            return;
        }
        board.finishGame(!board.isRedTurn, GameEndReason.DRAW);
        chessController.engineCancelGame();
        refreshGameActionButtons();
        gameEndHandler.onBoardUpdated();
    }

    @FXML
    private void resign() {
        Alert alert = new Alert(AlertType.CONFIRMATION, "您确定认输吗?");
        Optional<ButtonType> result = alert.showAndWait();
        if (!(result.isPresent() && result.get() == ButtonType.OK)) {
            return;
        }
        if (board == null || board.isGameOver()) {
            return;
        }
        board.resign();
        chessController.engineCancelGame();
        refreshGameActionButtons();
        gameEndHandler.onBoardUpdated();
    }

    @FXML
    private void backToMenu() {
        chessController.engineCancelGame();
        stopTimer();
        Stage currentStage = (Stage) boardPanel.getScene().getWindow();
        currentStage.close();
        Main.showLandingFrame();
    }
}
