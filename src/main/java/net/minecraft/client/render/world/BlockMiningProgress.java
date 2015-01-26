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

    public BlockMiningProgress(int i, BlockPos blockPos) {
        this.id = i;
        this.pos = blockPos;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public void setProgress(int i) {
        if (i > 10) {
            i = 10;
        }

        this.progress = i;
    }

    public int getProgress() {
        return this.progress;
    }

    public void setLastUpdateTick(int i) {
        this.lastUpdateTick = i;
    }

    public int getLastUpdateTick() {
        return this.lastUpdateTick;
    }
}

