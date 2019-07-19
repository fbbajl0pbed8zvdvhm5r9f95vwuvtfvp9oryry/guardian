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

public class HugeRedMushroomFeature extends Feature<HugeMushroomFeatureConfig> {
    public HugeRedMushroomFeature(Function<Dynamic<?>, ? extends HugeMushroomFeatureConfig> function) {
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

                int o;
                int p;
                for(int k = 0; k <= i; ++k) {
                    o = 0;
                    if (k < i && k >= i - 3) {
                        o = 2;
                    } else if (k == i) {
                        o = 1;
                    }

                    for(p = -o; p <= o; ++p) {
                        for(int n = -o; n <= o; ++n) {
                            BlockState blockState = levelAccessor.getBlockState(mutableBlockPos.set((Vec3i)blockPos).move(p, k, n));
                            if (!blockState.isAir() && !blockState.is(BlockTags.LEAVES)) {
                                return false;
                            }
                        }
                    }
                }

                BlockState blockState2 = (BlockState)Blocks.RED_MUSHROOM_BLOCK.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false);

                for(o = i - 3; o <= i; ++o) {
                    p = o < i ? 2 : 1;
                    int q = false;

                    for(int r = -p; r <= p; ++r) {
                        for(int s = -p; s <= p; ++s) {
                            boolean bl = r == -p;
                            boolean bl2 = r == p;
                            boolean bl3 = s == -p;
                            boolean bl4 = s == p;
                            boolean bl5 = bl || bl2;
                            boolean bl6 = bl3 || bl4;
                            if (o >= i || bl5 != bl6) {
                                mutableBlockPos.set((Vec3i)blockPos).move(r, o, s);
                                if (!levelAccessor.getBlockState(mutableBlockPos).isSolidRender(levelAccessor, mutableBlockPos)) {
                                    this.setBlock(levelAccessor, mutableBlockPos, (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)blockState2.setValue(HugeMushroomBlock.UP, o >= i - 1)).setValue(HugeMushroomBlock.WEST, r < 0)).setValue(HugeMushroomBlock.EAST, r > 0)).setValue(HugeMushroomBlock.NORTH, s < 0)).setValue(HugeMushroomBlock.SOUTH, s > 0));
                                }
                            }
                        }
                    }
                }

                BlockState blockState3 = (BlockState)((BlockState)Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false)).setValue(HugeMushroomBlock.DOWN, false);

                for(p = 0; p < i; ++p) {
                    mutableBlockPos.set((Vec3i)blockPos).move(Direction.UP, p);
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

