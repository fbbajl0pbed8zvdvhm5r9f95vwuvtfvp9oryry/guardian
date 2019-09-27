package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MushroomBlock;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorConfig;

public class HugeRedMushroomFeature extends Feature<PlantedFeatureConfig> {
    public HugeRedMushroomFeature(Function<Dynamic<?>, ? extends PlantedFeatureConfig> function) {
        super(function);
    }

    public boolean method_13398(
        IWorld iWorld,
        ChunkGenerator<? extends ChunkGeneratorConfig> chunkGenerator,
        Random random,
        BlockPos blockPos,
        PlantedFeatureConfig plantedFeatureConfig
    ) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        int j = blockPos.getY();
        if (j >= 1 && j + i + 1 < 256) {
            Block block = iWorld.getBlockState(blockPos.method_10074()).getBlock();
            if (!Block.isNaturalDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.MYCELIUM) {
                return false;
            }

            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = 0; k <= i; k++) {
                int l = 0;
                if (k < i && k >= i - 3) {
                    l = 2;
                } else if (k == i) {
                    l = 1;
                }

                for (int m = -l; m <= l; m++) {
                    for (int n = -l; n <= l; n++) {
                        BlockState blockState = iWorld.getBlockState(mutable.set(blockPos).setOffset(m, k, n));
                        if (!blockState.isAir() && !blockState.matches(BlockTags.LEAVES)) {
                            return false;
                        }
                    }
                }
            }

            BlockState blockState2 = Blocks.RED_MUSHROOM_BLOCK.getDefaultState().with(MushroomBlock.DOWN, false);

            for (int o = i - 3; o <= i; o++) {
                int p = o < i ? 2 : 1;
                int q = 0;

                for (int r = -p; r <= p; r++) {
                    for (int s = -p; s <= p; s++) {
                        boolean bl = r == -p;
                        boolean bl2 = r == p;
                        boolean bl3 = s == -p;
                        boolean bl4 = s == p;
                        boolean bl5 = bl || bl2;
                        boolean bl6 = bl3 || bl4;
                        if (o >= i || bl5 != bl6) {
                            mutable.set(blockPos).setOffset(r, o, s);
                            if (!iWorld.getBlockState(mutable).isFullOpaque(iWorld, mutable)) {
                                this.setBlockState(
                                    iWorld,
                                    mutable,
                                    blockState2.with(MushroomBlock.UP, o >= i - 1)
                                        .with(MushroomBlock.WEST, r < 0)
                                        .with(MushroomBlock.EAST, r > 0)
                                        .with(MushroomBlock.NORTH, s < 0)
                                        .with(MushroomBlock.SOUTH, s > 0)
                                );
                            }
                        }
                    }
                }
            }

            BlockState blockState3 = Blocks.MUSHROOM_STEM.getDefaultState().with(MushroomBlock.UP, false).with(MushroomBlock.DOWN, false);

            for (int t = 0; t < i; t++) {
                mutable.set(blockPos).setOffset(Direction.UP, t);
                if (!iWorld.getBlockState(mutable).isFullOpaque(iWorld, mutable)) {
                    if (plantedFeatureConfig.planted) {
                        iWorld.setBlockState(mutable, blockState3, 3);
                    } else {
                        this.setBlockState(iWorld, mutable, blockState3);
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

