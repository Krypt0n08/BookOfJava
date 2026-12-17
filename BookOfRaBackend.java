import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BookOfRaBackend {
    /*Variables*/

    public static final int ROWS = 3;
    public static final int COLS = 5;

    private static final int[][] PAYLINES = {
            {0, 0, 0, 0, 0},
            {1, 1, 1, 1, 1},
            {2, 2, 2, 2, 2},
            {0, 1, 2, 1, 0},
            {2, 1, 0, 1, 2}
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
    private double balance = 100.00;
    private double bet = 10.00;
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
            return;
        }
        double updated = Math.round((bet + delta) * 100.0) / 100.0; //bc Math.round returns a long
        if (updated >= 0.50 && updated <= 50.00) { //bet can not be higher than 50€ and lower than 0.5€
            bet = updated;
        }
    }

    public Symbol getRandomSymbol() {
        Symbol[] values = Symbol.values();
        return values[random.nextInt(values.length)];
    }

    public SpinResult spin() {
        boolean isFreeSpin = minusOneSpin();
        Symbol[][] grid = generateGrid();
        List<String> winDetails = new ArrayList<>();

        double totalWin = evaluateAllPaylines(grid, winDetails);

        int booksCount = countBooks(grid);
        int freeSpinsAwarded = awardFreeSpinsIfTriggered(booksCount, winDetails);

        if (isFreeSpin && specialSymbol != null) {
            totalWin += evaluateSpecialSymbol(grid, winDetails);
        }

        totalWin = roundToCent(totalWin);
        finishSpin(totalWin);

        return new SpinResult(
                grid,
                totalWin,
                booksCount,
                freeSpinsAwarded,
                specialSymbol,
                winDetails
        );
    }

    private boolean minusOneSpin() {
        /*also checks if it is a free spin*/
        if (freeSpinsRemaining > 0) {
            freeSpinsRemaining--;
            return true;
        }
        balance = roundToCent(balance - bet);
        return false;
    }

    private double evaluateAllPaylines(Symbol[][] grid, List<String> winDetails) {
        double sum = 0.0;
        for (int lineIdx = 0; lineIdx < PAYLINES.length; lineIdx++) {
            sum += evaluateSinglePayline(lineIdx, PAYLINES[lineIdx], grid, winDetails);
        }
        return sum;
    }

    private double evaluateSinglePayline(int lineIdx, int[] line, Symbol[][] grid, List<String> winDetails) {
        Symbol target = findBaseSymbol(line, grid);
        if (target == null) {
            return 0.0;
        }

        int matchCount = countLineMatches(line, grid, target);
        int multiplier = target.getPayoutMultiplier(matchCount);
        if (multiplier <= 0) {
            return 0.0;
        }

        double lineWin = bet * multiplier;
        winDetails.add(String.format("Linie %d: %dx %s (+%.2f €)", lineIdx + 1, matchCount, target.getLabel(), lineWin));
        return lineWin;
    }

    private int countLineMatches(int[] line, Symbol[][] grid, Symbol target) {
        int matches = 0;
        for (int collum = 0; collum < COLS; collum++) {
            Symbol current = grid[line[collum]][collum];
            if (current == target || current.isBook()) {
                matches++;
            } else {
                break;
            }
        }
        return matches;
    }

    private int awardFreeSpinsIfTriggered(int booksCount, List<String> winDetails) {
        if (booksCount < 3) {
            return 0;
        }

        int awarded = 10;
        freeSpinsRemaining += awarded;
        if (specialSymbol == null) {
            specialSymbol = pickRandomSpecialSymbol();
        }

        winDetails.add(String.format("Freispiele: %dx Buch -> +%d Freispiele (Spezial: %s)", booksCount, awarded, specialSymbol.getLabel()));
        return awarded;
    }

    private double evaluateSpecialSymbol(Symbol[][] grid, List<String> winDetails) {
        int matchingReels = countReelsWithSymbol(grid, specialSymbol);
        int multiplier = specialSymbol.getPayoutMultiplier(matchingReels);
        if (multiplier <= 0) {
            return 0.0;
        }

        double specialWin = bet * multiplier * PAYLINES.length;
        winDetails.add(String.format("Spezial-Symbol (%s) in %d Walzen (+%.2f €)", specialSymbol.getLabel(), matchingReels, specialWin));
        return specialWin;
    }

    private int countReelsWithSymbol(Symbol[][] grid, Symbol target) {
        int reels = 0;
        for (int collum = 0; collum < COLS; collum++) {
            for (int row = 0; row < ROWS; row++) {
                if (grid[row][collum] == target) {
                    reels++;
                    break;
                }
            }
        }
        return reels;
    }

    private void finishSpin(double totalWin) {
        /*sets the balance at the end of the spin*/
        balance = roundToCent(balance + totalWin);
        if (freeSpinsRemaining == 0) {
            specialSymbol = null;
        }
    }

    private double roundToCent(double value) {
        return Math.round(value * 100.0) / 100.0;
    }


    private Symbol[][] generateGrid() {
        Symbol[][] grid = new Symbol[ROWS][COLS];
        for (int row = 0; row < ROWS; row++) {
            for (int collum = 0; collum < COLS; collum++) {
                grid[row][collum] = getRandomSymbol();
            }
        }
        return grid;
    }

    private Symbol findBaseSymbol(int[] line, Symbol[][] grid) {
        for (int collum = 0; collum < COLS; collum++) {
            Symbol symbol = grid[line[collum]][collum];
            if (!symbol.isBook()) {
                return symbol;
            }
        }
        return Symbol.BOOK;
    }

    private int countBooks(Symbol[][] grid) {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int collum = 0; collum < COLS; collum++) {
                if (grid[row][collum].isBook()) {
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