package pvz.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests the Easy / Normal / Hard choice from the menu. */
class DifficultyTest {

    @Test
    void numberOfAliensForEachDifficulty() {
        assertEquals(8, Difficulty.EASY.getAlienCount());
        assertEquals(15, Difficulty.NORMAL.getAlienCount());
        assertEquals(30, Difficulty.HARD.getAlienCount());
    }

    @Test
    void harderMeansMoreAliens() {
        assertTrue(Difficulty.EASY.getAlienCount() < Difficulty.NORMAL.getAlienCount());
        assertTrue(Difficulty.NORMAL.getAlienCount() < Difficulty.HARD.getAlienCount());
    }

    @Test
    void normalIsTheDefaultGameSize() {
        assertEquals(Game.TOTAL_ALIENS, Difficulty.NORMAL.getAlienCount());
    }

    @Test
    void displayNames() {
        assertEquals("Easy", Difficulty.EASY.getDisplayName());
        assertEquals("Normal", Difficulty.NORMAL.getDisplayName());
        assertEquals("Hard", Difficulty.HARD.getDisplayName());
    }

    @Test
    void gameUsesTheChosenDifficulty() {
        for (Difficulty d : Difficulty.values()) {
            assertEquals(d.getAlienCount(), new Game(d.getAlienCount()).getTotalAliens());
        }
    }
}
