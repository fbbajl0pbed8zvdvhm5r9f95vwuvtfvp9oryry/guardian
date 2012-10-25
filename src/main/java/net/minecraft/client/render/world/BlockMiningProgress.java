package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockMiningProgress {
    private final int id;
    private final int x;
    private final int y;
    private final int z;
    private int progress;
    private int lastUpdateTick;

    public BlockMiningProgress(int var1, int var2, int var3, int var4) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public void setProgress(int var1) {
        if (var1 > 10) {
            var1 = 10;
        }

        this.progress = var1;
    }

    public int getProgress() {
        return this.progress;
    }

    public void setLastUpdateTick(int var1) {
        this.lastUpdateTick = var1;
    }

    public int getLastUpdateTick() {
        return this.lastUpdateTick;
    }
}

