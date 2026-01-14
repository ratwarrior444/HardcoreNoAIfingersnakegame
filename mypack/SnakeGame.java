package mypack;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private class Tile {
        int x;
        int y;

        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    int boardWidth;
    int boardHeight;
    int tileSize = 25;

    // Game State
    Tile snakeHead;
    ArrayList<Tile> snakeBody;
    Tile food;
    ArrayList<Tile> obstacles; // Support multiple obstacles if needed

    Random random;
    Timer gameloop;
    int velocityX;
    int velocityY;
    boolean gameOver = false;

    // Configuration
    boolean hasObstacles;
    int gameSpeed; // Delay in ms

    SnakeGame(int boardWidth, int boardHeight, int gameSpeed, boolean hasObstacles) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        this.gameSpeed = gameSpeed;
        this.hasObstacles = hasObstacles;

        setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        random = new Random();
        obstacles = new ArrayList<>();

        initializeGame();

        gameloop = new Timer(gameSpeed, this);
        gameloop.start();
    }

    // Constructor for backward compatibility if needed, defaults to Easy settings
    SnakeGame(int boardWidth, int boardHeight) {
        this(boardWidth, boardHeight, 150, false);
    }

    private void initializeGame() {
        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<>();
        food = new Tile(10, 10);
        obstacles.clear();

        placeFood();

        if (hasObstacles) {
            placeObstacles();
        }

        velocityX = 0;
        velocityY = 0;
        gameOver = false;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // Draw food
        g.setColor(Color.RED);
        g.fillRect(food.x * tileSize, food.y * tileSize, tileSize, tileSize);

        // Draw obstacles
        g.setColor(Color.BLUE);
        for (Tile obs : obstacles) {
            g.fillRect(obs.x * tileSize, obs.y * tileSize, tileSize, tileSize);
        }

        // Draw snake head
        g.setColor(Color.YELLOW);
        g.fillRect(snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize);

        // Draw snake body
        g.setColor(Color.GREEN); // Distinct color for body
        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakepart = snakeBody.get(i);
            g.fillRect(snakepart.x * tileSize, snakepart.y * tileSize, tileSize, tileSize);
        }

        // Draw return hint
        g.setColor(Color.WHITE);
        g.drawString("← Back", 10, 20);

        g.setFont(new Font("Arial", Font.PLAIN, 16));
        if (gameOver) {
            g.setColor(Color.RED);
            g.drawString("GAME OVER: " + snakeBody.size(), tileSize, tileSize);
            g.drawString("Press SPACE to Restart", tileSize, tileSize + 20);
        } else {
            g.drawString("Score: " + snakeBody.size(), tileSize, tileSize);
        }
    }

    public void placeFood() {
        // Avoid placing food on snake
        int newX, newY;
        boolean collision;
        do {
            newX = random.nextInt(boardWidth / tileSize);
            newY = random.nextInt(boardHeight / tileSize);
            collision = false;

            // Check snake head
            if (newX == snakeHead.x && newY == snakeHead.y)
                collision = true;

            // Check snake body
            for (Tile t : snakeBody) {
                if (t.x == newX && t.y == newY) {
                    collision = true;
                    break;
                }
            }

            // Check obstacles
            for (Tile obs : obstacles) {
                if (obs.x == newX && obs.y == newY) {
                    collision = true;
                    break;
                }
            }

        } while (collision);

        food.x = newX;
        food.y = newY;
    }

    public void placeObstacles() {
        // Simple logic: place 3 random obstacles avoiding start zone
        int numObstacles = 3;
        for (int i = 0; i < numObstacles; i++) {
            int obsX, obsY;
            boolean ok;
            do {
                obsX = random.nextInt(boardWidth / tileSize);
                obsY = random.nextInt(boardHeight / tileSize);
                ok = true;

                // Don't spawn too close to start
                if (Math.abs(obsX - 5) < 3 && Math.abs(obsY - 5) < 3)
                    ok = false;

                // Check food
                if (obsX == food.x && obsY == food.y)
                    ok = false;

            } while (!ok);
            obstacles.add(new Tile(obsX, obsY));
        }
    }

    public boolean collision(Tile tile1, Tile tile2) {
        return tile1.x == tile2.x && tile1.y == tile2.y;
    }

    public void move() {
        // Eat food
        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            placeFood();
        }

        // Move body
        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Tile snakePart = snakeBody.get(i);
            if (i == 0) {
                snakePart.x = snakeHead.x;
                snakePart.y = snakeHead.y;
            } else {
                Tile prevSnakePart = snakeBody.get(i - 1);
                snakePart.x = prevSnakePart.x;
                snakePart.y = prevSnakePart.y;
            }
        }

        // Move head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        // Game Over Conditions

        // 1. Self Collision
        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakePart = snakeBody.get(i);
            if (collision(snakeHead, snakePart)) {
                triggerGameOver();
            }
        }

        // 2. Obstacle Collision
        for (Tile obs : obstacles) {
            if (collision(snakeHead, obs)) {
                triggerGameOver();
            }
        }

        // 3. Wall Collision
        // Logic fix: >= for max bounds logic (0-indexed)
        if (snakeHead.x < 0 || snakeHead.x >= boardWidth / tileSize ||
                snakeHead.y < 0 || snakeHead.y >= boardHeight / tileSize) {
            triggerGameOver();
        }
    }

    private void triggerGameOver() {
        gameOver = true;
        gameloop.stop();
        saveScore();
    }

    private void saveScore() {
        // Simple name prompt
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(this, "Game Over! Score: " + snakeBody.size() + "\nEnter Name:");
            if (name != null && !name.trim().isEmpty()) {
                Leaderboard lb = new Leaderboard();
                lb.addScore(name.trim(), snakeBody.size());
                lb.setVisible(false); // We just wanted to use the helper method, not show the UI
                lb.dispose();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            move();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver && e.getKeyCode() == KeyEvent.VK_SPACE) {
            initializeGame();
            gameloop.start();
            repaint();
            return;
        }

        if (e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0;
            velocityY = -1;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0;
            velocityY = 1;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1;
            velocityY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1;
            velocityY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            // Go back to Home
            gameloop.stop();
            Window win = SwingUtilities.getWindowAncestor(this);
            if (win != null) {
                win.dispose();
            }
            new Home();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}
