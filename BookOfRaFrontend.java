import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class BookOfRaFrontend extends JFrame {

    private final BookOfRaBackend engine = new BookOfRaBackend();

    private final JLabel[][] gridLabels = new JLabel[BookOfRaBackend.ROWS][BookOfRaBackend.COLS];
    private final JLabel balanceLabel = new JLabel();
    private final JLabel winLabel = new JLabel();
    private final JLabel betLabel = new JLabel();
    private final JLabel infoLabel = new JLabel("Bereit");
    private final JButton spinButton = new JButton("SPIN");
    private final JButton betMinusButton = new JButton("-");
    private final JButton betPlusButton = new JButton("+");

    public BookOfRaFrontend() {
        setTitle("Book of Ra - Frontend & Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(28, 18, 10));

        initHeader();
        initReelGrid();
        initControls();
        refreshHud(0.0);
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(45, 28, 15));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("BOOK OF RA", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(new Color(218, 165, 32));

        infoLabel.setForeground(new Color(245, 232, 199));
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(infoLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);
    }

    private void initReelGrid() {
        JPanel gridPanel = new JPanel(new GridLayout(BookOfRaBackend.ROWS, BookOfRaBackend.COLS, 8, 8));
        gridPanel.setBackground(new Color(28, 18, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        for (int r = 0; r < BookOfRaBackend.ROWS; r++) {
            for (int c = 0; c < BookOfRaBackend.COLS; c++) {
                JLabel cell = new JLabel(engine.getRandomSymbol().getLabel(), SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setBackground(new Color(245, 232, 199));
                cell.setForeground(new Color(40, 20, 5));
                cell.setFont(new Font("SansSerif", Font.BOLD, 15));
                cell.setBorder(new LineBorder(new Color(218, 165, 32), 3));
                gridLabels[r][c] = cell;
                gridPanel.add(cell);
            }
        }
        add(gridPanel, BorderLayout.CENTER);
    }

    private void initControls() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 15));
        controlPanel.setBackground(new Color(45, 28, 15));

        styleStatusLabel(balanceLabel);
        styleStatusLabel(winLabel);
        styleStatusLabel(betLabel);

        styleButton(betMinusButton, new Color(139, 69, 19));
        styleButton(betPlusButton, new Color(139, 69, 19));
        styleButton(spinButton, new Color(34, 139, 34));
        spinButton.setPreferredSize(new Dimension(130, 45));

        betMinusButton.addActionListener(e -> {
            engine.changeBet(-0.50);
            refreshHud(0.0);
        });
        betPlusButton.addActionListener(e -> {
            engine.changeBet(0.50);
            refreshHud(0.0);
        });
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

    private void startSpin() {
        if (!engine.canAffordBet()) {
            JOptionPane.showMessageDialog(this, "Nicht genug Guthaben!", "Hinweis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setControlsEnabled(false);
        BookOfRaBackend.SpinResult result = engine.spin();
        refreshHud(0.0);

        final int[] ticks = {0};
        Timer timer = new Timer(60, e -> {
            for (int r = 0; r < BookOfRaBackend.ROWS; r++) {
                for (int c = 0; c < BookOfRaBackend.COLS; c++) {
                    // Walzen nacheinander einfrieren
                    if (ticks[0] < 8 + c * 3) {
                        gridLabels[r][c].setText(engine.getRandomSymbol().getLabel());
                    } else {
                        gridLabels[r][c].setText(result.grid[r][c].getLabel());
                    }
                }
            }
            ticks[0]++;
            if (ticks[0] >= 20) {
                ((Timer) e.getSource()).stop();
                renderFinalGrid(result);
                refreshHud(result.totalWin);
                updateInfoText(result);
                setControlsEnabled(true);
            }
        });
        timer.start();
    }

    private void renderFinalGrid(BookOfRaBackend.SpinResult result) {
        for (int r = 0; r < BookOfRaBackend.ROWS; r++) {
            for (int c = 0; c < BookOfRaBackend.COLS; c++) {
                gridLabels[r][c].setText(result.grid[r][c].getLabel());
            }
        }
    }

    private void refreshHud(double lastWin) {
        balanceLabel.setText(String.format("Guthaben: %.2f €", engine.getBalance()));
        betLabel.setText(String.format("Einsatz: %.2f €", engine.getBet()));
        winLabel.setText(String.format("Gewinn: %.2f €", lastWin));
    }

    private void updateInfoText(BookOfRaBackend.SpinResult result) {
        StringBuilder sb = new StringBuilder();
        if (engine.getFreeSpinsRemaining() > 0) {
            sb.append("Freispiele übrig: ").append(engine.getFreeSpinsRemaining());
            if (engine.getSpecialSymbol() != null) {
                sb.append(" | Spezial: ").append(engine.getSpecialSymbol().getLabel());
            }
        } else {
            sb.append("Normaler Spielbetrieb");
        }
        if (!result.winDetails.isEmpty()) {
            sb.append("  ||  ").append(String.join(" | ", result.winDetails));
        }
        infoLabel.setText(sb.toString());
    }

    private void setControlsEnabled(boolean enabled) {
        spinButton.setEnabled(enabled);
        boolean allowBetChange = enabled && engine.getFreeSpinsRemaining() == 0;
        betMinusButton.setEnabled(allowBetChange);
        betPlusButton.setEnabled(allowBetChange);
    }

}