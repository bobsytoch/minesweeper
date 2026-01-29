import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Random;

public class Minesweeper extends JFrame {
    // BOARD VARS
    private final int SIZE;
    private final int MINES;

    // GAME STATUS
    private boolean firstMoveMade = false;
    private boolean gameOver = false;
    private boolean isPaused = false;
    
    // TIME VARS
    private Timer timer;
    private int elapsedTime = 0;

    // TOP PANEL COMPONENTS
    private JLabel flagLabel;
    private JLabel timerLabel;
    private JButton pauseButton;
    private JButton saveButton;
    private JButton exitButton;

    // BOARD VARS
    private JButton[][] buttons;
    private final int[][] board;
    private final boolean[][] revealed;
    private final boolean[][] flagged;
    private int freeCellsCount = 0;
    private int revealedCells = 0;
    private int remainingFlags;

    public Minesweeper(int size, int mines) {
        // INITIALIZING VARIABLES
        SIZE = size;
        MINES = mines;
        remainingFlags = mines;
        board = new int[SIZE][SIZE];
        revealed = new boolean[SIZE][SIZE];
        flagged = new boolean[SIZE][SIZE];
        
        // CONFIGURING THE WINDOW
        setSize(600, 650);
        setTitle("Minesweeper");
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // CONSTRUCTING MINEFIELD GRID
        JPanel minefield = new JPanel(new GridLayout(SIZE, SIZE));
        initializeButtons(minefield);
        add(minefield, BorderLayout.CENTER);
        
        // CONSTRUCTING TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        initializeTopPanel(topPanel);
        add(topPanel, BorderLayout.NORTH);

        initializeTimer();

        setVisible(true);
    }

    private void initializeTopPanel(JPanel topPanel) {
        Font font = new Font("Arial", Font.BOLD, 16);
        
        // STATUS PANEL
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        flagLabel = new JLabel("Flags: " + remainingFlags);
        timerLabel = new JLabel("Time: 0s");
        flagLabel.setFont(font);
        timerLabel.setFont(font);
        statusPanel.add(flagLabel);
        statusPanel.add(timerLabel);
        topPanel.add(statusPanel, BorderLayout.WEST);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save & Exit");
        JButton pauseButton = new JButton("Pause");
        JButton exitButton = new JButton("Exit");
        this.saveButton = saveButton;
        this.pauseButton = pauseButton;
        this.exitButton = exitButton;
        saveButton.setFont(font);
        pauseButton.setFont(font);
        exitButton.setFont(font);
        saveButton.addActionListener(e -> { save(); exit(); });
        pauseButton.addActionListener(e -> togglePause(pauseButton));
        exitButton.addActionListener(e -> exit());
        buttonPanel.add(saveButton, BorderLayout.EAST);
        buttonPanel.add(pauseButton);
        buttonPanel.add(exitButton);
        topPanel.add(buttonPanel, BorderLayout.EAST);
    }
    
    private void initializeButtons(JPanel gridPanel) {
        buttons = new JButton[SIZE][SIZE];
        gridPanel.setLayout(new GridLayout(SIZE, SIZE));
        for (int row = 0; row < SIZE; row++) 
            for (int col = 0; col < SIZE; col++) {
                JButton button = new JButton();
                buttons[row][col] = button;

                button.setMargin(new Insets(0, 0, 0, 0));
                
                addFontListener(button);
                addMineListener(button, row, col);

                gridPanel.add(button);
            }
    }

    private void initializeTimer() {
        timer = new Timer(1000, e -> { if (!isPaused) timerLabel.setText("Time: " + ++elapsedTime + "s"); });
        timer.start();
    }

    private void initializeBoard(int firstRow, int firstCol) {
        Random random = new Random();
        int minesPlaced = 0;
    
        while (minesPlaced < MINES) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);
    
            if (Math.abs(row - firstRow) <= 1 && Math.abs(col - firstCol) <= 1) continue;
            if (board[row][col] == -1) continue;
    
            board[row][col] = -1;
            minesPlaced++;
    
