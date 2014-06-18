package net.minecraft.block.pattern;

import com.google.common.cache.CacheLoader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class BlockPattern__BlockCacheLoader extends CacheLoader {
    private final World world;

    public BlockPattern__BlockCacheLoader(World var1) {
        this.world = var1;
    }

    public BlockPointer load(BlockPos var1) {
        return new BlockPointer(this.world, var1);
    }
}

