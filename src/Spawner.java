import java.util.Random;

public class Spawner {
    private final Random random;
    private double humanTimer = 0;
    private double obstacleTimer = 0;
    private double powerUpTimer = 0;
    private double humanInterval = 130;
    private double obstacleInterval = 180;
    private final double powerUpInterval = 600;

    public Spawner(Random random) {
        this.random = random;
    }

    public void update(GameMain game, double deltaTime) {
        humanInterval = Math.max(55, 130 - (game.getScore() / 60) * 4);
        obstacleInterval = Math.max(80, 180 - (game.getScore() / 80) * 6);

        humanTimer += 60 * deltaTime;
        obstacleTimer += 60 * deltaTime;
        powerUpTimer += 60 * deltaTime;

        if (humanTimer >= humanInterval) {
            game.addHuman(new Human(game.getWidth() + 20, game.getGroundY()));
            humanTimer = 0;
        }

        if (obstacleTimer >= obstacleInterval) {
            game.addObstacle(createObstacle(game));
            obstacleTimer = 0;
        }

        if (powerUpTimer >= powerUpInterval) {
            game.addPowerUp(new PowerUp(game.getWidth() + 20, game.getGroundY()));
            powerUpTimer = 0;
        }
    }

    private Obstacle createObstacle(GameMain game) {
        double x = game.getWidth() + 120;
        double groundY = game.getGroundY();
        int bound = game.getScore() > 300 ? 5 : 4;
        return switch (random.nextInt(bound)) {
            case 0 -> new Car(x, groundY);
            case 1 -> new Truck(x, groundY);
            case 2 -> new Bomb(x, groundY);
            case 3 -> new Helicopter(x, groundY);
            default -> new Tank(x, groundY);
        };
    }
}