            for (int i = -1; i <= 1; i++) 
                for (int j = -1; j <= 1; j++) {
                    int newRow = row + i;
                    int newCol = col + j;
                    if (isValid(newRow, newCol) && board[newRow][newCol] != -1) 
                        board[newRow][newCol]++;
                }
        }
    
        freeCellsCount = SIZE * SIZE - MINES;
    }    

    private void reveal(int row, int col) {
        if (!isValid(row, col) || revealed[row][col] || flagged[row][col] || gameOver) return;
    
        if (!firstMoveMade) {
            initializeBoard(row, col);
            firstMoveMade = true;
        }
    
        revealedCells++;
        revealed[row][col] = true;
        buttons[row][col].setEnabled(false);
    
        if (board[row][col] == -1) {
            buttons[row][col].setText("M");
            buttons[row][col].setBackground(Color.RED);
            toggleGameOver();
        } 
        else {
            buttons[row][col].setText(board[row][col] == 0 ? "" : String.valueOf(board[row][col]));
            buttons[row][col].setBackground(Color.LIGHT_GRAY);
            if (board[row][col] == 0) 
                for (int i = -1; i <= 1; i++) 
                    for (int j = -1; j <= 1; j++) 
                        reveal(row + i, col + j);
        }
    }

    // TOGGLERS
    private void togglePause(JButton pauseButton) {
        isPaused = !isPaused;

        if (isPaused) {
            pauseButton.setText("Resume");
            timer.stop();
            toggleGrid(false, false);
        } 
        else {
            pauseButton.setText("Pause");
            timer.start();
            toggleGrid(true, false);
        }
    }

    private void toggleFlag(int row, int col) {
        if (revealed[row][col]) return;

        if (flagged[row][col]) {
            flagged[row][col] = false;
            remainingFlags++;
        } 
        else if (remainingFlags > 0) {
            flagged[row][col] = true;
            remainingFlags--;
        }

        buttons[row][col].setText(flagged[row][col] ? "F" : "");
        flagLabel.setText("Flags: " + remainingFlags);
    }

    private void toggleGrid(boolean enabled, boolean reveal) {
        for (int row = 0; row < SIZE; row++) 
            for (int col = 0; col < SIZE; col++) {
                buttons[row][col].setEnabled(enabled && !revealed[row][col] && !gameOver);
                if (board[row][col] == -1 && reveal) {
                    buttons[row][col].setText("M");
                    buttons[row][col].setBackground(Color.RED);
                }
            }
    }

    private void toggleGameOver() {
        timer.stop();
        gameOver = true;
        pauseButton.setEnabled(false);
        saveButton.setEnabled(false);
        toggleGrid(false, true);

        JOptionPane.showMessageDialog(this, "Game Over!");
    }

    // VALIDATORS
    private boolean isWin() {
        if (gameOver) return false;

        if (revealedCells == freeCellsCount) {
            gameOver = true; // Mark the game as over to prevent future checks
            timer.stop();
            pauseButton.setEnabled(false); // Disable Pause button
            saveButton.setEnabled(false); // Disable Save and Exit button

            return true;
        }

        return false;
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    // SAVING AND LOADING
    private void save() {
        if (gameOver) { JOptionPane.showMessageDialog(this, "Cannot save the game after it's over!"); return; }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("minesweeper.save"))) {
            out.writeObject(this);
        } 
        catch (IOException e) { JOptionPane.showMessageDialog(this, "Failed to save the game!"); }
    }

    public static Minesweeper load() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("minesweeper.save"))) {
            Minesweeper loadedGame = (Minesweeper) in.readObject();
            loadedGame.postload();
            return loadedGame;
        } 
        catch (FileNotFoundException e) { JOptionPane.showMessageDialog(null, "No saved game found!"); } 
        catch (IOException | ClassNotFoundException e) { JOptionPane.showMessageDialog(null, "Failed to load saved game!"); }
        return null;
    }

    private void postload() {
        saveButton.addActionListener(e -> { save(); exit(); });
        pauseButton.addActionListener(e -> togglePause(pauseButton));
        exitButton.addActionListener(e -> exit());
        initializeTimer();
        
        for (int row = 0; row < SIZE; row++) 
            for (int col = 0; col < SIZE; col++) {
                addFontListener(buttons[row][col]);
                addMineListener(buttons[row][col], row, col);
            }
        
        setVisible(true);
    }

    // ETC
    private void addMineListener(JButton button, final int row, final int col) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver) return;
                if (SwingUtilities.isRightMouseButton(e)) toggleFlag(row, col);
                else if (SwingUtilities.isLeftMouseButton(e)) {
                    reveal(row, col);
                    if (isWin()) {
                        JOptionPane.showMessageDialog(Minesweeper.this, "Congratulations! You win!");
                        String playerName = JOptionPane.showInputDialog("Game Over! Enter your name:");
                        if (playerName != null && !playerName.trim().isEmpty())
                        Leaderboard.addEntry(playerName.trim(), elapsedTime);
                        JOptionPane.showMessageDialog(null, Leaderboard.displayLeaderboard());
                        gameOver = true;
                    }
                }
            }
        });
    }

    private void addFontListener(JButton button) {
        button.addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) {
            button.setFont(new Font("Courier New", Font.BOLD | Font.ITALIC, Math.max(2, Math.min(getWidth() / SIZE, getHeight() / SIZE) / 3)));
            button.setHorizontalAlignment(SwingConstants.CENTER);
            button.setVerticalAlignment(SwingConstants.CENTER);
        } });
    }

    // EXIT
    private void exit() {
        timer.stop();
        dispose();
        MainMenu mainMenu = new MainMenu();
        mainMenu.setVisible(true);
    }
}
