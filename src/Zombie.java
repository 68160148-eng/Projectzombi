import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

public class Zombie extends EntityBase {
    private static final double GRAVITY = 1800;
    private static final double BASE_JUMP_SPEED = -780;
    private static final double BOOSTED_JUMP_SPEED = -1020;

    private final boolean leader;
    private final Color bodyColor;
    private boolean onGround = true;
    private double wobble = Math.random() * Math.PI * 2;
    private double targetX;
    private double powerTimer = 0;

    public Zombie(double x, double groundY, boolean leader) {
        super(new Vec2(x, groundY - 38), new Vec2(22, 38));
        this.leader = leader;
        this.targetX = x;
        int hue = 100 + (int) (Math.random() * 50);
        int sat = 60 + (int) (Math.random() * 25);
        int bri = 28 + (int) (Math.random() * 18);
        this.bodyColor = leader ? new Color(124, 252, 0) : Color.getHSBColor(hue / 360f, sat / 100f, bri / 100f);
    }

    public void jump() {
        if (!onGround) {
            return;
        }
        velocity.y = isPowered() ? BOOSTED_JUMP_SPEED : BASE_JUMP_SPEED;
        onGround = false;
    }

    public void activatePower(double seconds) {
        powerTimer = Math.max(powerTimer, seconds);
    }

    public boolean isPowered() {
        return powerTimer > 0;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        wobble += 10 * deltaTime;
        if (powerTimer > 0) {
            powerTimer -= deltaTime;
        }

        velocity.y += GRAVITY * deltaTime;
        position.y += velocity.y * deltaTime;

        double dx = targetX - position.x;
        if (Math.abs(dx) > 2) {
            position.x += dx * 5.0 * deltaTime;
        }

        double floorY = game.getGroundY() - size.y;
        if (position.y >= floorY) {
            position.y = floorY;
            velocity.y = 0;
            onGround = true;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double bob = Math.sin(wobble) * 2;
        double lean = Math.sin(wobble * 0.7) * 5;
        int centerX = (int) (position.x + size.x / 2);
        int centerY = (int) (position.y + size.y / 2 + bob);

        AffineTransform original = g2.getTransform();
        g2.translate(centerX, centerY);
        g2.rotate(Math.toRadians(lean));

        if (isPowered()) {
            g2.setColor(new Color(255, 240, 60, 110));
            g2.fillOval(-22, -28, 44, 52);
        }

        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(-12, (int) (size.y / 2 + 3), 24, 8);

        int legSwing = (int) (Math.sin(wobble * 2) * 6);
        g2.setColor(new Color(46, 125, 50));
        drawLeg(g2, -4, 10, legSwing);
        drawLeg(g2, 4, 10, -legSwing);

        g2.setPaint(new GradientPaint(-8, -10, isPowered() ? new Color(255, 235, 89) : bodyColor.brighter(), 8, 10, isPowered() ? new Color(255, 170, 0) : bodyColor.darker()));
        g2.fillRect(-8, -10, 16, 20);

        g2.setPaint(new GradientPaint(-7, -24, leader ? new Color(202, 255, 95) : new Color(210, 232, 184), 7, -10, leader ? new Color(126, 184, 0) : new Color(141, 176, 114)));
        g2.fillRect(-7, -24, 14, 14);

        g2.setColor(new Color(244, 67, 54));
        g2.fillRect(-5, -22, 4, 4);
        g2.fillRect(1, -22, 4, 4);

        g2.setColor(new Color(255, 255, 255, 90));
        g2.fillRect(-5, -24, 10, 2);

        g2.setColor(new Color(27, 0, 0));
        g2.fillRect(-4, -12, 8, 3);

        g2.setColor(new Color(165, 214, 167));
        g2.fillRect(8, -15, 12, 5);

        if (leader) {
            g2.setColor(isPowered() ? new Color(255, 111, 0) : new Color(255, 214, 0));
            g2.fillRect(-7, -30, 14, 6);
            for (int i = -6; i <= 4; i += 5) {
                g2.fillRect(i, -36, 4, 6);
            }
        }

        g2.setTransform(original);
    }

    private void drawLeg(Graphics2D g2, int offsetX, int offsetY, int angle) {
        AffineTransform original = g2.getTransform();
        g2.translate(offsetX, offsetY);
        g2.rotate(Math.toRadians(angle));
        g2.fillRect(-3, 0, 6, 14);
        g2.setTransform(original);
    }
}
