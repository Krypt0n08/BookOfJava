import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BookOfRaBackend {

    public static final int ROWS = 3;
    public static final int COLS = 5;

    // Klassische Gewinnlinien (Zeilen-Indizes 0..2 für Spalten 0..4)
    private static final int[][] PAYLINES = {
            {1, 1, 1, 1, 1}, // Mitte
            {0, 0, 0, 0, 0}, // Oben
            {2, 2, 2, 2, 2}, // Unten
            {0, 1, 2, 1, 0}, // V-Linie
            {2, 1, 0, 1, 2}  // Umgekehrte V-Linie
    };

    public static class SpinResult {
        public final Symbol[][] grid;
        public final double totalWin;
        public final int booksCount;
        public final int freeSpinsAwarded;
        public final Symbol specialSymbol;
        public final List<String> winDetails;

        public SpinResult(
                Symbol[][] grid,
                double totalWin,
                int booksCount,
                int freeSpinsAwarded,
                Symbol specialSymbol,
                List<String> winDetails
        ) {
            this.grid = grid;
            this.totalWin = totalWin;
            this.booksCount = booksCount;
            this.freeSpinsAwarded = freeSpinsAwarded;
            this.specialSymbol = specialSymbol;
            this.winDetails = winDetails;
        }
    }

    private final Random random = new Random();
    private double balance = 1000.00;
    private double bet = 1.00;
    private int freeSpinsRemaining = 0;
    private Symbol specialSymbol = null;

    public double getBalance() {
        return balance;
    }

    public double getBet() {
        return bet;
    }

    public int getFreeSpinsRemaining() {
        return freeSpinsRemaining;
    }

    public Symbol getSpecialSymbol() {
        return specialSymbol;
    }

    public boolean canAffordBet() {
        return freeSpinsRemaining > 0 || balance >= bet;
    }

    public void changeBet(double delta) {
        if (freeSpinsRemaining > 0) {
            return; // Einsatz während Freispielen fixiert
        }
        double updated = Math.round((bet + delta) * 100.0) / 100.0;
        if (updated >= 0.50 && updated <= 50.00) {
            bet = updated;
        }
    }

    public Symbol getRandomSymbol() {
        Symbol[] values = Symbol.values();
        return values[random.nextInt(values.length)];
    }

    public SpinResult spin() {
        boolean isFreeSpin = freeSpinsRemaining > 0;
        if (!isFreeSpin) {
            balance -= bet;
        } else {
            freeSpinsRemaining--;
        }

        Symbol[][] grid = generateGrid();
        List<String> winDetails = new ArrayList<>();
        double totalWin = 0.0;

        // 1. Reguläre Gewinnlinien auswerten (Buch wirkt als Wild)
        for (int lineIdx = 0; lineIdx < PAYLINES.length; lineIdx++) {
            int[] line = PAYLINES[lineIdx];
            Symbol target = findBaseSymbol(line, grid);
            if (target == null) {
                continue;
            }

            int matchCount = 0;
            for (int col = 0; col < COLS; col++) {
                Symbol current = grid[line[col]][col];
                if (current == target || current.isBook()) {
                    matchCount++;
                } else {
                    break;
                }
            }

            int multiplier = target.getPayoutMultiplier(matchCount);
            if (multiplier > 0) {
                double lineWin = bet * multiplier;
                totalWin += lineWin;
                winDetails.add(String.format("Linie %d: %dx %s (+%.2f €)", lineIdx + 1, matchCount, target.getLabel(), lineWin));
            }
        }

        // 2. Bücher zählen & ggf. Freispiele auslösen
        int booksCount = countBooks(grid);
        int freeSpinsAwarded = 0;
        if (booksCount >= 3) {
            freeSpinsAwarded = 10;
            freeSpinsRemaining += freeSpinsAwarded;
            if (specialSymbol == null) {
                specialSymbol = pickRandomSpecialSymbol();
            }
            winDetails.add(String.format("Freispiele: %dx Buch -> +%d Freispiele (Spezial: %s)",
                    booksCount, freeSpinsAwarded, specialSymbol.getLabel()));
        }

        // 3. Im Freispielmodus: Expandierendes Spezial-Symbol prüfen
        if (isFreeSpin && specialSymbol != null) {
            int colsWithSpecial = 0;
            for (int col = 0; col < COLS; col++) {
                for (int row = 0; row < ROWS; row++) {
                    if (grid[row][col] == specialSymbol) {
                        colsWithSpecial++;
                        break;
                    }
                }
            }
            int specialMult = specialSymbol.getPayoutMultiplier(colsWithSpecial);
            if (specialMult > 0) {
                double specialWin = bet * specialMult * PAYLINES.length;
                totalWin += specialWin;
                winDetails.add(String.format("Spezial-Symbol (%s) in %d Walzen (+%.2f €)",
                        specialSymbol.getLabel(), colsWithSpecial, specialWin));
            }
        }

        totalWin = Math.round(totalWin * 100.0) / 100.0;
        balance = Math.round((balance + totalWin) * 100.0) / 100.0;

        if (freeSpinsRemaining == 0) {
            specialSymbol = null;
        }

        return new SpinResult(grid, totalWin, booksCount, freeSpinsAwarded, specialSymbol, winDetails);
    }

    private Symbol[][] generateGrid() {
        Symbol[][] grid = new Symbol[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = getRandomSymbol();
            }
        }
        return grid;
    }

    private Symbol findBaseSymbol(int[] line, Symbol[][] grid) {
        for (int col = 0; col < COLS; col++) {
            Symbol s = grid[line[col]][col];
            if (!s.isBook()) {
                return s;
            }
        }
        return Symbol.BOOK;
    }

    private int countBooks(Symbol[][] grid) {
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c].isBook()) {
                    count++;
                }
            }
        }
        return count;
    }

    private Symbol pickRandomSpecialSymbol() {
        Symbol[] candidates = Symbol.values();
        while (true) {
            Symbol candidate = candidates[random.nextInt(candidates.length)];
            if (!candidate.isBook()) {
                return candidate;
            }
        }
    }
}