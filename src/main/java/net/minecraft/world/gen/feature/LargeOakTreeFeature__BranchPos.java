package net.minecraft.world.gen.feature;

import net.minecraft.util.math.BlockPos;

class LargeOakTreeFeature__BranchPos extends BlockPos {
    private final int baseY;

    public LargeOakTreeFeature__BranchPos(BlockPos var1, int var2) {
        super(var1.getX(), var1.getY(), var1.getZ());
        this.baseY = var2;
    }

    public int getBaseY() {
        return this.baseY;
    }
}

