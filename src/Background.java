import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Background {
    private final Random random;
    private final List<Cloud> clouds = new ArrayList<>();
    private final List<Building> farBuildings = new ArrayList<>();
    private final List<Building> nearBuildings = new ArrayList<>();
    private final List<Star> stars = new ArrayList<>();
    private final int width;
    private final int height;
    private double moonAngle = 0;

    public Background(Random random, int width, int height, double groundY) {
        this.random = random;
        this.width = width;
        this.height = height;

        for (int i = 0; i < 9; i++) {
            clouds.add(new Cloud(random.nextInt(width), 24 + random.nextInt(130), 120 + random.nextInt(170), 0.25 + random.nextDouble() * 0.45));
        }

        buildLayer(farBuildings, width + 120, 55, 120, 70, 120, 8);
        buildLayer(nearBuildings, width + 120, 90, 190, 85, 150, 12);

        for (int i = 0; i < 65; i++) {
            stars.add(new Star(random.nextInt(width), random.nextInt((int) groundY - 120), random.nextDouble(), 1 + random.nextInt(3)));
        }
    }

    public void update(double deltaTime, double worldSpeed, int ignoredWidth) {
        for (Cloud cloud : clouds) {
            cloud.x -= worldSpeed * cloud.speed * 0.10 * deltaTime;
            if (cloud.x + cloud.width < -60) {
                cloud.x = width + 60;
                cloud.y = 24 + random.nextInt(130);
            }
        }

        scrollBuildings(farBuildings, worldSpeed * 0.035 * deltaTime, 55, 120, 70, 120, 8);
        scrollBuildings(nearBuildings, worldSpeed * 0.07 * deltaTime, 90, 190, 85, 150, 12);
        moonAngle += 0.08 * deltaTime;
    }

    public void draw(Graphics2D g2, int drawWidth, int drawHeight, double groundY) {
        drawSky(g2, drawWidth, drawHeight);
        drawMoon(g2);
        drawStars(g2);
        drawClouds(g2);
        drawBuildingLayer(g2, farBuildings, (int) groundY, new Color(18, 33, 39, 185), new Color(255, 209, 128, 60));
        drawBuildingLayer(g2, nearBuildings, (int) groundY, new Color(9, 23, 25, 230), new Color(135, 232, 191, 70));
        drawStreet(g2, drawWidth, drawHeight, (int) groundY);
        drawForegroundFog(g2, drawWidth, (int) groundY);
    }

    private void drawSky(Graphics2D g2, int drawWidth, int drawHeight) {
        g2.setPaint(new GradientPaint(0, 0, new Color(8, 13, 28), 0, drawHeight, new Color(7, 31, 26)));
        g2.fillRect(0, 0, drawWidth, drawHeight);
        g2.setPaint(new GradientPaint(0, drawHeight / 2, new Color(16, 72, 72, 25), 0, drawHeight, new Color(255, 114, 69, 35)));
        g2.fillRect(0, drawHeight / 2, drawWidth, drawHeight / 2);
    }

    private void drawMoon(Graphics2D g2) {
        int moonX = (int) (width - 170 + Math.cos(moonAngle) * 28);
        int moonY = (int) (80 + Math.sin(moonAngle * 0.8) * 12);
        RadialGradientPaint glow = new RadialGradientPaint(
                new java.awt.Point(moonX, moonY),
                90f,
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(255, 248, 216, 180), new Color(255, 207, 129, 55), new Color(255, 207, 129, 0)}
        );
        g2.setPaint(glow);
        g2.fill(new Ellipse2D.Double(moonX - 90, moonY - 90, 180, 180));
        g2.setColor(new Color(255, 233, 193));
        g2.fillOval(moonX - 28, moonY - 28, 56, 56);
        g2.setColor(new Color(240, 210, 170, 120));
        g2.fillOval(moonX - 10, moonY - 6, 8, 8);
        g2.fillOval(moonX + 6, moonY + 8, 5, 5);
    }

    private void drawStars(Graphics2D g2) {
        long time = System.currentTimeMillis();
        for (Star star : stars) {
            float pulse = (float) (0.55 + Math.sin(time * 0.0012 + star.phase * 10) * 0.35);
            int alpha = Math.max(25, Math.min(255, (int) (pulse * 255)));
            g2.setColor(new Color(225, 245, 255, alpha));
            g2.fillRect((int) star.x, (int) star.y, star.size, star.size);
            if (star.size > 1) {
                g2.setColor(new Color(225, 245, 255, alpha / 3));
                g2.drawLine((int) star.x - 2, (int) star.y, (int) star.x + 3, (int) star.y);
                g2.drawLine((int) star.x, (int) star.y - 2, (int) star.x, (int) star.y + 3);
            }
        }
    }

    private void drawClouds(Graphics2D g2) {
        for (Cloud cloud : clouds) {
            g2.setColor(new Color(120, 180, 168, 26));
            g2.fillOval((int) cloud.x, (int) cloud.y, (int) cloud.width, 32);
            g2.fillOval((int) cloud.x + 28, (int) cloud.y - 12, (int) (cloud.width * 0.48), 36);
            g2.fillOval((int) cloud.x + 60, (int) cloud.y + 2, (int) (cloud.width * 0.35), 24);
        }
    }

    private void drawBuildingLayer(Graphics2D g2, List<Building> buildings, int groundY, Color body, Color windowGlow) {
        for (Building building : buildings) {
            g2.setColor(body);
            g2.fillRect((int) building.x, groundY - building.height, building.width, building.height);
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillRect((int) building.x + 6, groundY - building.height, 4, building.height);
            for (int y = groundY - building.height + 12; y < groundY - 10; y += 16) {
                for (int x = (int) building.x + 6; x < building.x + building.width - 8; x += 12) {
                    g2.setColor(random.nextDouble() < 0.20 ? windowGlow : new Color(255, 255, 255, 8));
                    g2.fillRect(x, y, 6, 8);
                }
            }
        }
    }

    private void drawStreet(Graphics2D g2, int drawWidth, int drawHeight, int groundY) {
        g2.setPaint(new GradientPaint(0, groundY, new Color(18, 27, 22), 0, drawHeight, new Color(8, 9, 13)));
        g2.fillRect(0, groundY, drawWidth, drawHeight - groundY);

        g2.setColor(new Color(40, 47, 51));
        g2.fillRect(0, groundY + 18, drawWidth, 58);
        g2.setColor(new Color(61, 67, 73));
        for (int x = -20; x < drawWidth + 80; x += 66) {
            g2.fillRoundRect(x, groundY + 45, 34, 4, 4, 4);
        }

        g2.setColor(new Color(34, 80, 60, 110));
        g2.fillRect(0, groundY - 10, drawWidth, 18);
    }

    private void drawForegroundFog(Graphics2D g2, int drawWidth, int groundY) {
        g2.setPaint(new GradientPaint(0, groundY - 40, new Color(40, 153, 120, 0), 0, groundY + 55, new Color(40, 153, 120, 35)));
        g2.fillRect(0, groundY - 40, drawWidth, 95);
    }

    private void buildLayer(List<Building> target, int limit, int minHeight, int maxHeight, int minWidth, int maxWidth, int gap) {
        int x = 0;
        while (x < limit) {
            int width = minWidth + random.nextInt(maxWidth - minWidth + 1);
            int height = minHeight + random.nextInt(maxHeight - minHeight + 1);
            target.add(new Building(x, height, width));
            x += width + gap;
        }
    }

    private void scrollBuildings(List<Building> target, double amount, int minHeight, int maxHeight, int minWidth, int maxWidth, int gap) {
        for (Building building : target) {
            building.x -= amount;
        }
        if (!target.isEmpty() && target.get(0).x + target.get(0).width < -20) {
            Building last = target.get(target.size() - 1);
            int width = minWidth + random.nextInt(maxWidth - minWidth + 1);
            int height = minHeight + random.nextInt(maxHeight - minHeight + 1);
            target.add(new Building(last.x + last.width + gap, height, width));
            target.remove(0);
        }
    }

    private static class Cloud {
        double x;
        double y;
        double width;
        double speed;

        Cloud(double x, double y, double width, double speed) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.speed = speed;
        }
    }

    private static class Building {
        double x;
        int height;
        int width;

        Building(double x, int height, int width) {
            this.x = x;
            this.height = height;
            this.width = width;
        }
    }

    private static class Star {
        double x;
        double y;
        double phase;
        int size;

        Star(double x, double y, double phase, int size) {
            this.x = x;
            this.y = y;
            this.phase = phase;
            this.size = size;
        }
    }
}
