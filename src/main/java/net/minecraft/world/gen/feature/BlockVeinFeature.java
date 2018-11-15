package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class BlockVeinFeature extends Feature<BlockVeinConfiguration> {
    public BlockVeinFeature(Function<Dynamic<?>, ? extends BlockVeinConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        BlockVeinConfiguration blockVeinConfiguration
    ) {
        while (blockPos.getY() > 3) {
            if (!worldAccess.isAir(blockPos.down())) {
                Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
                if (block == Blocks.GRASS_BLOCK || Block.isDirt(block) || Block.isStone(block)) {
                    break;
                }
            }

            blockPos = blockPos.down();
        }

        if (blockPos.getY() <= 3) {
            return false;
        }

        int i = blockVeinConfiguration.size;

        for (int j = 0; i >= 0 && j < 3; j++) {
            int k = i + random.nextInt(2);
            int l = i + random.nextInt(2);
            int m = i + random.nextInt(2);
            float f = (k + l + m) * 0.333F + 0.5F;

            for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-k, -l, -m), blockPos.add(k, l, m))) {
                if (blockPos2.squaredDistanceTo(blockPos) <= f * f) {
                    worldAccess.setBlockState(blockPos2, blockVeinConfiguration.block, 4);
                }
            }

            blockPos = blockPos.add(-(i + 1) + random.nextInt(2 + i * 2), 0 - random.nextInt(2), -(i + 1) + random.nextInt(2 + i * 2));
        }

        return true;
    }
}

