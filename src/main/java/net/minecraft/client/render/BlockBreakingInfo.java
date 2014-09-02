package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class BlockBreakingInfo {
    private final int actorNetworkId;
    private final BlockPos pos;
    private int stage;
    private int lastUpdateTick;

    public BlockBreakingInfo(int var1, BlockPos var2) {
        this.actorNetworkId = var1;
        this.pos = var2;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public void setStage(int var1) {
        if (var1 > 10) {
            var1 = 10;
        }

        this.stage = var1;
    }

    public int getStage() {
        return this.stage;
    }

    public void setLastUpdateTick(int var1) {
        this.lastUpdateTick = var1;
    }

    public int getLastUpdateTick() {
        return this.lastUpdateTick;
    }
}

