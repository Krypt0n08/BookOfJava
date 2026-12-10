public enum Symbol {
    BOOK("📖 BUCH", new int[]{2, 20, 200}, true),
    EXPLORER("🤠 FORSCHER", new int[]{10, 100, 1000}, false),
    PHARAOH("👑 PHARAO", new int[]{5, 40, 400}, false),
    SCARAB("🪲 SKARABÄUS", new int[]{5, 25, 150}, false),
    HORUS("🦅 HORUS", new int[]{5, 25, 150}, false),
    ACE("A", new int[]{5, 15, 100}, false),
    KING("K", new int[]{5, 15, 100}, false),
    QUEEN("Q", new int[]{5, 10, 50}, false),
    JACK("J", new int[]{5, 10, 50}, false),
    TEN("10", new int[]{5, 10, 50}, false);

    private final String label;
    private final int[] payouts; // Index 0 = 3x, Index 1 = 4x, Index 2 = 5x
    private final boolean book;

    Symbol(String label, int[] payouts, boolean book) {
        this.label = label;
        this.payouts = payouts;
        this.book = book;
    }

    public String getLabel() {
        return label;
    }

    public boolean isBook() {
        return book;
    }

    public int getPayoutMultiplier(int count) {
        if (count < 3 || count > 5) {
            return 0;
        }
        return payouts[count - 3];
    }
}
