package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public class IceSpikeFeature extends Feature<DefaultFeatureConfig> {
    public IceSpikeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> function) {
        super(function);
    }

    public boolean generate(
        ServerWorldAccess serverWorldAccess,
        StructureAccessor structureAccessor,
        ChunkGenerator chunkGenerator,
        Random random,
        BlockPos blockPos,
        DefaultFeatureConfig defaultFeatureConfig
    ) {
        while (serverWorldAccess.isAir(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.down();
        }

        if (!serverWorldAccess.getBlockState(blockPos).isOf(Blocks.SNOW_BLOCK)) {
            return false;
        }

        blockPos = blockPos.up(random.nextInt(4));
        int i = random.nextInt(4) + 7;
        int j = i / 4 + random.nextInt(2);
        if (j > 1 && random.nextInt(60) == 0) {
            blockPos = blockPos.up(10 + random.nextInt(30));
        }

        for (int k = 0; k < i; k++) {
            float f = (1.0F - (float)k / i) * j;
            int l = MathHelper.ceil(f);

            for (int m = -l; m <= l; m++) {
                float g = MathHelper.abs(m) - 0.25F;

                for (int n = -l; n <= l; n++) {
                    float h = MathHelper.abs(n) - 0.25F;
                    if ((m == 0 && n == 0 || !(g * g + h * h > f * f)) && (m != -l && m != l && n != -l && n != l || !(random.nextFloat() > 0.75F))) {
                        BlockState blockState = serverWorldAccess.getBlockState(blockPos.add(m, k, n));
                        Block block = blockState.getBlock();
                        if (blockState.isAir() || isDirt(block) || block == Blocks.SNOW_BLOCK || block == Blocks.ICE) {
                            this.setBlockState(serverWorldAccess, blockPos.add(m, k, n), Blocks.PACKED_ICE.getDefaultState());
                        }

                        if (k != 0 && l > 1) {
                            blockState = serverWorldAccess.getBlockState(blockPos.add(m, -k, n));
                            block = blockState.getBlock();
                            if (blockState.isAir() || isDirt(block) || block == Blocks.SNOW_BLOCK || block == Blocks.ICE) {
                                this.setBlockState(serverWorldAccess, blockPos.add(m, -k, n), Blocks.PACKED_ICE.getDefaultState());
                            }
                        }
                    }
                }
            }
        }

        int o = j - 1;
        if (o < 0) {
            o = 0;
        } else if (o > 1) {
            o = 1;
        }

        for (int p = -o; p <= o; p++) {
            for (int q = -o; q <= o; q++) {
                BlockPos blockPos2 = blockPos.add(p, -1, q);
                int r = 50;
                if (Math.abs(p) == 1 && Math.abs(q) == 1) {
                    r = random.nextInt(5);
                }

                while (blockPos2.getY() > 50) {
                    BlockState blockState2 = serverWorldAccess.getBlockState(blockPos2);
                    Block block2 = blockState2.getBlock();
                    if (!blockState2.isAir() && !isDirt(block2) && block2 != Blocks.SNOW_BLOCK && block2 != Blocks.ICE && block2 != Blocks.PACKED_ICE) {
                        break;
                    }

                    this.setBlockState(serverWorldAccess, blockPos2, Blocks.PACKED_ICE.getDefaultState());
                    blockPos2 = blockPos2.down();
                    if (--r <= 0) {
                        blockPos2 = blockPos2.down(random.nextInt(5) + 1);
                        r = random.nextInt(5);
                    }
                }
            }
        }

        return true;
    }
}

