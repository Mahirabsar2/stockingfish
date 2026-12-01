package dev.stockingfish.app;

/** Android's trim levels are categories, not a severity-ordered range: 20 means UI hidden. */
final class MemoryPolicy {
    static boolean pressure(int level) {
        return level == 5 || level == 10 || level == 15 || level >= 40;
    }
    private MemoryPolicy() { }
}
