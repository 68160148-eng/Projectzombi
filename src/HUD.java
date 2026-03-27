import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class HUD {
    private final Font titleFont = new Font("Dialog", Font.BOLD, 28);
    private final Font labelFont = new Font("Dialog", Font.BOLD, 12);
    private final Font valueFont = new Font("Dialog", Font.BOLD, 18);
    private final Font overlayTitleFont = new Font("Dialog", Font.BOLD, 44);
    private final Font overlayTextFont = new Font("Dialog", Font.PLAIN, 18);

    public void draw(Graphics2D g2, GameMain game) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawHeader(g2, game);
        drawCornerHint(g2, game);

        if (game.isGameOver()) {
            drawGameOverOverlay(g2, game);
        }
    }

    private void drawHeader(Graphics2D g2, GameMain game) {
        int x = 20;
        int y = 18;
        int width = 610;
        int height = 132;
        RoundRectangle2D header = new RoundRectangle2D.Double(x, y, width, height, 28, 28);
        g2.setPaint(new GradientPaint(x, y, new Color(7, 20, 18, 210), x + width, y + height, new Color(16, 48, 37, 220)));
        g2.fill(header);
        g2.setColor(new Color(116, 255, 195, 90));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(header);

        g2.setFont(titleFont);
        g2.setColor(new Color(214, 255, 229));
        g2.drawString("Zombie Tsunami", x + 22, y + 37);
        g2.setFont(labelFont);
        g2.setColor(new Color(137, 214, 183));
        g2.drawString("SURVIVE THE MIDNIGHT RUSH", x + 24, y + 58);

        drawStatCard(g2, x + 18, y + 92, 102, 28, "HORDE", String.valueOf(game.getZombieCount()), new Color(110, 255, 132));
        drawStatCard(g2, x + 138, y + 92, 112, 28, "SCORE", String.valueOf(game.getScore()), new Color(255, 214, 102));
        drawStatCard(g2, x + 268, y + 92, 120, 28, "LIVES", game.getLivesDisplay(), new Color(255, 122, 122));
        drawStatCard(g2, x + 406, y + 92, 86, 28, "LEVEL", String.valueOf(game.getDifficultyLevel()), new Color(120, 214, 255));
        drawStatCard(g2, x + 510, y + 92, 82, 28, "PEAK", String.valueOf(game.getPeakHorde()), new Color(213, 153, 255));
    }

    private void drawStatCard(Graphics2D g2, int x, int y, int width, int height, String label, String value, Color accent) {
        RoundRectangle2D card = new RoundRectangle2D.Double(x, y, width, height, 14, 14);
        g2.setColor(new Color(255, 255, 255, 22));
        g2.fill(card);
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
        g2.draw(card);

        g2.setFont(labelFont);
        g2.setColor(new Color(195, 226, 213));
        g2.drawString(label, x + 10, y - 8);

        g2.setFont(valueFont);
        g2.setColor(accent);
        g2.drawString(value, x + 12, y + 20);
    }

    private void drawCornerHint(Graphics2D g2, GameMain game) {
        int width = 250;
        int x = game.getWidth() - width - 20;
        int y = 20;
        int height = 84;
        RoundRectangle2D panel = new RoundRectangle2D.Double(x, y, width, height, 24, 24);
        g2.setPaint(new GradientPaint(x, y, new Color(36, 16, 8, 185), x + width, y + height, new Color(78, 24, 10, 195)));
        g2.fill(panel);
        g2.setColor(new Color(255, 180, 140, 95));
        g2.draw(panel);

        g2.setFont(labelFont);
        g2.setColor(new Color(255, 194, 160));
        g2.drawString("CONTROLS", x + 18, y + 24);
        g2.setFont(new Font("Dialog", Font.PLAIN, 16));
        g2.setColor(new Color(255, 236, 222));
        g2.drawString("SPACE / UP  Jump", x + 18, y + 48);
        g2.drawString("R  Restart after wipeout", x + 18, y + 69);
    }

    private void drawGameOverOverlay(Graphics2D g2, GameMain game) {
        g2.setColor(new Color(4, 5, 7, 175));
        g2.fillRect(0, 0, game.getWidth(), game.getHeight());

        int panelWidth = 520;
        int panelHeight = 240;
        int x = game.getWidth() / 2 - panelWidth / 2;
        int y = game.getHeight() / 2 - panelHeight / 2;

        RoundRectangle2D panel = new RoundRectangle2D.Double(x, y, panelWidth, panelHeight, 34, 34);
        g2.setPaint(new GradientPaint(x, y, new Color(27, 11, 12, 235), x, y + panelHeight, new Color(8, 19, 15, 235)));
        g2.fill(panel);
        g2.setColor(new Color(255, 115, 115, 110));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(panel);

        g2.setFont(overlayTitleFont);
        g2.setColor(new Color(255, 224, 212));
        g2.drawString("The Horde Fell", x + 110, y + 68);

        g2.setFont(valueFont);
        g2.setColor(new Color(255, 202, 112));
        g2.drawString("Score  " + game.getScore(), x + 76, y + 122);
        g2.setColor(new Color(150, 240, 175));
        g2.drawString("Humans  " + game.getHumansEaten(), x + 270, y + 122);
        g2.setColor(new Color(170, 218, 255));
        g2.drawString("Peak Horde  " + game.getPeakHorde(), x + 76, y + 160);
        g2.setColor(new Color(213, 178, 255));
        g2.drawString("Level  " + game.getDifficultyLevel(), x + 320, y + 160);

        g2.setFont(overlayTextFont);
        g2.setColor(new Color(220, 229, 225));
        g2.drawString("Press R to restart the run", x + 154, y + 205);
    }
}
