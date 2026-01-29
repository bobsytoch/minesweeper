import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {
    private Point lastWindowLocation = null;

    public MainMenu() {
        setSize(400, 300);
        setTitle("Main Menu");
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        ComponentAdapter fontSizeUpdater = new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { ((JButton) e.getComponent()).setFont(new Font("Arial", Font.BOLD, Math.max(2, Math.min(getWidth(), getHeight() / 3) / 4))); } };

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(e -> {
            try {
                int gridSize = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter grid size (e.g., 10):", "10"));
                int mines = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter number of mines:", "10"));
                
                if (gridSize < 4 || mines < 1 || mines >= gridSize * gridSize - 8) {
                    JOptionPane.showMessageDialog(this, "Invalid inputs. Please try again.");
                    return;
                }
                
                lastWindowLocation = getLocation();
                Minesweeper game = new Minesweeper(gridSize, mines);
                if (lastWindowLocation != null)
                    game.setLocation(lastWindowLocation);
                game.setVisible(true);
                dispose();
            } 
            catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid inputs. Please enter numbers."); }
        });
        newGameButton.addComponentListener(fontSizeUpdater);
        add(newGameButton);

        JButton resumeGameButton = new JButton("Resume Game");
        resumeGameButton.addActionListener(e -> {
            lastWindowLocation = getLocation();
            Minesweeper game = Minesweeper.load();
            if (game != null) {
                if (lastWindowLocation != null) game.setLocation(lastWindowLocation);
                game.setVisible(true);
                dispose();
            }
        });
        resumeGameButton.addComponentListener(fontSizeUpdater);
        add(resumeGameButton);

        JButton leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { JOptionPane.showMessageDialog(MainMenu.this, Leaderboard.displayLeaderboard(),"Leaderboard", JOptionPane.INFORMATION_MESSAGE); }
        });
        leaderboardButton.addComponentListener(fontSizeUpdater);
        add(leaderboardButton);

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));
        exitButton.addComponentListener(fontSizeUpdater);
        add(exitButton);
    }

    public static void main(String[] args) {
        MainMenu mainMenu = new MainMenu();
        mainMenu.setVisible(true);
    }
}
