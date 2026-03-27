import java.awt.Color;
import java.awt.Graphics2D;

public class Bomb extends Obstacle {
    private final double groundY;

    public Bomb(double x, double groundY) {
        super(new Vec2(x, groundY - 30), new Vec2(30, 30), new Color(55, 71, 79), "Bomb", 2);
        this.groundY = groundY;
        velocity.y = -360;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        position.x -= game.getWorldSpeed() * deltaTime;
        velocity.y += 720 * deltaTime;
        position.y += velocity.y * deltaTime;

        double floorY = groundY - size.y;
        if (position.y >= floorY) {
            position.y = floorY;
            velocity.y = -300;
        }

        if (position.x + size.x < -50) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(color);
        g2.fillOval((int) position.x, (int) position.y, (int) size.x, (int) size.y);
        g2.setColor(new Color(255, 87, 34));
        g2.drawLine((int) position.x + 15, (int) position.y + 2, (int) position.x + 24, (int) position.y - 12);
        g2.setColor(new Color(255, 152, 0));
        g2.fillOval((int) position.x + 20, (int) position.y - 16, 8, 8);
        drawLabel(g2);
    }
}
