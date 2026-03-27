import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class Truck extends Obstacle {
    public Truck(double x, double groundY) {
        super(new Vec2(x, groundY - 52), new Vec2(110, 52), new Color(239, 108, 0), "Truck", 2);
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(33, 33, 33));
        g2.fillOval((int) position.x + 3, (int) position.y + (int) size.y - 11, 22, 22);
        g2.fillOval((int) position.x + (int) size.x - 25, (int) position.y + (int) size.y - 11, 22, 22);

        g2.setPaint(new GradientPaint((int) position.x, (int) position.y, new Color(255, 170, 94), (int) position.x, (int) position.y + (int) size.y, color.darker()));
        g2.fillRect((int) position.x, (int) position.y, (int) size.x, (int) size.y);

        g2.setPaint(new GradientPaint((int) position.x, (int) position.y - 22, new Color(255, 196, 128), (int) position.x, (int) position.y, new Color(230, 81, 0)));
        g2.fillRect((int) position.x + 10, (int) position.y - 22, (int) size.x - 20, 22);

        g2.setColor(new Color(150, 230, 255, 120));
        g2.fillRect((int) position.x + 15, (int) position.y - 18, (int) size.x - 30, 15);

        g2.setColor(new Color(255, 253, 231));
        g2.fillRect((int) position.x + (int) size.x - 7, (int) position.y + (int) size.y / 2 - 6, 7, 10);
        drawLabel(g2);
    }
}
