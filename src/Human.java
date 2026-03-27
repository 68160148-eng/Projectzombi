import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.Random;

public class Human extends EntityBase {
    private static final Random RANDOM = new Random();
    private static final Color[] BODY_COLORS = {
            new Color(21, 101, 192),
            new Color(173, 20, 87),
            new Color(245, 127, 23),
            new Color(106, 27, 154),
            new Color(0, 105, 92)
    };

    private final Color bodyColor;
    private final boolean hat;
    private boolean eaten = false;
    private boolean fleeing = false;
    private double wobble = 0;

    public Human(double x, double groundY) {
        super(new Vec2(x, groundY - 36), new Vec2(18, 36));
        bodyColor = BODY_COLORS[RANDOM.nextInt(BODY_COLORS.length)];
        hat = RANDOM.nextInt(5) == 0;
    }

    public boolean isEaten() {
        return eaten;
    }

    public void getEaten() {
        eaten = true;
        active = false;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        wobble += 12 * deltaTime;
        if (position.x - game.getLeadZombieX() < 220) {
            fleeing = true;
        }
        double runSpeed = fleeing ? game.getWorldSpeed() * 0.5 : game.getWorldSpeed();
        position.x -= runSpeed * deltaTime;
        if (position.x + size.x < -30) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double bob = Math.sin(wobble) * 2;
        int centerX = (int) (position.x + 9);
        int centerY = (int) (position.y + 18 + bob);

        AffineTransform original = g2.getTransform();
        g2.translate(centerX, centerY);

        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(-9, 16, 18, 6);

        int legSwing = (int) (Math.sin(wobble * 2.5) * 9);
        g2.setColor(new Color(78, 52, 46));
        drawLeg(g2, -3, 10, legSwing);
        drawLeg(g2, 3, 10, -legSwing);

        g2.setPaint(new GradientPaint(-7, -8, bodyColor.brighter(), 7, 10, bodyColor.darker()));
        g2.fillRect(-7, -8, 14, 18);

        g2.setPaint(new GradientPaint(-6, -20, new Color(255, 219, 172), 6, -8, new Color(214, 171, 120)));
        g2.fillRect(-6, -20, 12, 12);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillRect(-4, -20, 8, 2);

        if (hat) {
            g2.setColor(new Color(249, 168, 37));
            g2.fillRect(-7, -24, 14, 5);
            g2.fillRect(-5, -30, 10, 6);
        }

        g2.setTransform(original);
    }

    private void drawLeg(Graphics2D g2, int offsetX, int offsetY, int angle) {
        AffineTransform original = g2.getTransform();
        g2.translate(offsetX, offsetY);
        g2.rotate(Math.toRadians(angle));
        g2.fillRect(-3, 0, 6, 12);
        g2.setTransform(original);
    }
}
