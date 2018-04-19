package net.minecraft.world.gen.chunk.settings;

import net.minecraft.util.math.BlockPos;

public class TheEndGeneratorSettings extends BaseChunkGeneratorSettings {
    private BlockPos spawnPoint;

    public TheEndGeneratorSettings setSpawnPoint(BlockPos blockPos) {
        this.spawnPoint = blockPos;
        return this;
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
    }
}

