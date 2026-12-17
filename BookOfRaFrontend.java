import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class BookOfRaFrontend extends JFrame {
    /* Variables */

    private static final Color colorBlack = new Color(28, 18, 10);
    private static final Color colorBrown = new Color(45, 28, 15);
    private static final Color colorGold = new Color(218, 165, 32);
    private static final Color colorCream = new Color(245, 232, 199);
    private static final Color colorDarkBrown = new Color(40, 20, 5);
    private static final Color colorLightBrown = new Color(139, 69, 19);
    private static final Color colorGreen = new Color(34, 139, 34);

    private static final double betIncreaseAmount = 0.50;
    private static final int spinTime = 60; //in MS
    private static final int minNumberOfSpins = 8;
    private static final int gapBetweenEachCollumSpin = 3;
    private static final int amountOfTicksPerSpin = 20;

    private final BookOfRaBackend backend = new BookOfRaBackend();

    private final JLabel[][] mainSpinningGrid = new JLabel[BookOfRaBackend.ROWS][BookOfRaBackend.COLS];
    private final JLabel balanceLabel = new JLabel();
    private final JLabel winLabel = new JLabel();
    private final JLabel betLabel = new JLabel();
    private final JLabel infoLabel = new JLabel("Bereit", SwingConstants.CENTER);

    private final JButton spinButton = new JButton("SPIN");
    private final JButton betMinusButton = new JButton("-");
    private final JButton betPlusButton = new JButton("+");

    private final Font infoFont = new Font("SansSerif", Font.ITALIC, 13);
    private final Font titleFont = new Font("Serif", Font.BOLD, 36);
    private final Font hudFont = new Font("SansSerif", Font.BOLD, 15);
    private final Font symbolFont = new Font("SansSerif", Font.BOLD, 18);

    private double lastWin = 0.0;

    public BookOfRaFrontend() {
        /*Constructor*/

        super("Book of Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 550));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBackground(colorBlack);
        setContentPane(rootPanel);

        initHeader(rootPanel);
        initReelGrid(rootPanel);
        initControls(rootPanel);
        refreshHud();
    }

    private void initHeader(JPanel rootPanel) {
        /*initializes the Header in Book of Java in which the following components are added:
        * -Title
        * -Label in which the current state of the game is displayed*/

        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setBackground(colorBrown);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("BOOK OF RA", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(colorGold);

        infoLabel.setForeground(colorCream);
        infoLabel.setFont(infoFont);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(infoLabel, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);
    }

    private void initReelGrid(JPanel rootPanel) {
        /*initializes a grid in which SymbolCells are added*/

        JPanel gridPanel = new JPanel(new GridLayout(BookOfRaBackend.ROWS, BookOfRaBackend.COLS, 8, 8));
        gridPanel.setBackground(colorBlack);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        for (int row = 0; row < BookOfRaBackend.ROWS; row++) {
            for (int column = 0; column < BookOfRaBackend.COLS; column++) {
                JLabel cell = createSymbolCell(backend.getRandomSymbol().getLabel());
                mainSpinningGrid[row][column] = cell;
                gridPanel.add(cell);
            }
        }
        rootPanel.add(gridPanel, BorderLayout.CENTER);
    }

    private JLabel createSymbolCell(String text) {
        /*creates a cell in the grid in which a random symbol is displayed*/

        JLabel cell = new JLabel(text, SwingConstants.CENTER);
        cell.setOpaque(true);
        cell.setBackground(colorCream);
        cell.setForeground(colorDarkBrown);
        cell.setFont(symbolFont);
        cell.setBorder(new LineBorder(colorGold, 3));
        return cell;
    }

    private void initControls(JPanel rootPanel) {
        /*creates a footer in which the control elements are displayed f.ex. the spin button*/

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 15));
        controlPanel.setBackground(colorBrown);

        styleStatusLabel(balanceLabel);
        styleStatusLabel(winLabel);
        styleStatusLabel(betLabel);

        styleButton(betMinusButton, colorLightBrown);
        styleButton(betPlusButton, colorLightBrown);
        styleButton(spinButton, colorGreen);
        spinButton.setPreferredSize(new Dimension(130, 45));

        bindBetButton(betMinusButton, -betIncreaseAmount);
        bindBetButton(betPlusButton, betIncreaseAmount);
        spinButton.addActionListener(e -> startSpin());

        controlPanel.add(balanceLabel);
        controlPanel.add(betMinusButton);
        controlPanel.add(betLabel);
        controlPanel.add(betPlusButton);
        controlPanel.add(winLabel);
        controlPanel.add(spinButton);

        rootPanel.add(controlPanel, BorderLayout.SOUTH);
    }

    private void bindBetButton(JButton button, double delta) {
        /*binds an action listener to the bet button*/

        button.addActionListener(e -> {
            backend.changeBet(delta);
            refreshHud();
        });
    }

    private void styleStatusLabel(JLabel label) {
        /*styles the description labels of the buttons in the footer.*/

        label.setForeground(Color.WHITE);
        label.setFont(hudFont);
    }

    private void styleButton(JButton button, Color background) {
        /*styles the buttons in the footer*/

        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(hudFont);
        button.setFocusPainted(false);
    }

    private void startSpin() {
        /*does one spin cycle in the ui*/

        if (!backend.canAffordBet()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nicht genug Guthaben!",
                    "Hinweis",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        setControlsEnabled(false);
        lastWin = 0.0;
        refreshHud();

        BookOfRaBackend.SpinResult result = backend.spin();
        final int[] tick = {0};

        Timer timer = new Timer(spinTime, e -> {
            updateSpinningGrid(tick[0], result);
            tick[0]++;

            if (tick[0] >= amountOfTicksPerSpin) {
                ((Timer) e.getSource()).stop();
                onSpinFinished(result);
            }
        });
        timer.start();
    }

    private void updateSpinningGrid(int currentTick, BookOfRaBackend.SpinResult result) {
        /*positions random texts in the grid until the spin stops. Then it places the final symbol*/

        for (int row = 0; row < BookOfRaBackend.ROWS; row++) {
            for (int column = 0; column < BookOfRaBackend.COLS; column++) {
                String text;
                if (isColumnSpinning(currentTick, column)) {
                    text = backend.getRandomSymbol().getLabel();
                } else {
                    text = result.grid[row][column].getLabel();
                }
                mainSpinningGrid[row][column].setText(text);
            }
        }
    }

    private boolean isColumnSpinning(int currentTick, int column) {
        return currentTick < minNumberOfSpins + column * gapBetweenEachCollumSpin;
    }

    private void onSpinFinished(BookOfRaBackend.SpinResult result) {
        /*updates text field in header when the spin is finished*/

        renderGrid(result.grid);
        lastWin = result.totalWin;
        refreshHud();
        updateInfoText(result);
        setControlsEnabled(true);
    }

    private void renderGrid(Object[][] grid) {
        /*puts the values of the grind from the backend into the frontend*/

        for (int row = 0; row < BookOfRaBackend.ROWS; row++) {
            for (int column = 0; column < BookOfRaBackend.COLS; column++) {
                mainSpinningGrid[row][column].setText(String.valueOf(grid[row][column]));
            }
        }
    }

    private void refreshHud() {
        /*puts the values of the footer from the backend into the frontend*/

        balanceLabel.setText(String.format("Guthaben: %.2f €", backend.getBalance()));
        betLabel.setText(String.format("Einsatz: %.2f €", backend.getBet()));
        winLabel.setText(String.format("Gewinn: %.2f €", lastWin));
    }

    private void updateInfoText(BookOfRaBackend.SpinResult result) {
        /*puts the values of the header from the backend into the frontend*/

        StringBuilder sb = new StringBuilder();
        if (backend.getFreeSpinsRemaining() > 0) {
            sb.append("Freispiele übrig: ").append(backend.getFreeSpinsRemaining());
            if (backend.getSpecialSymbol() != null) {
                sb.append(" | Spezial: ").append(backend.getSpecialSymbol().getLabel());
            }
        } else {
            sb.append("Normaler Spielbetrieb");
        }

        if (result.winDetails != null && !result.winDetails.isEmpty()) {
            sb.append("  ||  ").append(String.join(" | ", result.winDetails));
        }
        infoLabel.setText(sb.toString());
    }

    private void setControlsEnabled(boolean enabled) {
        /*enables or disables the option for the user to make changes on the bet or do a spin*/
        spinButton.setEnabled(enabled);
        boolean allowBetChange = enabled && backend.getFreeSpinsRemaining() == 0;
        betMinusButton.setEnabled(allowBetChange);
        betPlusButton.setEnabled(allowBetChange);
    }
}