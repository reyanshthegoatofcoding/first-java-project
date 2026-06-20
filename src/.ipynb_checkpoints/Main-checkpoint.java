import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("First Java Project");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            GamePanel panel = new GamePanel();
            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.start();
        });
    }
}

class GamePanel extends JPanel implements ActionListener {
    static final int WIDTH = 420;
    static final int HEIGHT = 420;
    private final Timer timer;

    private final Player player = new Player(200, 300);
    private final Projectile arrow = new Projectile();
    private final Spike spike = new Spike(200, 200);
    private final Portal portal = new Portal(200, 25);
    private final LavaPool lava1 = new LavaPool(200, 300);
    private final LavaPool lava2 = new LavaPool(200, 100);
    private final List<Wall> walls = new ArrayList<>();

    private int curLevel = 1;
    private int spikeHealth = 3;
    private boolean altLvls = false;
    private boolean bossFight = false;
    private boolean isDead = false;
    private boolean spikeCanKill = true;
    private boolean canFire = true;

    private boolean left;
    private boolean right;
    private boolean up;
    private boolean down;
    private boolean space;
    private boolean reset;

    GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.GRAY);
        setFocusable(true);
        addKeyListener(new InputAdapter());
        timer = new Timer(16, this);
        setupLevel(1);
    }

    void start() {
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateState();
        repaint();
    }

    private void updateState() {
        if (reset) {
            setupLevel(curLevel);
            reset = false;
            isDead = false;
            player.resetScale();
            canFire = true;
            spikeCanKill = true;
        }

        if (left) {
            player.rotate(-6);
        }
        if (right) {
            player.rotate(6);
        }
        if (up) {
            player.move(6, walls);
        }
        if (down) {
            player.move(-4, walls);
        }

        if (space && canFire && !arrow.active && !isDead) {
            arrow.spawn(player.x, player.y, player.angle + 180);
            canFire = false;
        }

        arrow.update();
        if (!arrow.active) {
            canFire = true;
        }

        spike.update();

        if (arrow.active && arrow.intersects(spike.getBounds())) {
            spikeHealth--;
            arrow.deactivate();
            spike.flash();
            if (spikeHealth <= 0) {
                spikeCanKill = false;
                spike.destroy();
                bossFight = true;
            }
        }

        if (player.intersects(lava1.getBounds()) || player.intersects(lava2.getBounds()) || (spikeCanKill && player.intersects(spike.getBounds()))) {
            isDead = true;
        }

        if (isDead) {
            player.deathAnimation();
        }

        if (!isDead && player.intersects(portal.getBounds())) {
            advanceLevel();
        }

        if (player.isOutOfBounds(WIDTH, HEIGHT)) {
            player.clamp(0, 0, WIDTH, HEIGHT);
        }
    }

    private void advanceLevel() {
        curLevel++;
        if (curLevel > 6) {
            curLevel = 1;
        }
        setupLevel(curLevel);
    }

    private void setupLevel(int level) {
        spikeHealth = 3;
        bossFight = false;
        altLvls = false;
        spikeCanKill = true;
        player.reset();
        arrow.deactivate();
        walls.clear();

        switch (level) {
            case 2 -> {
                portal.setPosition(200, 15);
                walls.add(new Wall(50, 100, 100, 20));
                walls.add(new Wall(350, 300, 100, 20));
                lava1.setPosition(200, 300);
                lava2.setPosition(200, 100);
                spike.setPosition(200, 200);
            }
            case 3 -> {
                portal.setPosition(50, 200);
                walls.add(new Wall(200, 300, 100, 20));
                walls.add(new Wall(350, 100, 100, 20));
                lava1.setPosition(200, 100);
                lava2.setPosition(50, 300);
                spike.setPosition(200, 200);
                spikeHealth = 3;
            }
            case 4 -> {
                portal.setPosition(200, 25);
                walls.add(new Wall(350, 150, 100, 20));
                walls.add(new Wall(50, 150, 100, 20));
                lava1.setPosition(350, 250);
                lava2.setPosition(50, 250);
                spike.setPosition(200, 150);
            }
            case 5 -> {
                portal.setPosition(200, 25);
                walls.add(new Wall(50, 100, 100, 20));
                walls.add(new Wall(350, 300, 100, 20));
                lava1.setPosition(350, 100);
                lava2.setPosition(50, 300);
                spike.setPosition(200, 150);
                spikeHealth = 3;
            }
            case 6 -> {
                portal.setPosition(999, 999); // hidden portal
                walls.add(new Wall(50, 300, 100, 20));
                walls.add(new Wall(350, 300, 100, 20));
                lava1.setPosition(350, 150);
                lava2.setPosition(50, 150);
                spike.setPosition(200, 20);
                spikeHealth = 6;
                bossFight = true;
            }
            default -> {
                portal.setPosition(200, 25);
                walls.add(new Wall(50, 100, 100, 20));
                walls.add(new Wall(350, 100, 100, 20));
                lava1.setPosition(200, 300);
                lava2.setPosition(200, 100);
                spike.setPosition(200, 200);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (bossFight) {
            setBackground(new Color(128, 0, 0));
        } else if (altLvls) {
            setBackground(new Color(47, 79, 79));
        } else {
            setBackground(Color.GRAY);
        }

        lava1.draw(g2);
        lava2.draw(g2);
        portal.draw(g2);
        for (Wall wall : walls) {
            wall.draw(g2);
        }
        spike.draw(g2);
        arrow.draw(g2);
        player.draw(g2);

        g2.setColor(Color.WHITE);
        g2.drawString("Level: " + curLevel, 12, 18);
        g2.drawString("Health: " + Math.max(0, spikeHealth), 12, 34);
        if (isDead) {
            g2.setColor(Color.BLACK);
            g2.drawString("Press R to respawn", 150, 210);
        }
    }

    private final class InputAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> left = true;
                case KeyEvent.VK_RIGHT -> right = true;
                case KeyEvent.VK_UP -> up = true;
                case KeyEvent.VK_DOWN -> down = true;
                case KeyEvent.VK_SPACE -> space = true;
                case KeyEvent.VK_R -> reset = true;
                case KeyEvent.VK_T -> {
                    curLevel = 6;
                    setupLevel(curLevel);
                }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> left = false;
                case KeyEvent.VK_RIGHT -> right = false;
                case KeyEvent.VK_UP -> up = false;
                case KeyEvent.VK_DOWN -> down = false;
                case KeyEvent.VK_SPACE -> space = false;
            }
        }
    }
}

