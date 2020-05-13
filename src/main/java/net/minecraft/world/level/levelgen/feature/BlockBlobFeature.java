package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Iterator;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.BlockBlobConfiguration;

public class BlockBlobFeature extends Feature<BlockBlobConfiguration> {
    public BlockBlobFeature(Function<Dynamic<?>, ? extends BlockBlobConfiguration> function) {
        super(function);
    }

    public boolean place(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, BlockBlobConfiguration blockBlobConfiguration) {
        while(true) {
            label48: {
                if (blockPos.getY() > 3) {
                    if (worldGenLevel.isEmptyBlock(blockPos.below())) {
                        break label48;
                    }

                    Block block = worldGenLevel.getBlockState(blockPos.below()).getBlock();
                    if (!isDirt(block) && !isStone(block)) {
                        break label48;
                    }
                }

                if (blockPos.getY() <= 3) {
                    return false;
                }

                int i = blockBlobConfiguration.startRadius;

                for(int j = 0; i >= 0 && j < 3; ++j) {
                    int k = i + random.nextInt(2);
                    int l = i + random.nextInt(2);
                    int m = i + random.nextInt(2);
                    float f = (float)(k + l + m) * 0.333F + 0.5F;
                    Iterator var13 = BlockPos.betweenClosed(blockPos.offset(-k, -l, -m), blockPos.offset(k, l, m)).iterator();

                    while(var13.hasNext()) {
                        BlockPos blockPos2 = (BlockPos)var13.next();
                        if (blockPos2.distSqr(blockPos) <= (double)(f * f)) {
                            worldGenLevel.setBlock(blockPos2, blockBlobConfiguration.state, 4);
                        }
                    }

                    blockPos = blockPos.offset(-(i + 1) + random.nextInt(2 + i * 2), 0 - random.nextInt(2), -(i + 1) + random.nextInt(2 + i * 2));
                }

                return true;
            }

            blockPos = blockPos.below();
        }
    }
}

