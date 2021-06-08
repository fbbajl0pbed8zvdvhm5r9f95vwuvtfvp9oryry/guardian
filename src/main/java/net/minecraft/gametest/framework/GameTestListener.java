package net.minecraft.gametest.framework;

public interface GameTestListener {
    void testStructureLoaded(GameTestInfo testInfo);

    void testPassed(GameTestInfo testInfo);

    void testFailed(GameTestInfo testInfo);
}

