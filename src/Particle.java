import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

public class Particle extends EntityBase {
    private double life;
    private final double maxLife;
    private final Color color;

    public Particle(Vec2 position, Vec2 velocity, double size, double life, Color color) {
        super(position.copy(), new Vec2(size, size));
        this.velocity = velocity;
        this.life = life;
        this.maxLife = life;
        this.color = color;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        life -= deltaTime;
        if (life <= 0) {
            active = false;
            return;
        }

        velocity.y += 900 * deltaTime;
        position.x += velocity.x * deltaTime;
        position.y += velocity.y * deltaTime;
    }

    @Override
    public void draw(Graphics2D g2) {
        float alpha = (float) Math.max(0.0, life / maxLife);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(color);
        g2.fillOval((int) position.x, (int) position.y, (int) size.x, (int) size.y);
        g2.setComposite(AlphaComposite.SrcOver);
    }
}
