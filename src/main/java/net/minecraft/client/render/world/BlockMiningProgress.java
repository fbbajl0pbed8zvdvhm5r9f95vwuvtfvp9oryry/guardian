package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class BlockMiningProgress {
    private final int id;
    private final BlockPos pos;
    private int progress;
    private int lastUpdateTick;

    public BlockMiningProgress(int var1, BlockPos var2) {
        this.id = var1;
        this.pos = var2;
    }

    public BlockPos getPos() {
        return this.pos;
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

