package net.minecraft.block.pattern;

import com.google.common.base.Objects;
import com.google.common.cache.LoadingCache;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BlockPattern__Match {
    private final BlockPos topLeftFront;
    private final Direction forward;
    private final Direction up;
    private final LoadingCache cache;
    private final int width;
    private final int height;
    private final int depth;

    public BlockPattern__Match(BlockPos var1, Direction var2, Direction var3, LoadingCache var4, int var5, int var6, int var7) {
        this.topLeftFront = var1;
        this.forward = var2;
        this.up = var3;
        this.cache = var4;
        this.width = var5;
        this.height = var6;
        this.depth = var7;
    }

    public BlockPos getTopLeftFront() {
        return this.topLeftFront;
    }

    public Direction getForward() {
        return this.forward;
    }

    public Direction getUp() {
        return this.up;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public BlockPointer getBlock(int var1, int var2, int var3) {
        return (BlockPointer)this.cache.getUnchecked(BlockPattern.transform(this.topLeftFront, this.getForward(), this.getUp(), var1, var2, var3));
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("up", this.up).add("forwards", this.forward).add("frontTopLeft", this.topLeftFront).toString();
    }
}

