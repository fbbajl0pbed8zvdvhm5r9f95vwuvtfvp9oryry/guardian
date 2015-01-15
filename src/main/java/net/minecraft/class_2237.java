package net.minecraft;

import com.google.common.cache.CacheLoader;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_2237 extends CacheLoader {
    private final World field_9905;
    private final boolean field_9906;

    public class_2237(World var1, boolean var2) {
        this.field_9905 = var1;
        this.field_9906 = var2;
    }

    public CachedBlockPosition load(BlockPos var1) {
        return new CachedBlockPosition(this.field_9905, var1, this.field_9906);
    }
}

