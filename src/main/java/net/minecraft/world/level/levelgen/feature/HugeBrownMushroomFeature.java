package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;

public class HugeBrownMushroomFeature extends Feature<HugeMushroomFeatureConfig> {
    public HugeBrownMushroomFeature(Function<Dynamic<?>, ? extends HugeMushroomFeatureConfig> function) {
        super(function);
    }

    public boolean place(LevelAccessor levelAccessor, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, HugeMushroomFeatureConfig hugeMushroomFeatureConfig) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        int j = blockPos.getY();
        if (j >= 1 && j + i + 1 < 256) {
            Block block = levelAccessor.getBlockState(blockPos.below()).getBlock();
            if (!Block.equalsDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.MYCELIUM) {
                return false;
            } else {
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                int p;
                int q;
                for(int k = 0; k <= 1 + i; ++k) {
                    int l = k <= 3 ? 0 : 3;

                    for(p = -l; p <= l; ++p) {
                        for(q = -l; q <= l; ++q) {
                            BlockState blockState = levelAccessor.getBlockState(mutableBlockPos.set((Vec3i)blockPos).move(p, k, q));
                            if (!blockState.isAir() && !blockState.is(BlockTags.LEAVES)) {
                                return false;
                            }
                        }
                    }
                }

                BlockState blockState2 = (BlockState)((BlockState)Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState().setValue(HugeMushroomBlock.UP, true)).setValue(HugeMushroomBlock.DOWN, false);
                int o = true;

                for(p = -3; p <= 3; ++p) {
                    for(q = -3; q <= 3; ++q) {
                        boolean bl = p == -3;
                        boolean bl2 = p == 3;
                        boolean bl3 = q == -3;
                        boolean bl4 = q == 3;
                        boolean bl5 = bl || bl2;
                        boolean bl6 = bl3 || bl4;
                        if (!bl5 || !bl6) {
                            mutableBlockPos.set((Vec3i)blockPos).move(p, i, q);
                            if (!levelAccessor.getBlockState(mutableBlockPos).isSolidRender(levelAccessor, mutableBlockPos)) {
                                boolean bl7 = bl || bl6 && p == -2;
                                boolean bl8 = bl2 || bl6 && p == 2;
                                boolean bl9 = bl3 || bl5 && q == -2;
                                boolean bl10 = bl4 || bl5 && q == 2;
                                this.setBlock(levelAccessor, mutableBlockPos, (BlockState)((BlockState)((BlockState)((BlockState)blockState2.setValue(HugeMushroomBlock.WEST, bl7)).setValue(HugeMushroomBlock.EAST, bl8)).setValue(HugeMushroomBlock.NORTH, bl9)).setValue(HugeMushroomBlock.SOUTH, bl10));
                            }
                        }
                    }
                }

                BlockState blockState3 = (BlockState)((BlockState)Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false)).setValue(HugeMushroomBlock.DOWN, false);

                for(q = 0; q < i; ++q) {
                    mutableBlockPos.set((Vec3i)blockPos).move(Direction.UP, q);
                    if (!levelAccessor.getBlockState(mutableBlockPos).isSolidRender(levelAccessor, mutableBlockPos)) {
                        if (hugeMushroomFeatureConfig.planted) {
                            levelAccessor.setBlock(mutableBlockPos, blockState3, 3);
                        } else {
                            this.setBlock(levelAccessor, mutableBlockPos, blockState3);
                        }
                    }
                }

                return true;
            }
        } else {
            return false;
        }
    }
}

