package net.minecraft.world.level.levelgen;

public record RandomWithLegacy(PositionalRandomFactory random, boolean useLegacyInit, long legacyLevelSeed) {
    public RandomWithLegacy(PositionalRandomFactory positionalRandomFactory, boolean bl, long l) {
        this.random = positionalRandomFactory;
        this.useLegacyInit = bl;
        this.legacyLevelSeed = l;
    }

    public RandomSource newLegacyInstance(long l) {
        return new LegacyRandomSource(this.legacyLevelSeed + l);
    }

    public PositionalRandomFactory random() {
        return this.random;
    }

    public boolean useLegacyInit() {
        return this.useLegacyInit;
    }

    public long legacyLevelSeed() {
        return this.legacyLevelSeed;
    }
}

