package game;

import javax.swing.*; // Timer
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * The main class for running the Pacman game.
 * 
 * <p>This class sets up the maze, initializes all game objects,
 * handles keyboard input, updates game logic on a timer loop, and
 * draws the game scene to the screen. It serves as the entry point
 * to the application.</p>
 * 
 * @see game.Pacman
 * @see game.Ghost
 * @see game.Pellet
 */
class PacmanGame extends Game {
    public static final int SCREEN_WIDTH = 400;
    public static final int SCREEN_HEIGHT = 170;

    public static final int GRID_WIDTH = 20;
    public static final int GRID_HEIGHT = 20;

    private final int[][] maze = new int[7][20];
    private final ArrayList<GameObject> gameObjects;
    private final ArrayList<Pellet> pellets = new ArrayList<>();
    private java.util.List<Ghost> ghosts = new java.util.ArrayList<>();

    private static int frameCount = 0;
    public static final HashSet<Character> keysDown = new HashSet<>();
    private static char lastKeyPressed;
    private static char lastKeyReleased;

    /**
     * Returns the most recent key that was pressed.
     *
     * @return the last key character pressed by the player
     */
    public static char getLastKeyPressed() { 
    	return lastKeyPressed; 
    }
    
    /**
     * Returns the most recent key that was released.
     *
     * @return the last key character released by the player
     */
    public static char getLastKeyReleased() {
    	return lastKeyReleased; 
    }
    
    /**
     * Returns the total number of frames that have been rendered since the game started.
     *
     * @return the current frame count
     */
    public static int getFrameCount() { 
    	return frameCount; 
    }

    private long gameStartTimeMs;
    private boolean gameStarted = false;
    private int releasedGhosts = 0;
    private boolean gameOver = false;
    private boolean gameWon = false;

    private Timer gameTimer;
    
    private final ScoreCounter scoreCounter = new ScoreCounter();

    /**
     * Constructs and initializes the Pacman game window and state.
     * Sets up input listeners, game loop timer, and all entities.
     */
    public PacmanGame() {
        super("Pacman!", SCREEN_WIDTH, SCREEN_HEIGHT);
        this.setFocusable(true);
        this.requestFocus();
        
        // -------- Anonymous class -------------------------
        this.addKeyListener(new KeyListener() {
            @Override public void keyTyped(KeyEvent e) { }
            @Override public void keyPressed(KeyEvent e) {
                lastKeyPressed = e.getKeyChar();
                keysDown.add(e.getKeyChar());
            }
            @Override public void keyReleased(KeyEvent e) {
                lastKeyReleased = e.getKeyChar();
                keysDown.remove(e.getKeyChar());
            }
        });

        initializeMaze();

        this.gameObjects = new ArrayList<>();

        int startRow = 5, startCol = 10;
        Pacman pacman = new Pacman(startRow, startCol, maze);
        pacman.setDirection(Direction.RIGHT);
        gameObjects.add(pacman);

        initializePellets();
        initializeGhosts();

        gameStartTimeMs = System.currentTimeMillis();

        // ---- GAME LOOP (lambda expression) ----
        gameTimer = new Timer(16, e -> {
            frameCount++;
            updateGame();
            repaint();
        });
        
        gameTimer.start();
    }

