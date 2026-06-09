package model;

import javafx.beans.property.*;
import javafx.geometry.Point2D;
import java.util.Random;

public class GameModel {
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private final DoubleProperty ballX = new SimpleDoubleProperty(400);
    private final DoubleProperty ballY = new SimpleDoubleProperty(300);
    private final DoubleProperty ballSpeedX = new SimpleDoubleProperty(1.4); // медленно
    private final DoubleProperty ballSpeedY = new SimpleDoubleProperty(1.2); // медленно
    private final ObjectProperty<javafx.scene.paint.Color> ballColor = new SimpleObjectProperty<>(javafx.scene.paint.Color.PINK);

    private final Random random = new Random();

    public IntegerProperty scoreProperty() { return score; }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public DoubleProperty ballXProperty() { return ballX; }
    public DoubleProperty ballYProperty() { return ballY; }
    public DoubleProperty ballSpeedXProperty() { return ballSpeedX; }
    public DoubleProperty ballSpeedYProperty() { return ballSpeedY; }
    public ObjectProperty<javafx.scene.paint.Color> ballColorProperty() { return ballColor; }

    public void hitBall() {
        score.set(score.get() + 1);
        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        ballColor.set(javafx.scene.paint.Color.rgb(r, g, b));
    }

    public void moveBallToRandomPosition(double paneWidth, double paneHeight, double radius) {
        double newX = radius + random.nextDouble() * (paneWidth - 2 * radius);
        double newY = radius + random.nextDouble() * (paneHeight - 2 * radius);
        ballX.set(newX);
        ballY.set(newY);
    }

    public void updateBallPosition(double paneWidth, double paneHeight, double radius) {
        double newX = ballX.get() + ballSpeedX.get();
        double newY = ballY.get() + ballSpeedY.get();

        if (newX - radius <= 0 || newX + radius >= paneWidth) {
            ballSpeedX.set(-ballSpeedX.get());
            newX = newX <= radius ? radius : paneWidth - radius;
        }
        if (newY - radius <= 0 || newY + radius >= paneHeight) {
            ballSpeedY.set(-ballSpeedY.get());
            newY = newY <= radius ? radius : paneHeight - radius;
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    public void fleeFromMouse(double mouseX, double mouseY, double paneWidth, double paneHeight, double radius) {
        double dx = ballX.get() - mouseX;
        double dy = ballY.get() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 100) { // Порог, на котором шарик "чувствует" мышь
            // Направление от мыши к шарику (куда "убегать")
            double angle = Math.atan2(dy, dx);

            // Увеличиваем общую скорость на небольшую величину
            double speedIncrease = 0.03; // Насколько увеличиваем скорость при каждом "кадре", когда мышь рядом

            // Текущая общая скорость
            double currentSpeedX = ballSpeedX.get();
            double currentSpeedY = ballSpeedY.get();

            // Добавляем вектор убегания к текущей скорости
            double newSpeedX = currentSpeedX + Math.cos(angle) * speedIncrease;
            double newSpeedY = currentSpeedY + Math.sin(angle) * speedIncrease;

            // Ограничиваем максимальную скорость, чтобы не ускорялся бесконечно
            double maxSpeed = 4.0;
            double totalSpeed = Math.sqrt(newSpeedX * newSpeedX + newSpeedY * newSpeedY);

            if (totalSpeed > maxSpeed) {
                // Нормализуем вектор скорости и умножаем на макс. скорость
                newSpeedX = (newSpeedX / totalSpeed) * maxSpeed;
                newSpeedY = (newSpeedY / totalSpeed) * maxSpeed;
            }

            // Устанавливаем новую скорость
            ballSpeedX.set(newSpeedX);
            ballSpeedY.set(newSpeedY);
        }
    }
    public void resetGame() {
        score.set(0);
        ballX.set(400);
        ballY.set(300);
        ballSpeedX.set(0.5);
        ballSpeedY.set(0.3);
        ballColor.set(javafx.scene.paint.Color.PINK);
        gameActive.set(true);
    }

    public Point2D getBallPosition() {
        return new Point2D(ballX.get(), ballY.get());
    }
}