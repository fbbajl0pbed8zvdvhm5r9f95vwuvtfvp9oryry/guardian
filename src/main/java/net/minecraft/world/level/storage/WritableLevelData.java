package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;

public interface WritableLevelData extends LevelData {
    void setXSpawn(int var1);

    void setYSpawn(int var1);

    void setZSpawn(int var1);

    default void setSpawn(BlockPos blockPos) {
        this.setXSpawn(blockPos.getX());
        this.setYSpawn(blockPos.getY());
        this.setZSpawn(blockPos.getZ());
    }

    void setGameTime(long var1);

    void setDayTime(long var1);
}

