import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class Helicopter extends Obstacle {
    public Helicopter(double x, double groundY) {
        super(new Vec2(x, groundY - 120), new Vec2(70, 30), new Color(120, 144, 156), "Helicopter", 2);
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(200, 200, 200, 120));
        g2.fillRect((int) position.x, (int) position.y + 3, (int) size.x, 3);

        g2.setPaint(new GradientPaint((int) position.x + 10, (int) position.y + 8, new Color(168, 188, 197), (int) position.x + 10, (int) position.y + (int) size.y, color.darker()));
        g2.fillRect((int) position.x + 10, (int) position.y + 8, (int) size.x - 20, (int) size.y - 8);

        g2.setColor(new Color(150, 220, 255, 120));
        g2.fillRect((int) position.x + 14, (int) position.y + 10, 20, 14);

        g2.setColor(new Color(84, 110, 122));
        g2.fillRect((int) position.x + (int) size.x - 5, (int) position.y + 12, 18, 6);
        drawLabel(g2);
    }
}