    /**
     * Initializes the maze layout by setting wall and path cells.
     * Maze cells with value of 1 is used to represent walls.
     */
    private void initializeMaze() {
        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length; col++) {
                if (row == 0 || row == maze.length - 1 || col == 0 || col == maze[row].length - 1) {
                    maze[row][col] = 1;
                } 
                else {
                    maze[row][col] = 0;
                }
            }
        }

        maze[1][7] = 1;
        maze[1][12] = 1;

        for (int row = 2; row < 5; row++) {
            for (int col = 2; col < 20; col++) {
                if (col == 2 || col == 17) { 
                	maze[row][col] = 1; 
                }
                if (row == 2 && (col == 7 || col == 8 || col == 11 || col == 12)) { 
                	maze[row][col] = 1; 
                }
                if ((row == 2 || row == 4) && (col == 3 || col == 16)) { 
                	maze[row][col] = 1; 
                }
                if (row == 4 && (col >= 7 && col <= 12)) { 
                	maze[row][col] = 1; 
                }
                if (((row == 3 || row == 4) && (col == 5)) || ((row == 3 || row == 4) && (col == 14))) {
                    maze[row][col] = 1;
                }
            }
        }
    }

    /**
     * Populates the maze with regular and power pellets.
     * Ensures no pellets are placed inside the ghost spawn area.
     */
    private void initializePellets() {
        int[][] powerPelletPositions = {{3, 3}, {3, 16}};

        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length; col++) {
                if (maze[row][col] == 0) {
                    boolean isPowerPellet = false;
                    for (int[] pos : powerPelletPositions) {
                        if (row == pos[0] && col == pos[1]) {
                            isPowerPellet = true;
                            break;
                        }
                    }
                    // keep ghost spawn lane clear
                    if ((row == 1 && col >= 8 && col <= 11) || (row == 2 && col >= 9 && col <= 10)) {
                        continue;
                    }
                    if (isPowerPellet) {
                        gameObjects.add(new Pellet.PowerPellet(row, col));
                    } 
                    else {
                        gameObjects.add(new Pellet(row, col));
                    }
                }
            }
        }
    }

    /**
     * Creates and positions all ghosts, initially inactive in the spawn box.
     */
    private void initializeGhosts() {
        Ghost blinky = new Ghost(1, 8, maze, Color.RED);
        Ghost pinky  = new Ghost(1, 9, maze, Color.PINK);
        Ghost inky   = new Ghost(1,10, maze, Color.CYAN);
        Ghost clyde  = new Ghost(1,11, maze, Color.BLUE);

        ghosts.add(blinky);
        ghosts.add(pinky);
        ghosts.add(inky);
        ghosts.add(clyde);

        for (Ghost g : ghosts) {
            g.setActive(false);
            gameObjects.add(g);
        }
    }

    /**
     * Updates all game entities, collision checks, and progression logic.
     */
    private void updateGame() {
        if (gameOver) return;

        long elapsed = System.currentTimeMillis() - gameStartTimeMs;

        if (elapsed < 3000) return;
        if (!gameStarted) gameStarted = true;

        double timeSinceStart = (elapsed - 3000);
        if (timeSinceStart > 2000 && releasedGhosts < ghosts.size()) {
            int nextToRelease = (int) ((timeSinceStart - 2000) / 2000);
            while (releasedGhosts <= nextToRelease && releasedGhosts < ghosts.size()) {
                ghosts.get(releasedGhosts).setActive(true);
                releasedGhosts++;
            }
        }

        Pacman pacman = null;
        for (GameObject go : gameObjects) {
            go.update();
            if (go instanceof Pacman) pacman = (Pacman) go;
        }

        if (pacman != null) {
            // Pellet collisions
            for (GameObject go : gameObjects) {
                if (go instanceof Pellet pellet && !pellet.isEaten() && pacman.collidesWith(pellet)) {
                    pellet.eat();
                    if (pellet instanceof Pellet.PowerPellet) {
                        pacman.powerUp();
                        scoreCounter.powerUp();
                    } else {
                        scoreCounter.eatPellet();
                    }
                }
            }

            // Check if all pellets are eaten (win condition)
            boolean allEaten = true;
            for (GameObject go : gameObjects) {
                if (go instanceof Pellet p && !p.isEaten()) {
                    allEaten = false;
                    break;
                }
            }
            if (allEaten) {
                gameWon = true;
                gameTimer.stop();
                return;
            }

            // Ghost collisions
            ArrayList<Ghost> deadGhosts = new java.util.ArrayList<>();
            for (Ghost g : ghosts) {
                if (circleHit(pacman, 16, g, (int) Ghost.WIDTH)) {
                    if (pacman.isPowered()) {
                        g.die();
                        scoreCounter.eatGhost();
                        deadGhosts.add(g);
                    } else {
                        gameOver = true;
                        gameTimer.stop();
                        break;
                    }
                }
            }
            for (Ghost dead : deadGhosts) {
                ghosts.remove(dead);
                gameObjects.remove(dead);
            }
        }

        scoreCounter.update();
    }

    /**
     * Simple circle-based collision (uses center positions).
     * 
     * @param a the initial GameObject passed for collision check
     * @param aSize the size of the initial GameObject
     * @param b the second GameObject passed to check for collision with the first GameObject
     * @param bSize the size of the second GameObject passed.
     * @return true if the two GameObjects collide with each other, false otherwise
     */
    private boolean circleHit(GameObject a, int aSize, GameObject b, int bSize) {
        double dx = a.getPosition().x - b.getPosition().x;
        double dy = a.getPosition().y - b.getPosition().y;
        double r = (aSize + bSize) * 0.5 * 0.8; // 0.8 = a little forgiving
        return (dx*dx + dy*dy) <= (r*r);
    }

    /**
     * Draws the current game state, including maze, characters,
     * countdown timer, and game-over and you-won overlay.
     *
     * @param brush the Graphics object used for rendering
     */
    @Override
    public void paint(Graphics brush) {
        // DRAW ONLY — no update and no repaint() here
        brush.setColor(Color.BLACK);
        brush.fillRect(0, 0, width, height);

        // Draw maze
        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length; col++) {
                if (maze[row][col] == 1) {
                    brush.setColor(Color.BLUE);
                    brush.fillRect(col * GRID_WIDTH, row * GRID_HEIGHT, GRID_WIDTH, GRID_HEIGHT);
                }
            }
        }

        // Draw game objects
        for (GameObject go : gameObjects) {
            go.draw(brush);
        }
        
        scoreCounter.draw(brush);

        // Draw countdown overlay (first 3 seconds)
        long elapsed = System.currentTimeMillis() - gameStartTimeMs;
        if (!gameOver && elapsed < 3000) {
            int countdown = 3 - (int) (elapsed / 1000);
            brush.setColor(Color.WHITE);
            brush.setFont(new Font("Arial", Font.BOLD, 30));
            brush.drawString(String.valueOf(countdown), SCREEN_WIDTH / 2 - 10, SCREEN_HEIGHT / 2);
        }

        // GAME OVER overlay
        if (gameOver) {
            brush.setColor(new Color(0, 0, 0, 150));
            brush.fillRect(0, 0, width, height);
            brush.setColor(Color.WHITE);
            brush.setFont(new Font("Arial", Font.BOLD, 28));
            brush.drawString("GAME OVER", SCREEN_WIDTH / 2 - 80, SCREEN_HEIGHT / 2);
        }
        
        // YOU WON overlay
        if (gameWon) {
            brush.setColor(new Color(0, 0, 0, 150));
            brush.fillRect(0, 0, width, height);
            brush.setColor(Color.YELLOW);
            brush.setFont(new Font("Arial", Font.BOLD, 28));
            brush.drawString("YOU WON!", SCREEN_WIDTH / 2 - 70, SCREEN_HEIGHT / 2);
        }
    }
    
    /**
     * Tracks and displays the player's score during the game.
     * 
     * <p>This inner class handles scoring for both pellets and ghosts,
     * applies the ghost multiplier during power-ups, and manages the
     * duration and effect of Pacman's powered-up state. It also provides
     * a simple interface to render the current score on screen.</p>
     */
    private class ScoreCounter {
        private int score = 0;
        private int ghostMultiplier = 1;
        private boolean poweredUpActive = false;
        private int lastPowerPelletFrame = -1;

        /**
         * Increases the score by 10 points when a regular pellet is eaten.
         */
        public void eatPellet() { score += 10; }

        /**
         * Increases the score based on the current ghost multiplier when a ghost is eaten.
         * 
         * <p>Each successive ghost eaten during a power-up increases the multiplier,
         * doubling the points for the next ghost.</p>
         *
         * @return the number of points earned from eating the ghost
         */
        public int eatGhost() {
            int points = 100 * ghostMultiplier;
            score += points;
            ghostMultiplier *= 2;
            return points;
        }

        /**
         * Activates Pacman's powered-up state after eating a power pellet.
         * 
         * <p>This enables ghost-eating and starts the duration timer for
         * the power-up.</p>
         */
        public void powerUp() {
            poweredUpActive = true;
            lastPowerPelletFrame = frameCount;
        }

        /**
         * Updates the score counter each frame.
         * 
         * <p>If the powered-up state has lasted longer than 500 frames,
         * it ends the power-up and resets the ghost multiplier to 1.</p>
         */
        public void update() {
            if (poweredUpActive && frameCount - lastPowerPelletFrame > 500) {
                poweredUpActive = false;
                ghostMultiplier = 1;
            }
        }

        /**
         * Renders the current score on the game screen.
         *
         * @param brush the Graphics object used to draw the score
         */
        public void draw(Graphics brush) {
            brush.setColor(Color.WHITE);
            brush.setFont(new Font("Arial", Font.BOLD, 16));
            brush.drawString("SCORE: " + score, 10, 16);
        }
    }
    
    /**
     * The main entry point for running the Pacman game.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        new PacmanGame(); // Timer drives updates + repaint
    }
}
