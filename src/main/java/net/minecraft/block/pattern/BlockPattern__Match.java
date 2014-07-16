package net.minecraft.block.pattern;

import com.google.common.cache.LoadingCache;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BlockPattern__Match {
    private final BlockPos topLeftFront;
    private final Direction forward;
    private final Direction up;
    private final LoadingCache cache;

    public BlockPattern__Match(BlockPos var1, Direction var2, Direction var3, LoadingCache var4) {
        this.topLeftFront = var1;
        this.forward = var2;
        this.up = var3;
        this.cache = var4;
    }

    public Direction getForward() {
        return this.forward;
    }

    public Direction getUp() {
        return this.up;
    }

    public BlockPointer getBlock(int var1, int var2, int var3) {
        return (BlockPointer)this.cache.getUnchecked(BlockPattern.transform(this.topLeftFront, this.getForward(), this.getUp(), var1, var2, var3));
    }
}

