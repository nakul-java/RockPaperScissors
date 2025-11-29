import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class RockPaperScissorsGUI extends JFrame {
    enum Move {ROCK, PAPER, SCISSORS}

    private final Random rand = new Random();

    // UI components
    private final JLabel titleLabel = new JLabel("Rock • Paper • Scissors");
    private final JLabel statusLabel = new JLabel("Choose your move", SwingConstants.CENTER);
    private final JLabel playerMoveLabel = new JLabel("You: —", SwingConstants.CENTER);
    private final JLabel compMoveLabel = new JLabel("Computer: —", SwingConstants.CENTER);
    private final JLabel scoreLabel = new JLabel("You 0 : 0 Computer", SwingConstants.CENTER);
    private final JButton rockBtn = new JButton("👊\nROCK");
    private final JButton paperBtn = new JButton("✋\nPAPER");
    private final JButton scissorsBtn = new JButton("✌️\nSCISSORS");
    private final JButton resetBtn = new JButton("Reset");
    private final JComboBox<String> bestOfBox = new JComboBox<>(new String[]{"3", "5", "7"});

    private int playerScore = 0;
    private int compScore = 0;
    private int neededToWin = 2; // default best of 3

    public RockPaperScissorsGUI() {
        setTitle("Rock Paper Scissors - GUI");
        setSize(520, 380);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        // Root panel with padding and background
        JPanel root = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // subtle gradient background
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = new Color(18, 32, 78); // deep blue
                Color c2 = new Color(29, 131, 72); // greenish
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(root);

        // Title
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(titleLabel, BorderLayout.NORTH);

        // Center panel for moves and status
        JPanel center = new JPanel(new GridLayout(3, 1, 8, 8));
        center.setOpaque(false);

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        statusLabel.setForeground(Color.WHITE);
        center.add(statusLabel);

        JPanel movesPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        movesPanel.setOpaque(false);

        playerMoveLabel.setOpaque(true);
        playerMoveLabel.setBackground(new Color(255, 255, 255, 160));
        playerMoveLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        playerMoveLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        compMoveLabel.setOpaque(true);
        compMoveLabel.setBackground(new Color(255, 255, 255, 160));
        compMoveLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        compMoveLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        movesPanel.add(playerMoveLabel);
        movesPanel.add(compMoveLabel);
        center.add(movesPanel);

        scoreLabel.setOpaque(true);
        scoreLabel.setBackground(new Color(255, 255, 255, 200));
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        scoreLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        center.add(scoreLabel);

        root.add(center, BorderLayout.CENTER);

        // Bottom panel with controls
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        buttonsPanel.setOpaque(false);
        styleMoveButton(rockBtn);
        styleMoveButton(paperBtn);
        styleMoveButton(scissorsBtn);

        buttonsPanel.add(rockBtn);
        buttonsPanel.add(paperBtn);
        buttonsPanel.add(scissorsBtn);

        bottom.add(buttonsPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setOpaque(false);
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

        controlPanel.add(new JLabel("Best of:"));
        bestOfBox.setSelectedIndex(0);
        controlPanel.add(bestOfBox);
        controlPanel.add(resetBtn);

        bottom.add(controlPanel, BorderLayout.SOUTH);

        root.add(bottom, BorderLayout.SOUTH);

        // Listeners
        rockBtn.addActionListener(e -> playerMove(Move.ROCK));
        paperBtn.addActionListener(e -> playerMove(Move.PAPER));
        scissorsBtn.addActionListener(e -> playerMove(Move.SCISSORS));

        bestOfBox.addActionListener(e -> {
            int best = Integer.parseInt((String) bestOfBox.getSelectedItem());
            neededToWin = (best / 2) + 1;
            resetScores();
        });

        resetBtn.addActionListener(e -> resetScores());

        // initial states
        resetScores();
    }

    private void styleMoveButton(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 180), 2, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        btn.setBackground(new Color(255, 255, 255, 200));
        btn.setOpaque(true);
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
    }

    private void playerMove(Move move) {
        // Disable buttons briefly while animating
        setMovesEnabled(false);
        statusLabel.setText("Rock... Paper... Scissors... Shoot!");

        // Short shake animation using a Timer before revealing
        Timer timer = new Timer(350, null);
        timer.addActionListener(new ActionListener() {
            private int ticks = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                ticks++;
                if (ticks >= 2) {
                    timer.stop();
                    Move comp = Move.values()[rand.nextInt(3)];
                    showRoundResult(move, comp);
                    setMovesEnabled(true);
                } else {
                    // small visual pulse
                    statusLabel.setText(ticks % 2 == 0 ? "Rock..." : "Paper...");
                }
            }
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    private void showRoundResult(Move player, Move comp) {
        playerMoveLabel.setText("You: " + emojiFor(player) + " " + capitalize(player.name()));
        compMoveLabel.setText("Computer: " + emojiFor(comp) + " " + capitalize(comp.name()));

        int res = determineWinner(player, comp);
        if (res > 0) {
            playerScore++;
            statusLabel.setText("You win this round!");
            flashLabel(playerMoveLabel, new Color(46, 204, 113));
        } else if (res < 0) {
            compScore++;
            statusLabel.setText("Computer wins this round.");
            flashLabel(compMoveLabel, new Color(231, 76, 60));
        } else {
            statusLabel.setText("It's a tie! Try again.");
            flashLabel(scoreLabel, new Color(241, 196, 15));
        }

        scoreLabel.setText(String.format("You %d : %d Computer", playerScore, compScore));

        // Check match winner
        if (playerScore >= neededToWin || compScore >= neededToWin) {
            String msg;
            if (playerScore > compScore) {
                msg = "🎉 You won the match! Congratulations!";
            } else {
                msg = "💻 Computer won the match. Try again!";
            }
            int opt = JOptionPane.showOptionDialog(this, msg + "\nPlay again?", "Match Over",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, null, null);
            if (opt == JOptionPane.YES_OPTION) {
                resetScores();
            } else {
                statusLabel.setText("Choose your move");
                setMovesEnabled(false);
            }
        }
    }

    private void setMovesEnabled(boolean enabled) {
        rockBtn.setEnabled(enabled);
        paperBtn.setEnabled(enabled);
        scissorsBtn.setEnabled(enabled);
    }

    private void flashLabel(JLabel lbl, Color flashColor) {
        Color original = lbl.getBackground();
        lbl.setOpaque(true);
        Timer t = new Timer(120, null);
        t.addActionListener(new ActionListener() {
            private int step = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                step++;
                if (step % 2 == 0) lbl.setBackground(original);
                else lbl.setBackground(flashColor);

                if (step >= 4) t.stop();
            }
        });
        t.setInitialDelay(0);
        t.start();
    }

    private void resetScores() {
        playerScore = 0;
        compScore = 0;
        playerMoveLabel.setText("You: —");
        compMoveLabel.setText("Computer: —");
        scoreLabel.setText(String.format("You %d : %d Computer", playerScore, compScore));
        statusLabel.setText("Choose your move");
        setMovesEnabled(true);
    }

    private int determineWinner(Move p, Move c) {
        if (p == c) return 0;
        switch (p) {
            case ROCK:
                return (c == Move.SCISSORS) ? 1 : -1;
            case PAPER:
                return (c == Move.ROCK) ? 1 : -1;
            case SCISSORS:
                return (c == Move.PAPER) ? 1 : -1;
            default:
                return 0;
        }
    }

    private String emojiFor(Move m) {
        switch (m) {
            case ROCK:
                return "👊";
            case PAPER:
                return "✋";
            case SCISSORS:
                return "✌️";
            default:
                return "";
        }
    }

    private String capitalize(String s) {
        String lower = s.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public static void main(String[] args) {
        // Use system look and feel for modern appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            RockPaperScissorsGUI gui = new RockPaperScissorsGUI();
            gui.setVisible(true);
        });
    }
}
