import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Random;

/**
 * Snake & Ladder Game (Swing)
 * - 10x10 board (100 cells) in serpentine numbering
 * - Human vs Human or Human vs Computer
 * - Exact roll required to finish
 * - Simple GUI with dice, status, reset
 *
 * Save as SnakeLadderGUI.java
 */
public class SnakeLadderGUI extends JFrame {
    private final JPanel boardPanel = new JPanel(new GridLayout(10, 10));
    private final JButton[][] cellButtons = new JButton[10][10];
    private final JLabel statusLabel = new JLabel("Welcome to Snakes & Ladders");
    private final JLabel diceLabel = new JLabel("Dice: - ");
    private final JButton rollButton = new JButton("Roll Dice");
    private final JButton resetButton = new JButton("Reset");
    private final JRadioButton hvhRadio = new JRadioButton("Human vs Human", true);
    private final JRadioButton hvcRadio = new JRadioButton("Human vs Computer");
    private final ButtonGroup modeGroup = new ButtonGroup();

    private final HashMap<Integer, Integer> snakes = new HashMap<>();
    private final HashMap<Integer, Integer> ladders = new HashMap<>();

    private final Random rand = new Random();

    // player positions (1..100). Start at 1 (or you may start at 0). We'll start at 1 as per some rules.
    private int p1Pos = 1;
    private int p2Pos = 1;
    private boolean p1Turn = true; // player1 starts
    private boolean gameOver = false;

    // colors for player markers
    private final Color p1Color = new Color(30, 144, 255); // DodgerBlue
    private final Color p2Color = new Color(220, 20, 60);  // Crimson

