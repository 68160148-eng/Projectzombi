import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public abstract class EntityBase {
    protected Vec2 position;
    protected Vec2 size;
    protected Vec2 velocity;
    protected boolean active = true;

    protected EntityBase(Vec2 position, Vec2 size) {
        this.position = position;
        this.size = size;
        this.velocity = new Vec2();
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D.Double(position.x, position.y, size.x, size.y);
    }

    public boolean collidesWith(EntityBase other) {
        return active && other.active && getBounds().intersects(other.getBounds());
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    public Vec2 getPosition() {
        return position;
    }

    public Vec2 getSize() {
        return size;
    }

    public abstract void update(GameMain game, double deltaTime);

    public abstract void draw(Graphics2D g2);
}
