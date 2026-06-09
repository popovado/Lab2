package controller;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.control.Label;
import javafx.util.Duration;
import model.GameModel;

import java.util.Timer;
import java.util.TimerTask;

public class GameController {

    @FXML private Pane gamePane;
    @FXML private Circle ball;
    @FXML private Label scoreLabel;
    @FXML private Label statusLabel;

    private GameModel gameModel;
    private Timer gameTimer;

    @FXML
    private void resetGame() {
        gameModel.resetGame();
    }

    public void initialize() {
        gameModel = new GameModel();

        // Привязки UI к модели
        scoreLabel.textProperty().bind(
                javafx.beans.binding.Bindings.concat("Счет: ", gameModel.scoreProperty())
        );
        statusLabel.textProperty().bind(
                javafx.beans.binding.Bindings.when(gameModel.gameActiveProperty())
                        .then("Игра активна")
                        .otherwise("Пауза")
        );

        // Привязка координат и цвета шарика
        ball.centerXProperty().bind(gameModel.ballXProperty());
        ball.centerYProperty().bind(gameModel.ballYProperty());
        ball.fillProperty().bind(gameModel.ballColorProperty());

        // Инициализация позиции
        gameModel.moveBallToRandomPosition(gamePane.getWidth(), gamePane.getHeight(), ball.getRadius());

        // Обработчик клика **только по шарику** — попадание
        ball.setOnMouseClicked(this::handleBallClick);

        // Обработчик **двойного клика** — **только по панели**, для паузы
        gamePane.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                togglePause();
            }
        });

        // Обработчик движения мыши — убегание
        gamePane.setOnMouseMoved(event -> {
            if (gameModel.gameActiveProperty().get()) {
                gameModel.fleeFromMouse(
                        event.getX(),
                        event.getY(),
                        gamePane.getWidth(),
                        gamePane.getHeight(),
                        ball.getRadius()
                );
            }
        });

        // При изменении размера окна — переставляем шарик
        gamePane.widthProperty().addListener((obs, old, newVal) -> {
            if (gameModel.gameActiveProperty().get()) {
                gameModel.moveBallToRandomPosition(newVal.doubleValue(), gamePane.getHeight(), ball.getRadius());
            }
        });
        gamePane.heightProperty().addListener((obs, old, newVal) -> {
            if (gameModel.gameActiveProperty().get()) {
                gameModel.moveBallToRandomPosition(gamePane.getWidth(), newVal.doubleValue(), ball.getRadius());
            }
        });

        // Запуск таймера: обновление каждые 16 мс (~60 FPS)
        gameTimer = new Timer("GameTimer", true);
        gameTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    if (gameModel.gameActiveProperty().get()) {
                        gameModel.updateBallPosition(
                                gamePane.getWidth(),
                                gamePane.getHeight(),
                                ball.getRadius()
                        );
                    }
                });
            }
        }, 0, 16);
    }

    @FXML
    private void handleBallClick(MouseEvent event) {
        if (!gameModel.gameActiveProperty().get()) return;

        double mouseX = event.getX();
        double mouseY = event.getY();

        // Проверяем попадание по текущему визуальному положению Circle
        double ballX = ball.getCenterX();
        double ballY = ball.getCenterY();
        double radius = ball.getRadius();

        double dx = mouseX - ballX;
        double dy = mouseY - ballY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= radius) {
            gameModel.hitBall(); // +1 очко + случайный цвет
            gameModel.moveBallToRandomPosition(gamePane.getWidth(), gamePane.getHeight(), radius);

            // Анимация при попадании
            animateHit();
        }
    }

    private void animateHit() {
        ScaleTransition scale = new ScaleTransition(Duration.millis(100), ball);
        scale.setFromX(1.0);
        scale.setToX(1.2);
        scale.setFromY(1.0);
        scale.setToY(1.2);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);
        scale.play();

        // Временно убираем тень
        DropShadow shadow = (DropShadow) ball.getEffect();
        ball.setEffect(null);
        Platform.runLater(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            Platform.runLater(() -> ball.setEffect(shadow));
        });
    }

    private void togglePause() {
        gameModel.gameActiveProperty().set(!gameModel.gameActiveProperty().get());
    }
}