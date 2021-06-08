package net.minecraft.gametest.framework;

import java.util.function.Consumer;
import net.minecraft.world.level.block.Rotation;

public class TestFunction {
    private final String batchName;
    private final String testName;
    private final String structureName;
    private final boolean required;
    private final int maxAttempts;
    private final int requiredSuccesses;
    private final Consumer<GameTestHelper> function;
    private final int maxTicks;
    private final long setupTicks;
    private final Rotation rotation;

    public TestFunction(
        String batchName, String testName, String structureName, int maxTicks, long setupTicks, boolean required, Consumer<GameTestHelper> function
    ) {
        this(batchName, testName, structureName, Rotation.NONE, maxTicks, setupTicks, required, 1, 1, function);
    }

    public TestFunction(
        String batchName,
        String testName,
        String structureName,
        Rotation rotation,
        int maxTicks,
        long setupTicks,
        boolean required,
        Consumer<GameTestHelper> function
    ) {
        this(batchName, testName, structureName, rotation, maxTicks, setupTicks, required, 1, 1, function);
    }

    public TestFunction(
        String batchName,
        String testName,
        String structureName,
        Rotation rotation,
        int maxTicks,
        long setupTicks,
        boolean required,
        int requiredSuccesses,
        int maxAttempts,
        Consumer<GameTestHelper> function
    ) {
        this.batchName = batchName;
        this.testName = testName;
        this.structureName = structureName;
        this.rotation = rotation;
        this.maxTicks = maxTicks;
        this.required = required;
        this.requiredSuccesses = requiredSuccesses;
        this.maxAttempts = maxAttempts;
        this.function = function;
        this.setupTicks = setupTicks;
    }

    public void run(GameTestHelper gameTestHelper) {
        this.function.accept(gameTestHelper);
    }

    public String getTestName() {
        return this.testName;
    }

    public String getStructureName() {
        return this.structureName;
    }

    @Override
    public String toString() {
        return this.testName;
    }

    public int getMaxTicks() {
        return this.maxTicks;
    }

    public boolean isRequired() {
        return this.required;
    }

    public String getBatchName() {
        return this.batchName;
    }

    public long getSetupTicks() {
        return this.setupTicks;
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public boolean isFlaky() {
        return this.maxAttempts > 1;
    }

    public int getMaxAttempts() {
        return this.maxAttempts;
    }

    public int getRequiredSuccesses() {
        return this.requiredSuccesses;
    }
}

