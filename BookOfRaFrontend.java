import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Random;

public class BookOfRaFrontend extends JFrame {

    private static final int ROWS = 3;
    private static final int COLS = 5;
    private static final String[] SYMBOLS = {
            "📖 BUCH", "🤠 FORSCHER", "👑 PHARAO", "🪲 SKARABÄUS", "🦅 HORUS", "A", "K", "Q", "J", "10"
    };

    private final JLabel[][] gridLabels = new JLabel[ROWS][COLS];
    private final JLabel balanceLabel = new JLabel("Guthaben: 1000.00 €");
    private final JLabel winLabel = new JLabel("Gewinn: 0.00 €");
    private final JLabel betLabel = new JLabel("Einsatz: 1.00 €");
    private final JButton spinButton = new JButton("SPIN");
    private final JButton betMinusButton = new JButton("-");
    private final JButton betPlusButton = new JButton("+");

    private double balance = 1000.00;
    private double bet = 1.00;
    private final Random random = new Random();

    public BookOfRaFrontend() {
        setTitle("Book of Ra - Clone");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(28, 18, 10)); // Dunkles Ägypten-Braun

        initHeader();
        initReelGrid();
        initControls();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(45, 28, 15));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("BOOK OF RA");
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(new Color(218, 165, 32)); // Gold
        headerPanel.add(title);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initReelGrid() {
        JPanel gridPanel = new JPanel(new GridLayout(ROWS, COLS, 8, 8));
        gridPanel.setBackground(new Color(28, 18, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                JLabel cell = new JLabel(getRandomSymbol(), SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(new Color(245, 232, 199)); // Pergament-Optik
                cell.setForeground(new Color(40, 20, 5));
                cell.setFont(new Font("SansSerif", Font.BOLD, 16));
                cell.setBorder(new LineBorder(new Color(218, 165, 32), 3));
                gridLabels[r][c] = cell;
                gridPanel.add(cell);
            }
        }
        add(gridPanel, BorderLayout.CENTER);
    }

    private void initControls() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        controlPanel.setBackground(new Color(45, 28, 15));

        styleStatusLabel(balanceLabel);
        styleStatusLabel(winLabel);
        styleStatusLabel(betLabel);

        styleButton(betMinusButton, new Color(139, 69, 19));
        styleButton(betPlusButton, new Color(139, 69, 19));
        styleButton(spinButton, new Color(34, 139, 34));
        spinButton.setPreferredSize(new Dimension(130, 45));

        betMinusButton.addActionListener(e -> changeBet(-0.50));
        betPlusButton.addActionListener(e -> changeBet(0.50));
        spinButton.addActionListener(e -> startSpin());

        controlPanel.add(balanceLabel);
        controlPanel.add(betMinusButton);
        controlPanel.add(betLabel);
        controlPanel.add(betPlusButton);
        controlPanel.add(winLabel);
        controlPanel.add(spinButton);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void styleStatusLabel(JLabel label) {
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
    }

    private void changeBet(double delta) {
        double newBet = bet + delta;
        if (newBet >= 0.50 && newBet <= 50.00) {
            bet = newBet;
            betLabel.setText(String.format("Einsatz: %.2f €", bet));
        }
    }

    private void startSpin() {
        if (balance < bet) {
            JOptionPane.showMessageDialog(this, "Nicht genug Guthaben!", "Hinweis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        balance -= bet;
        balanceLabel.setText(String.format("Guthaben: %.2f €", balance));
        winLabel.setText("Gewinn: 0.00 €");
        spinButton.setEnabled(false);

        // Kurze Spin-Animation über Swing-Timer (15 Ticks à 60ms)
        final int[] ticks = {0};
        Timer timer = new Timer(60, e -> {
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    gridLabels[r][c].setText(getRandomSymbol());
                }
            }
            ticks[0]++;
            if (ticks[0] >= 15) {
                ((Timer) e.getSource()).stop();
                spinButton.setEnabled(true);
                onSpinFinished();
            }
        });
        timer.start();
    }

    private void onSpinFinished() {
        // HIER deine eigene Gewinnlinien- & Freispiel-Logik andocken!
        // Beispiel-Hook: aktuelle Symbole aus gridLabels[r][c].getText() auslesen
    }

    private String getRandomSymbol() {
        return SYMBOLS[random.nextInt(SYMBOLS.length)];
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookOfRaFrontend().setVisible(true));
    }
}