class Player {
    int x;
    int y;
    int size = 30;
    double angle = 0;
    private double scale = 1.0;

    Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void reset() {
        x = 200;
        y = 375;
        angle = 0;
        scale = 1.0;
    }

    void resetScale() {
        scale = 1.0;
    }

    void rotate(double amount) {
        angle = (angle + amount) % 360;
    }

    void move(double speed, List<Wall> walls) {
        int oldX = x;
        int oldY = y;
        double radians = Math.toRadians(angle - 90);
        x += Math.round(Math.cos(radians) * speed);
        y += Math.round(Math.sin(radians) * speed);

        for (Wall wall : walls) {
            if (getBounds().intersects(wall.getBounds())) {
                x = oldX;
                y = oldY;
                break;
            }
        }
    }

    void deathAnimation() {
        if (scale > 0.01) {
            scale -= 0.01;
        }
    }

    boolean intersects(Rectangle other) {
        return getBounds().intersects(other);
    }

    boolean isOutOfBounds(int width, int height) {
        return x < -size || x > width + size || y < -size || y > height + size;
    }

    void clamp(int minX, int minY, int maxX, int maxY) {
        x = Math.max(minX, Math.min(maxX, x));
        y = Math.max(minY, Math.min(maxY, y));
    }

    Rectangle getBounds() {
        int scaled = (int) (size * scale);
        int offset = (size - scaled) / 2;
        return new Rectangle(x - scaled / 2 + offset, y - scaled / 2 + offset, scaled, scaled);
    }

