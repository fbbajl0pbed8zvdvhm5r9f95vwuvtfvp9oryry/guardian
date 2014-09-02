package net.minecraft;

import com.google.common.cache.LoadingCache;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class class_2238 {
    private final BlockPos field_9907;
    private final Direction field_9908;
    private final Direction field_9909;
    private final LoadingCache field_9910;

    public class_2238(BlockPos var1, Direction var2, Direction var3, LoadingCache var4) {
        this.field_9907 = var1;
        this.field_9908 = var2;
        this.field_9909 = var3;
        this.field_9910 = var4;
    }

    public Direction method_9052() {
        return this.field_9908;
    }

    public Direction method_9053() {
        return this.field_9909;
    }

    public CachedBlockPosition method_9051(int var1, int var2, int var3) {
        return (CachedBlockPosition)this.field_9910
            .getUnchecked(BlockPattern.translate(this.field_9907, this.method_9052(), this.method_9053(), var1, var2, var3));
    }
}

