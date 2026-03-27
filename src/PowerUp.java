import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class PowerUp extends EntityBase {
    private final double baseY;
    private double wobble = 0;

    public PowerUp(double x, double groundY) {
        super(new Vec2(x, groundY - 80), new Vec2(26, 26));
        this.baseY = groundY - 80;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        position.x -= game.getWorldSpeed() * 0.8 * deltaTime;
        wobble += 6 * deltaTime;
        position.y = baseY + Math.sin(wobble) * 12;
        if (position.x + size.x < 0) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(255, 214, 0, 60));
        g2.fillOval((int) position.x - 12, (int) position.y - 12, 50, 50);
        g2.setColor(new Color(255, 255, 160, 40));
        g2.fillOval((int) position.x - 4, (int) position.y - 4, 34, 34);
        g2.setPaint(new GradientPaint((int) position.x, (int) position.y, new Color(255, 244, 122), (int) position.x + 26, (int) position.y + 26, new Color(255, 171, 0)));
        g2.fillOval((int) position.x, (int) position.y, (int) size.x, (int) size.y);
        g2.setColor(Color.WHITE);
        g2.drawString("*", (int) position.x + 9, (int) position.y + 18);
    }
}
