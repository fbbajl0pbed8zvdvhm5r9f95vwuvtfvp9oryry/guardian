package net.minecraft.block.pattern;

import com.google.common.cache.LoadingCache;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BlockPattern__Match {
    private final World world;
    private final BlockPos topLeftFront;
    private final Direction forward;
    private final Direction up;
    private final LoadingCache cache;

    public BlockPattern__Match(World var1, BlockPos var2, Direction var3, Direction var4, LoadingCache var5) {
        this.world = var1;
        this.topLeftFront = var2;
        this.forward = var3;
        this.up = var4;
        this.cache = var5;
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

