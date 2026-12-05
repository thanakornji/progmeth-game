package pvz.model;

/** Difficulty chosen in the menu. It decides how many aliens attack. */
public enum Difficulty {
    EASY("Easy", 8),
    NORMAL("Normal", 15),
    HARD("Hard", 30);

    private final String displayName;
    private final int alienCount;

    Difficulty(String displayName, int alienCount) {
        this.displayName = displayName;
        this.alienCount = alienCount;
    }

    public String getDisplayName() { return displayName; }
    public int getAlienCount() { return alienCount; }
}