    void draw(Graphics2D g2) {
        int layerCount = 4;
        for (int i = 0; i < layerCount; i++) {
            float fraction = 0.5f + i * 0.15f;
            int layerSize = (int) (size * scale - i * 4);
            int layerX = x - layerSize / 2;
            int layerY = y - layerSize / 2 - i * 5;
            g2.setColor(new Color(175 + i * 20, 175 + i * 20, 175 + i * 20));
            AffineTransform old = g2.getTransform();
            g2.rotate(Math.toRadians(angle), x, y - i * 5);
            g2.fillRect(layerX, layerY, layerSize, layerSize);
            g2.setTransform(old);
        }
    }
}

class Projectile {
    int x;
    int y;
    double dx;
    double dy;
    boolean active = false;
    int size = 8;

    void spawn(int startX, int startY, double angle) {
        x = startX;
        y = startY;
        double radians = Math.toRadians(angle - 90);
        dx = Math.cos(radians) * 8;
        dy = Math.sin(radians) * 8;
        active = true;
    }

    void update() {
        if (!active) {
            return;
        }
        x += Math.round(dx);
        y += Math.round(dy);
        if (x < -50 || x > GamePanel.WIDTH + 50 || y < -50 || y > GamePanel.HEIGHT + 50) {
            deactivate();
        }
    }

    void deactivate() {
        active = false;
    }

    void draw(Graphics2D g2) {
        if (!active) {
            return;
        }
        g2.setColor(Color.ORANGE);
        g2.fillOval(x - size / 2, y - size / 2, size, size);
    }

    boolean intersects(Rectangle bounds) {
        return active && getBounds().intersects(bounds);
    }

    Rectangle getBounds() {
        return new Rectangle(x - size / 2, y - size / 2, size, size);
    }
}

class Spike {
    int x;
    int y;
    int size = 40;
    double rotation = 0;
    boolean destroyed = false;
    Color color = new Color(175, 175, 175);

    Spike(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void update() {
        if (!destroyed) {
            rotation += 2;
        }
    }

    void flash() {
        color = Color.WHITE;
    }

    void destroy() {
        destroyed = true;
    }

    void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        destroyed = false;
        color = new Color(175, 175, 175);
    }

    Rectangle getBounds() {
        return new Rectangle(x - size / 2, y - size / 2, size, size);
    }

    void draw(Graphics2D g2) {
        if (destroyed) {
            return;
        }
        AffineTransform old = g2.getTransform();
        g2.rotate(Math.toRadians(rotation), x, y);
        g2.setColor(color);
        int[] xs = {x, x - 20, x + 20};
        int[] ys = {y - 25, y + 20, y + 20};
        g2.fillPolygon(xs, ys, 3);
        g2.setTransform(old);
    }
}

class Wall {
    int x;
    int y;
    int width;
    int height;
    Color color = new Color(100, 100, 100);

    Wall(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    Rectangle getBounds() {
        return new Rectangle(x - width / 2, y - height / 2, width, height);
    }

    void draw(Graphics2D g2) {
        g2.setColor(color);
        g2.fillRect(x - width / 2, y - height / 2, width, height);
    }
}

class Portal {
    int x;
    int y;
    int size = 30;

    Portal(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    Rectangle getBounds() {
        return new Rectangle(x - size / 2, y - size / 2, size, size);
    }

    void draw(Graphics2D g2) {
        g2.setColor(new Color(120, 0, 180));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
    }
}

class LavaPool {
    int x;
    int y;
    int size = 80;

    LavaPool(int x, int y) {
        this.x = x;
        this.y = y;
    }

    void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    Rectangle getBounds() {
        return new Rectangle(x - size / 2, y - size / 2, size, size);
    }

    void draw(Graphics2D g2) {
        g2.setColor(new Color(255, 100, 0));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
    }
}
