import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Obstacle extends EntityBase {
    protected final Color color;
    protected final String label;
    protected final int damage;

    protected Obstacle(Vec2 position, Vec2 size, Color color, String label, int damage) {
        super(position, size);
        this.color = color;
        this.label = label;
        this.damage = damage;
    }

    @Override
    public void update(GameMain game, double deltaTime) {
        position.x -= game.getWorldSpeed() * deltaTime;
        if (position.x + size.x < -50) {
            active = false;
        }
    }

    protected void drawLabel(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.drawString(label, (int) position.x + 6, (int) position.y - 6);
    }

    public int getDamage() {
        return damage;
    }
}
