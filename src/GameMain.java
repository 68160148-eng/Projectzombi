import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameMain extends JPanel implements ActionListener, KeyListener {
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 720;
    private static final double DELTA_TIME = 1.0 / 60.0;

    private final Random random = new Random();
    private final Timer timer = new Timer(16, this);
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Human> humans = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();

    private Background background;
    private Spawner spawner;
    private HUD hud;

    private final double groundY = 600;
    private double worldSpeed = 240;
    private int score = 0;
    private int humansEaten = 0;
    private int difficultyLevel = 1;
    private int lives = 3;
    private int peakHorde = 1;
    private int frameCounter = 0;
    private int flashFrames = 0;
    private boolean gameOver = false;

    public GameMain() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        setBackground(Color.BLACK);
        addKeyListener(this);
        restart();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
        timer.start();
    }

    public void restart() {
        zombies.clear();
        humans.clear();
        obstacles.clear();
        powerUps.clear();
        particles.clear();
        background = new Background(random, WIDTH, HEIGHT, groundY);
        spawner = new Spawner(random);
        hud = new HUD();
        zombies.add(new Zombie(120, groundY, true));
        worldSpeed = 240;
        score = 0;
        humansEaten = 0;
        difficultyLevel = 1;
        lives = 3;
        peakHorde = 1;
        frameCounter = 0;
        flashFrames = 0;
        gameOver = false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    private void updateGame() {
        if (gameOver) {
            return;
        }

        frameCounter++;
        if (frameCounter % 8 == 0) {
            score++;
        }
        difficultyLevel = 1 + score / 200;
        worldSpeed = 240 + (difficultyLevel - 1) * 36;

        background.update(DELTA_TIME, worldSpeed, getViewportWidth());
        spawner.update(this, DELTA_TIME);

        updateEntities(zombies);
        updateEntities(humans);
        updateEntities(obstacles);
        updateEntities(powerUps);
        updateEntities(particles);

        updateZombieTrail();
        handleCollisions();
        cleanupInactive();
        peakHorde = Math.max(peakHorde, zombies.size());

        if (flashFrames > 0) {
            flashFrames--;
        }
    }

    private <T extends EntityBase> void updateEntities(List<T> entities) {
        for (T entity : entities) {
            entity.update(this, DELTA_TIME);
        }
    }

    private void updateZombieTrail() {
        for (int i = 0; i < zombies.size(); i++) {
            zombies.get(i).setTargetX(120 - i * 26);
        }
    }

    private void handleCollisions() {
        for (int hi = humans.size() - 1; hi >= 0; hi--) {
            Human human = humans.get(hi);
            for (Zombie zombie : zombies) {
                if (human.isActive() && zombie.collidesWith(human)) {
                    human.getEaten();
                    humansEaten++;
                    score += 10 * zombies.size();
                    spawnBurst(human.getPosition().x + 9, human.getPosition().y + 10, new Color(76, 175, 80), 14);
                    addHordeFromHuman();
                    break;
                }
            }
        }

        for (PowerUp powerUp : powerUps) {
            for (Zombie zombie : zombies) {
                if (powerUp.isActive() && zombie.collidesWith(powerUp)) {
                    powerUp.deactivate();
                    for (Zombie member : zombies) {
                        member.activatePower(5.0);
                    }
                    score += 50;
                    spawnBurst(powerUp.getPosition().x + 13, powerUp.getPosition().y + 13, new Color(255, 214, 0), 20);
                    break;
                }
            }
        }

        for (int oi = obstacles.size() - 1; oi >= 0; oi--) {
            Obstacle obstacle = obstacles.get(oi);
            for (int zi = zombies.size() - 1; zi >= 0; zi--) {
                Zombie zombie = zombies.get(zi);
                if (obstacle.isActive() && zombie.collidesWith(obstacle)) {
                    obstacle.deactivate();
                    spawnBurst(zombie.getPosition().x + 11, zombie.getPosition().y + 10, new Color(244, 67, 54), 14);
                    int damage = obstacle.getDamage() == 99 ? zombies.size() : obstacle.getDamage();
                    removeZombies(Math.min(damage, zombies.size()));
                    flashFrames = 25;
                    if (zombies.isEmpty()) {
                        lives--;
                        if (lives <= 0) {
                            gameOver = true;
                            return;
                        }
                        zombies.add(new Zombie(120, groundY, true));
                    }
                    break;
                }
            }
        }
    }

    private void addHordeFromHuman() {
        Zombie tail = zombies.get(zombies.size() - 1);
        zombies.add(new Zombie(tail.getPosition().x - 28 - random.nextDouble() * 8, groundY, false));
        if (zombies.size() > 3) {
            zombies.add(new Zombie(tail.getPosition().x - 54 - random.nextDouble() * 8, groundY, false));
        }
    }

    private void removeZombies(int count) {
        for (int i = 0; i < count && !zombies.isEmpty(); i++) {
            zombies.remove(zombies.size() - 1);
        }
    }

    private void cleanupInactive() {
        humans.removeIf(entity -> !entity.isActive());
        obstacles.removeIf(entity -> !entity.isActive());
        powerUps.removeIf(entity -> !entity.isActive());
        particles.removeIf(entity -> !entity.isActive());
    }

    private void spawnBurst(double x, double y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 60 + random.nextDouble() * 260;
            particles.add(new Particle(
                    new Vec2(x, y),
                    new Vec2(Math.cos(angle) * speed, Math.sin(angle) * speed - 80),
                    4 + random.nextDouble() * 6,
                    0.45 + random.nextDouble() * 0.45,
                    color
            ));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        background.draw(g2, getViewportWidth(), getViewportHeight(), groundY);

        for (PowerUp powerUp : powerUps) {
            powerUp.draw(g2);
        }
        for (Human human : humans) {
            human.draw(g2);
        }
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2);
        }
        for (int i = zombies.size() - 1; i >= 0; i--) {
            zombies.get(i).draw(g2);
        }
        for (Particle particle : particles) {
            particle.draw(g2);
        }

        if (flashFrames > 0) {
            g2.setColor(new Color(255, 0, 0, Math.min(180, flashFrames * 6)));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        drawSceneChrome(g2);
        hud.draw(g2, this);
        g2.dispose();
    }

    private void drawSceneChrome(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 20), 0, 180, new Color(255, 255, 255, 0)));
        g2.fillRect(0, 0, getWidth(), 180);

        RadialGradientPaint vignette = new RadialGradientPaint(
                new java.awt.Point(getWidth() / 2, getHeight() / 2),
                Math.max(getWidth(), getHeight()) / 2f,
                new float[]{0.55f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)}
        );
        g2.setPaint(vignette);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillRoundRect(20, getHeight() - 78, 248, 42, 18, 18);
        g2.setColor(new Color(222, 244, 233));
        g2.drawString("SPACE / UP to jump through the chaos", 34, getHeight() - 52);
    }

    public void addHuman(Human human) {
        humans.add(human);
    }

    public void addObstacle(Obstacle obstacle) {
        obstacles.add(obstacle);
    }

    public void addPowerUp(PowerUp powerUp) {
        powerUps.add(powerUp);
    }

    public double getLeadZombieX() {
        return zombies.isEmpty() ? 120 : zombies.get(0).getPosition().x;
    }

    @Override
    public int getWidth() {
        return super.getWidth() > 0 ? super.getWidth() : WIDTH;
    }

    @Override
    public int getHeight() {
        return super.getHeight() > 0 ? super.getHeight() : HEIGHT;
    }

    public double getGroundY() {
        return groundY;
    }

    public double getWorldSpeed() {
        return worldSpeed;
    }

    public int getScore() {
        return score;
    }

    public int getHumansEaten() {
        return humansEaten;
    }

    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public int getZombieCount() {
        return zombies.size();
    }

    public String getLivesDisplay() {
        return "\u2764".repeat(Math.max(0, lives));
    }

    public int getPeakHorde() {
        return peakHorde;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    private int getViewportWidth() {
        return getWidth();
    }

    private int getViewportHeight() {
        return getHeight();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_UP) {
            if (!gameOver) {
                for (Zombie zombie : zombies) {
                    zombie.jump();
                }
            }
        } else if (keyCode == KeyEvent.VK_R && gameOver) {
            restart();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}
