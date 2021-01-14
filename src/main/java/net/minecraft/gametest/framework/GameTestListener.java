package net.minecraft.gametest.framework;

public interface GameTestListener {
    void testStructureLoaded(GameTestInfo testInfo);

    void testFailed(GameTestInfo testInfo);
}

