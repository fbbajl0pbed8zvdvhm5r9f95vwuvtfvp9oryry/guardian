package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;

public interface WritableLevelData extends LevelData {
    /**
     * Set the x spawn position to the passed in value
     */
    void setXSpawn(int xSpawn);

    /**
     * Sets the y spawn position
     */
    void setYSpawn(int ySpawn);

    /**
     * Set the z spawn position to the passed in value
     */
    void setZSpawn(int zSpawn);

    void setSpawnAngle(float spawnAngle);

    default void setSpawn(BlockPos spawnPoint, float spawnAngle) {
        this.setXSpawn(spawnPoint.getX());
        this.setYSpawn(spawnPoint.getY());
        this.setZSpawn(spawnPoint.getZ());
        this.setSpawnAngle(spawnAngle);
    }
}

