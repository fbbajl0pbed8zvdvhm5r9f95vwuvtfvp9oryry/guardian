package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MushroomBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_03547600;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class HugeBrownMushroomFeature extends Feature<C_03547600> {
    public HugeBrownMushroomFeature(Function<Dynamic<?>, ? extends C_03547600> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_03547600 c_03547600
    ) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        int j = blockPos.getY();
        if (j >= 1 && j + i + 1 < 256) {
            Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
            if (!Block.isDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.MYCELIUM) {
                return false;
            }

            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = 0; k <= 1 + i; k++) {
                int l = k <= 3 ? 0 : 3;

                for (int m = -l; m <= l; m++) {
                    for (int n = -l; n <= l; n++) {
                        BlockState blockState = worldAccess.getBlockState(mutable.set(blockPos).move(m, k, n));
                        if (!blockState.isAir() && !blockState.is(BlockTags.LEAVES)) {
                            return false;
                        }
                    }
                }
            }

            BlockState blockState2 = Blocks.BROWN_MUSHROOM_BLOCK.defaultState().set(MushroomBlock.UP, true).set(MushroomBlock.DOWN, false);
            int o = 3;

            for (int p = -3; p <= 3; p++) {
                for (int q = -3; q <= 3; q++) {
                    boolean bl = p == -3;
                    boolean bl2 = p == 3;
                    boolean bl3 = q == -3;
                    boolean bl4 = q == 3;
                    boolean bl5 = bl || bl2;
                    boolean bl6 = bl3 || bl4;
                    if (!bl5 || !bl6) {
                        mutable.set(blockPos).move(p, i, q);
                        if (!worldAccess.getBlockState(mutable).isSolidRender(worldAccess, mutable)) {
                            boolean bl7 = bl || bl6 && p == -2;
                            boolean bl8 = bl2 || bl6 && p == 2;
                            boolean bl9 = bl3 || bl5 && q == -2;
                            boolean bl10 = bl4 || bl5 && q == 2;
                            this.setBlockState(
                                worldAccess,
                                mutable,
                                blockState2.set(MushroomBlock.WEST, bl7)
                                    .set(MushroomBlock.EAST, bl8)
                                    .set(MushroomBlock.NORTH, bl9)
                                    .set(MushroomBlock.SOUTH, bl10)
                            );
                        }
                    }
                }
            }

            BlockState blockState3 = Blocks.MUSHROOM_STEM.defaultState().set(MushroomBlock.UP, false).set(MushroomBlock.DOWN, false);

            for (int r = 0; r < i; r++) {
                mutable.set(blockPos).move(Direction.UP, r);
                if (!worldAccess.getBlockState(mutable).isSolidRender(worldAccess, mutable)) {
                    if (c_03547600.f_84164815) {
                        worldAccess.setBlockState(mutable, blockState3, 3);
                    } else {
                        this.setBlockState(worldAccess, mutable, blockState3);
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

