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

public class HugeRedMushroomFeature extends Feature<C_03547600> {
    public HugeRedMushroomFeature(Function<Dynamic<?>, ? extends C_03547600> function) {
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

            for (int k = 0; k <= i; k++) {
                int l = 0;
                if (k < i && k >= i - 3) {
                    l = 2;
                } else if (k == i) {
                    l = 1;
                }

                for (int m = -l; m <= l; m++) {
                    for (int n = -l; n <= l; n++) {
                        BlockState blockState = worldAccess.getBlockState(mutable.set(blockPos).move(m, k, n));
                        if (!blockState.isAir() && !blockState.is(BlockTags.LEAVES)) {
                            return false;
                        }
                    }
                }
            }

            BlockState blockState2 = Blocks.RED_MUSHROOM_BLOCK.defaultState().set(MushroomBlock.DOWN, false);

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
                            mutable.set(blockPos).move(r, o, s);
                            if (!worldAccess.getBlockState(mutable).isSolidRender(worldAccess, mutable)) {
                                this.setBlockState(
                                    worldAccess,
                                    mutable,
                                    blockState2.set(MushroomBlock.UP, o >= i - 1)
                                        .set(MushroomBlock.WEST, r < 0)
                                        .set(MushroomBlock.EAST, r > 0)
                                        .set(MushroomBlock.NORTH, s < 0)
                                        .set(MushroomBlock.SOUTH, s > 0)
                                );
                            }
                        }
                    }
                }
            }

            BlockState blockState3 = Blocks.MUSHROOM_STEM.defaultState().set(MushroomBlock.UP, false).set(MushroomBlock.DOWN, false);

            for (int t = 0; t < i; t++) {
                mutable.set(blockPos).move(Direction.UP, t);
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

