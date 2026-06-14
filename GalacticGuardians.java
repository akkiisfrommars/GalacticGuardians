import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GalacticGuardians extends JFrame {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int PLAYER_SIZE = 20;
    private static final int ENEMY_SIZE = 25;
    private static final int ASTEROID_SIZE = 30;
    private static final int BULLET_SIZE = 5;
    private static final int PLAYER_SPEED = 5;
    private static final int ENEMY_SPEED = 2;
    private static final int ASTEROID_SPEED = 3;
    private static final int BULLET_SPEED = 10;
    private static final int ENEMY_SPAWN_RATE = 60; // Frames per enemy
    private static final int ASTEROID_SPAWN_RATE = 90; // Frames per asteroid

    private Player player;
    private List<Enemy> enemies;
    private List<Asteroid> asteroids;
    private List<Bullet> bullets;
    private Timer gameLoop;
    private int score;
    private int frameCount;
    private boolean gameOver;

    private class Player {
        int x, y;
        int width, height;

        Player(int x, int y) {
            this.x = x;
            this.y = y;
            this.width = PLAYER_SIZE;
            this.height = PLAYER_SIZE;
        }

        void moveLeft() { x = Math.max(0, x - PLAYER_SPEED); }
        void moveRight() { x = Math.min(WIDTH - width, x + PLAYER_SPEED); }
        void moveUp() { y = Math.max(0, y - PLAYER_SPEED); }
        void moveDown() { y = Math.min(HEIGHT - height, y + PLAYER_SPEED); }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private class Enemy {
        int x, y;
        int width, height;
        int patternTimer;

        Enemy(int x, int y) {
            this.x = x;
            this.y = y;
            this.width = ENEMY_SIZE;
            this.height = ENEMY_SIZE;
            this.patternTimer = 0;
        }

        void move() {
            patternTimer++;
            // Simple AI: move down and slightly left/right
            y += ENEMY_SPEED;
            if (patternTimer % 60 < 30) {
                x -= ENEMY_SPEED / 2;
            } else {
                x += ENEMY_SPEED / 2;
            }
            x = Math.max(0, Math.min(WIDTH - width, x));
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private class Asteroid {
        int x, y;
        int width, height;

        Asteroid(int x, int y) {
            this.x = x;
            this.y = y;
            this.width = ASTEROID_SIZE;
            this.height = ASTEROID_SIZE;
        }

        void move() {
            y += ASTEROID_SPEED;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private class Bullet {
        int x, y;
        int width, height;

        Bullet(int x, int y) {
            this.x = x;
            this.y = y;
            this.width = BULLET_SIZE;
            this.height = BULLET_SIZE;
        }

        void move() {
            y -= BULLET_SPEED;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    public GalacticGuardians() {
        setTitle("Galactic Guardians");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        player = new Player(WIDTH / 2 - PLAYER_SIZE / 2, HEIGHT - PLAYER_SIZE * 2);
        enemies = new ArrayList<>();
        asteroids = new ArrayList<>();
        bullets = new ArrayList<>();
        score = 0;
        frameCount = 0;
        gameOver = false;

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameOver) return;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        player.moveLeft();
                        break;
                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        player.moveRight();
                        break;
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        player.moveUp();
                        break;
                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        player.moveDown();
                        break;
                    case KeyEvent.VK_SPACE:
                        bullets.add(new Bullet(player.x + player.width / 2 - BULLET_SIZE / 2, player.y));
                        break;
                }
            }
        });

        gameLoop = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver) {
                    updateGame();
                    repaint();
                }
            }
        });

        add(new GamePanel());
        setVisible(true);
        gameLoop.start();
    }

    private void updateGame() {
        frameCount++;

        // Spawn enemies
        if (frameCount % ENEMY_SPAWN_RATE == 0) {
            Random rand = new Random();
            int enemyX = rand.nextInt(WIDTH - ENEMY_SIZE);
            enemies.add(new Enemy(enemyX, -ENEMY_SIZE));
        }

        // Spawn asteroids
        if (frameCount % ASTEROID_SPAWN_RATE == 0) {
            Random rand = new Random();
            int asteroidX = rand.nextInt(WIDTH - ASTEROID_SIZE);
            asteroids.add(new Asteroid(asteroidX, -ASTEROID_SIZE));
        }

        // Move player bullets
        for (Bullet bullet : bullets) {
            bullet.move();
        }

        // Move enemies
        for (Enemy enemy : enemies) {
            enemy.move();
        }

        // Move asteroids
        for (Asteroid asteroid : asteroids) {
            asteroid.move();
        }

        // Collision detection: Bullets vs Enemies
        List<Bullet> bulletsToRemove = new ArrayList<>();
        List<Enemy> enemiesToRemove = new ArrayList<>();
        for (Bullet bullet : bullets) {
            for (Enemy enemy : enemies) {
                if (bullet.getBounds().intersects(enemy.getBounds())) {
                    bulletsToRemove.add(bullet);
                    enemiesToRemove.add(enemy);
                    score += 10;
                    break; // A bullet can only hit one enemy
                }
            }
        }
        bullets.removeAll(bulletsToRemove);
        enemies.removeAll(enemiesToRemove);

        // Collision detection: Player vs Enemies
        for (Enemy enemy : enemies) {
            if (player.getBounds().intersects(enemy.getBounds())) {
                gameOver = true;
                break;
            }
        }

        // Collision detection: Player vs Asteroids
        for (Asteroid asteroid : asteroids) {
            if (player.getBounds().intersects(asteroid.getBounds())) {
                gameOver = true;
                break;
            }
        }

        // Remove bullets that go off-screen
        bullets.removeIf(bullet -> bullet.y < 0);

        // Remove enemies and asteroids that go off-screen
        enemies.removeIf(enemy -> enemy.y > HEIGHT);
        asteroids.removeIf(asteroid -> asteroid.y > HEIGHT);
    }

    private class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            // Draw background
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, WIDTH, HEIGHT);

            if (gameOver) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 50));
                String gameOverText = "Game Over!";
                String scoreText = "Score: " + score;
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(gameOverText);
                int textHeight = fm.getAscent();
                g2d.drawString(gameOverText, (WIDTH - textWidth) / 2, HEIGHT / 2 - textHeight);
                textWidth = fm.stringWidth(scoreText);
                g2d.drawString(scoreText, (WIDTH - textWidth) / 2, HEIGHT / 2 + textHeight + 10);
            } else {
                // Draw player
                g2d.setColor(Color.GREEN);
                g2d.fillRect(player.x, player.y, player.width, player.height);

                // Draw enemies
                g2d.setColor(Color.RED);
                for (Enemy enemy : enemies) {
                    g2d.fillRect(enemy.x, enemy.y, enemy.width, enemy.height);
                }

                // Draw asteroids
                g2d.setColor(Color.GRAY);
                for (Asteroid asteroid : asteroids) {
                    g2d.fillRect(asteroid.x, asteroid.y, asteroid.width, asteroid.height);
                }

                // Draw bullets
                g2d.setColor(Color.YELLOW);
                for (Bullet bullet : bullets) {
                    g2d.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
                }

                // Draw score
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.PLAIN, 20));
                g2d.drawString("Score: " + score, 10, 20);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GalacticGuardians::new);
    }
}