    public SnakeLadderGUI() {
        setTitle("Snake & Ladder");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 760);
        setLayout(new BorderLayout(8,8));
        initializeSnakesAndLadders();
        buildBoard();
        buildControlPanel();
        resetGame();
        setLocationRelativeTo(null);
    }

    private void buildBoard() {
        boardPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        // create buttons but leave text; we'll label with numbers
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                JButton b = new JButton();
                b.setMargin(new Insets(2,2,2,2));
                b.setFocusable(false);
                b.setBackground(Color.WHITE);
                b.setOpaque(true);
                b.setFont(new Font("Monospaced", Font.PLAIN, 11));
                cellButtons[r][c] = b;
                boardPanel.add(b);
            }
        }
        add(boardPanel, BorderLayout.CENTER);
        // Number the board in serpentine pattern
        updateBoardNumbers();
    }

    private void updateBoardNumbers() {
        // Map 1..100 to grid buttons in serpentine sequence
        int num = 100;
        for (int row = 0; row < 10; row++) {
            int displayRow = row; // top row is 0 representing numbers 100..91
            boolean leftToRight = (row % 2 == 0); // even rows (from top) left-to-right? We'll compute carefully
            // But simpler: serpentine when counting from 100 to 1: for row 0 (top), left-to-right should be false because 100..91 go left->right?
            // We'll create the standard visual: top row starts at 100 on left moving rightwards to 91 if serpentine reversed per row below.
            // Implement a mapping that visually looks right: For simplicity, place numbers from left to right decreasing for even rows.
            // We'll compute column order depending on row parity.
            int rowIndexFromTop = row;
            boolean leftInc = true; // compute actual layout so it looks like typical board
            // Classic board usually: bottom row left->right 1..10, next row right->left 11..20, etc.
            // Since our grid is top-to-bottom (0..9), we can derive by computing for visual clarity:
            int rowFromBottom = 9 - rowIndexFromTop;
            leftInc = (rowFromBottom % 2 == 0); // bottom row left->right, next row right->left, ...
            if (leftInc) {
                for (int col = 0; col < 10; col++) {
                    cellButtons[row][col].setText(String.valueOf(num--));
                }
            } else {
                for (int col = 9; col >= 0; col--) {
                    cellButtons[row][col].setText(String.valueOf(num--));
                }
            }
        }
    }

    private void buildControlPanel() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Mode selection
        modeGroup.add(hvhRadio);
        modeGroup.add(hvcRadio);
        JPanel modePanel = new JPanel(new GridLayout(2,1));
        modePanel.setBorder(BorderFactory.createTitledBorder("Mode"));
        modePanel.add(hvhRadio);
        modePanel.add(hvcRadio);
        right.add(modePanel);

        // Status and dice
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        diceLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel statusPanel = new JPanel(new GridLayout(2,1,4,4));
        statusPanel.setBorder(BorderFactory.createTitledBorder("Game"));
        statusPanel.add(statusLabel);
        statusPanel.add(diceLabel);
        right.add(Box.createVerticalStrut(10));
        right.add(statusPanel);

        // Buttons
        rollButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        rollButton.addActionListener(e -> {
            if (!gameOver) playerRoll();
        });

        resetButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        resetButton.addActionListener(e -> resetGame());

        JPanel buttonsPanel = new JPanel(new GridLayout(2,1,6,6));
        buttonsPanel.add(rollButton);
        buttonsPanel.add(resetButton);
        right.add(Box.createVerticalStrut(10));
        right.add(buttonsPanel);

        // small instructions
        JTextArea info = new JTextArea(
                "Rules:\n- Exact roll required to reach 100.\n- Snakes and ladders are automatic.\n- If playing vs Computer, computer moves automatically.");
        info.setEditable(false);
        info.setBackground(right.getBackground());
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        right.add(Box.createVerticalStrut(10));
        right.add(info);

        add(right, BorderLayout.EAST);
    }

    private void initializeSnakesAndLadders() {
        // Some sample snakes (head -> tail)
        snakes.put(99, 54);
        snakes.put(95, 72);
        snakes.put(89, 68);
        snakes.put(75, 47);
        snakes.put(62, 19);
        snakes.put(52, 42);
        snakes.put(48, 26);
        snakes.put(36, 6);

        // Some sample ladders (start -> end)
        ladders.put(2, 38);
        ladders.put(7, 14);
        ladders.put(8, 31);
        ladders.put(15, 26);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44); // note: also used as snake in some variants; keep distinct
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(78, 98);
        ladders.put(87, 94);
        // You can edit these maps to change layout.
    }

    private void resetGame() {
        p1Pos = 1;
        p2Pos = 1;
        p1Turn = true;
        gameOver = false;
        diceLabel.setText("Dice: - ");
        statusLabel.setText("Player 1's turn (Blue)");
        // clear markers and paint players
        refreshMarkers();
        rollButton.setEnabled(true);
    }

    private void refreshMarkers() {
        // Clear backgrounds first
        for (int r=0;r<10;r++) for (int c=0;c<10;c++) {
            cellButtons[r][c].setIcon(null);
            // reset border & text color for numbers
            cellButtons[r][c].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            cellButtons[r][c].setHorizontalTextPosition(SwingConstants.CENTER);
            cellButtons[r][c].setVerticalTextPosition(SwingConstants.TOP);
            cellButtons[r][c].setForeground(Color.BLACK);
        }
        // Place player1 marker (draw small colored dot using icon)
        placeMarkerOnCell(p1Pos, 1);
        placeMarkerOnCell(p2Pos, 2);
    }

    // helper to create a colored circle icon for player indicator
    private Icon makePlayerIcon(Color color) {
        int size = 18;
        Image img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = (Graphics2D) img.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.fillOval(0, 0, size-1, size-1);
        g.setColor(Color.DARK_GRAY);
        g.drawOval(0,0,size-1,size-1);
        g.dispose();
        return new ImageIcon(img);
    }

    private void placeMarkerOnCell(int position, int player) {
        if (position < 1 || position > 100) return;
        // compute row/col from position using serpentine mapping used in updateBoardNumbers()
        // We created numbers top-down, so find the button whose text equals position
        for (int r=0;r<10;r++) {
            for (int c=0;c<10;c++) {
                String txt = cellButtons[r][c].getText();
                if (txt != null && txt.equals(String.valueOf(position))) {
                    // If both players on same cell, show small combined indicator by setting text color / border
                    if (player == 1) {
                        // if other player present, paint split border
                        if (p2Pos == position) {
                            // both: paint half-border effect by changing font color and border
                            cellButtons[r][c].setBorder(BorderFactory.createMatteBorder(3,3,3,3, Color.MAGENTA));
                            cellButtons[r][c].setForeground(Color.MAGENTA);
                        } else {
                            cellButtons[r][c].setIcon(makePlayerIcon(p1Color));
                        }
                    } else {
                        if (p1Pos == position) {
                            cellButtons[r][c].setBorder(BorderFactory.createMatteBorder(3,3,3,3, Color.MAGENTA));
                            cellButtons[r][c].setForeground(Color.MAGENTA);
                        } else {
                            cellButtons[r][c].setIcon(makePlayerIcon(p2Color));
                        }
                    }
                    return;
                }
            }
        }
    }

    private void playerRoll() {
        // Human initiated roll (only valid when it's human's turn)
        if (gameOver) return;

        // If it's computer mode and it's computer's turn, ignore button
        if (!hvhRadio.isSelected() && !p1Turn) {
            return;
        }

        int dice = rand.nextInt(6) + 1;
        diceLabel.setText("Dice: " + dice);
        performMove((p1Turn ? 1 : 2), dice);

        // after human move, if playing vs computer and not game over, schedule computer move
        if (!hvhRadio.isSelected() && !gameOver) {
            // if it's now computer's turn (p1Turn == false), schedule its roll after 800ms
            if (!p1Turn) {
                rollButton.setEnabled(false);
                Timer t = new Timer(800, evt -> {
                    aiTurn();
                    rollButton.setEnabled(true);
                });
                t.setRepeats(false);
                t.start();
            }
        }
    }

    private void aiTurn() {
        if (gameOver) return;
        // Simple AI: roll dice randomly and move (no strategy)
        int dice = rand.nextInt(6) + 1;
        diceLabel.setText("Dice (AI): " + dice);
        performMove(2, dice);
    }

    private void performMove(int player, int dice) {
        if (gameOver) return;
        // determine pos reference
        int pos = (player == 1) ? p1Pos : p2Pos;
        int newPos = pos + dice;
        // Exact finish required
        if (newPos > 100) {
            // stay in place
            statusLabel.setText("Need exact roll to reach 100. " + (p1Turn ? "Player 1's" : "Player 2's") + " turn continues.");
            // no change of turn? typically turn passes after roll even if over; we'll pass turn.
            p1Turn = !p1Turn;
            refreshMarkers();
            return;
        }
        // move
        pos = newPos;
        // check ladder
        if (ladders.containsKey(pos)) {
            int dest = ladders.get(pos);
            pos = dest;
            // show a message briefly
            JOptionPane.showMessageDialog(this, (player==1? "Player 1":"Player 2") + " climbed a ladder to " + pos + "!");
        }
        // check snake
        if (snakes.containsKey(pos)) {
            int dest = snakes.get(pos);
            pos = dest;
            JOptionPane.showMessageDialog(this, (player==1? "Player 1":"Player 2") + " bitten by a snake to " + pos + "!");
        }
        // save back
        if (player == 1) p1Pos = pos; else p2Pos = pos;

        refreshMarkers();

        // check win
        if (pos == 100) {
            gameOver = true;
            statusLabel.setText((player==1? "Player 1 (Blue)":"Player 2 (Red)") + " wins!");
            JOptionPane.showMessageDialog(this, (player==1? "Player 1 (Blue)":"Player 2 (Red)") + " wins! Congratulations!");
            rollButton.setEnabled(false);
            return;
        }

        // switch turn
        p1Turn = !p1Turn;
        if (!gameOver) {
            String next = p1Turn ? "Player 1's turn (Blue)" : "Player 2's turn (Red)";
            if (!hvhRadio.isSelected() && !p1Turn) next = "Computer's turn";
            statusLabel.setText(next);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SnakeLadderGUI gui = new SnakeLadderGUI();
            gui.setVisible(true);
        });
    }
}