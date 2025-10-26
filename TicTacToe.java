import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TicTacToe extends JFrame implements ActionListener {
    private GlowButton[] buttons = new GlowButton[9];
    private String currentPlayer = "X";
    private JLabel statusLabel;
    private JButton resetButton;

    // ✨ Futuristic Theme Colors
    private final Color bgMain = new Color(20, 25, 35);       // main background
    private final Color boardColor = new Color(35, 40, 55);   // board background
    private final Color borderColor = new Color(220, 220, 220); // white-silver border
    private final Color neonOrange = new Color(255, 100, 20);   // fire glow
    private final Color neonBlue = new Color(0, 190, 255);      // lightning glow
    private final Font fontMain = new Font("Orbitron", Font.BOLD, 28);
    private final Font fontCell = new Font("Consolas", Font.BOLD, 56);

    public TicTacToe() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bgMain);

        // 🧠 Title
        JLabel title = new JLabel("- - - TIC TAC TOE - - -", SwingConstants.CENTER);
        title.setFont(fontMain);
        title.setForeground(neonBlue);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // 🎮 Board
        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 6, 6));
        boardPanel.setBackground(boardColor);
        boardPanel.setBorder(BorderFactory.createLineBorder(borderColor, 3));

        for (int i = 0; i < 9; i++) {
            buttons[i] = new GlowButton("");
            buttons[i].setFont(fontCell);
            buttons[i].setFocusPainted(false);
            buttons[i].setBackground(new Color(25, 25, 35));
            buttons[i].setBorder(BorderFactory.createLineBorder(borderColor, 2));
            buttons[i].addActionListener(this);
            buttons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            boardPanel.add(buttons[i]);
        }
        add(boardPanel, BorderLayout.CENTER);

        // 🧩 Status & Restart Panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(bgMain);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("PLAYER X'S TURN", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Consolas", Font.PLAIN, 18));
        statusLabel.setForeground(Color.WHITE);

        resetButton = new JButton("RESTART");
        resetButton.setFont(new Font("Consolas", Font.BOLD, 16));
        resetButton.setBackground(new Color(35, 35, 45));
        resetButton.setForeground(neonBlue);
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createLineBorder(neonBlue, 2));
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetButton.addActionListener(e -> resetBoard());

        bottomPanel.add(statusLabel, BorderLayout.CENTER);
        bottomPanel.add(resetButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // optional subtle glow behind window
        getRootPane().setBorder(BorderFactory.createLineBorder(neonBlue, 3));

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        GlowButton btn = (GlowButton) e.getSource();

        if (btn.getText().equals("")) {
            btn.setText(currentPlayer);
            if (currentPlayer.equals("X")) {
                btn.setGlowColor(neonOrange);
            } else {
                btn.setGlowColor(neonBlue);
            }

            if (checkWinner()) {
                JOptionPane.showMessageDialog(this, "🏆 PLAYER " + currentPlayer + " WINS!");
                resetBoard();
                return;
            } else if (isBoardFull()) {
                JOptionPane.showMessageDialog(this, "🤝 DRAW!");
                resetBoard();
                return;
            }

            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
            statusLabel.setText("PLAYER " + currentPlayer + "'S TURN");
        }
    }

    private boolean checkWinner() {
        int[][] wins = {
            {0,1,2},{3,4,5},{6,7,8},
            {0,3,6},{1,4,7},{2,5,8},
            {0,4,8},{2,4,6}
        };
        for (int[] combo : wins) {
            if (!buttons[combo[0]].getText().equals("") &&
                buttons[combo[0]].getText().equals(buttons[combo[1]].getText()) &&
                buttons[combo[1]].getText().equals(buttons[combo[2]].getText())) {
                for (int i : combo)
                    buttons[i].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                return true;
            }
        }
        return false;
    }

    private boolean isBoardFull() {
        for (GlowButton btn : buttons)
            if (btn.getText().equals("")) return false;
        return true;
    }

    private void resetBoard() {
        for (GlowButton btn : buttons) {
            btn.setText("");
            btn.setGlowColor(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(borderColor, 2));
        }
        currentPlayer = "X";
        statusLabel.setText("PLAYER X'S TURN");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}
        new TicTacToe();
    }
}

/**
 * 🔮 Custom glowing button
 */
class GlowButton extends JButton {
    private Color glowColor = Color.WHITE;

    public GlowButton(String text) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
    }

    public void setGlowColor(Color c) {
        this.glowColor = c;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setFont(getFont());
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 5;

            // Multi-layer glow
            for (int i = 8; i >= 1; i--) {
                g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 15));
                g2.drawString(getText(), x - i / 3, y + i / 3);
            }

            g2.setColor(glowColor);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }
}
