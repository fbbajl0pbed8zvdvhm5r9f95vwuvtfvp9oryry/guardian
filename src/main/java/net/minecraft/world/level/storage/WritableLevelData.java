package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;

public interface WritableLevelData extends LevelData {
    /**
     * Set the x spawn position to the passed in value
     */
    void setXSpawn(int x);

    /**
     * Sets the y spawn position
     */
    void setYSpawn(int y);

    /**
     * Set the z spawn position to the passed in value
     */
    void setZSpawn(int z);

    void setSpawnAngle(float angle);

    default void setSpawn(BlockPos spawnPoint, float angle) {
        this.setXSpawn(spawnPoint.getX());
        this.setYSpawn(spawnPoint.getY());
        this.setZSpawn(spawnPoint.getZ());
        this.setSpawnAngle(angle);
    }
}

