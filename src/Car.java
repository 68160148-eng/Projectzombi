import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class Car extends Obstacle {
    public Car(double x, double groundY) {
        super(new Vec2(x, groundY - 40), new Vec2(80, 40), new Color(229, 57, 53), "Car", 1);
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(33, 33, 33));
        g2.fillOval((int) position.x + 4, (int) position.y + (int) size.y - 10, 20, 20);
        g2.fillOval((int) position.x + (int) size.x - 24, (int) position.y + (int) size.y - 10, 20, 20);

        g2.setPaint(new GradientPaint((int) position.x, (int) position.y, new Color(255, 116, 110), (int) position.x, (int) position.y + (int) size.y, color.darker()));
        g2.fillRect((int) position.x, (int) position.y, (int) size.x, (int) size.y);

        g2.setPaint(new GradientPaint((int) position.x + 16, (int) position.y - 20, new Color(255, 150, 145), (int) position.x + 16, (int) position.y, new Color(183, 28, 28)));
        g2.fillRect((int) position.x + 16, (int) position.y - 20, (int) size.x - 32, 20);

        g2.setColor(new Color(150, 230, 255, 120));
        g2.fillRect((int) position.x + 20, (int) position.y - 17, (int) size.x - 40, 14);

        g2.setColor(new Color(255, 253, 231));
        g2.fillRect((int) position.x + (int) size.x - 7, (int) position.y + (int) size.y / 2 - 5, 7, 8);
        drawLabel(g2);
    }
}
