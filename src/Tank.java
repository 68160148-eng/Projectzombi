import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class Tank extends Obstacle {
    public Tank(double x, double groundY) {
        super(new Vec2(x, groundY - 48), new Vec2(90, 48), new Color(84, 110, 122), "Tank", 99);
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        position.x -= game.getWorldSpeed() * 0.7 * deltaTime;
        if (position.x + size.x < -50) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(69, 90, 100));
        for (int wheelX = (int) position.x + 8; wheelX < position.x + size.x; wheelX += 18) {
            g2.fillOval(wheelX, (int) position.y + (int) size.y - 6, 16, 16);
        }

        g2.setPaint(new GradientPaint((int) position.x, (int) position.y + 6, new Color(118, 145, 156), (int) position.x, (int) position.y + (int) size.y, color.darker()));
        g2.fillRect((int) position.x, (int) position.y + 6, (int) size.x, (int) size.y - 6);

        g2.setColor(new Color(96, 125, 139));
        g2.fillRect((int) position.x + 15, (int) position.y, (int) size.x - 30, 18);

        g2.setColor(new Color(55, 71, 79));
        g2.fillRect((int) position.x + (int) size.x - 18, (int) position.y + 4, 32, 9);
        drawLabel(g2);
    }
}
