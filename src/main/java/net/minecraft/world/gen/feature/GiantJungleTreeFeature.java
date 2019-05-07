package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.unmapped.C_3994775;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.structure.StructureBox;

public class GiantJungleTreeFeature extends GiantTreeFeature<FlowerConfiguration> {
    public GiantJungleTreeFeature(
        Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, int i, int j, BlockState blockState, BlockState blockState2
    ) {
        super(function, bl, i, j, blockState, blockState2);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_3994775 c_3994775, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = this.getRandomHeight(random);
        if (!this.canGrowAt(c_3994775, blockPos, i)) {
            return false;
        }

        this.placeLeaves(c_3994775, blockPos.up(i), 2, structureBox, set);

        for (int j = blockPos.getY() + i - 2 - random.nextInt(4); j > blockPos.getY() + i / 2; j -= 2 + random.nextInt(4)) {
            float f = random.nextFloat() * (float) (Math.PI * 2);
            int k = blockPos.getX() + (int)(0.5F + MathHelper.cos(f) * 4.0F);
            int l = blockPos.getZ() + (int)(0.5F + MathHelper.sin(f) * 4.0F);

            for (int m = 0; m < 5; m++) {
                k = blockPos.getX() + (int)(1.5F + MathHelper.cos(f) * m);
                l = blockPos.getZ() + (int)(1.5F + MathHelper.sin(f) * m);
                this.setBlockState(set, c_3994775, new BlockPos(k, j - 3 + m / 2, l), this.log, structureBox);
            }

            int n = 1 + random.nextInt(2);
            int o = j;

            for (int p = o - n; p <= o; p++) {
                int q = p - o;
                this.placeLeavesRing(c_3994775, new BlockPos(k, p, l), 1 - q, structureBox, set);
            }
        }

        for (int r = 0; r < i; r++) {
            BlockPos blockPos2 = blockPos.up(r);
            if (m_6738868(c_3994775, blockPos2)) {
                this.setBlockState(set, c_3994775, blockPos2, this.log, structureBox);
                if (r > 0) {
                    this.placeVine(c_3994775, random, blockPos2.west(), VineBlock.EAST);
                    this.placeVine(c_3994775, random, blockPos2.north(), VineBlock.SOUTH);
                }
            }

            if (r < i - 1) {
                BlockPos blockPos3 = blockPos2.east();
                if (m_6738868(c_3994775, blockPos3)) {
                    this.setBlockState(set, c_3994775, blockPos3, this.log, structureBox);
                    if (r > 0) {
                        this.placeVine(c_3994775, random, blockPos3.east(), VineBlock.WEST);
                        this.placeVine(c_3994775, random, blockPos3.north(), VineBlock.SOUTH);
                    }
                }

                BlockPos blockPos4 = blockPos2.south().east();
                if (m_6738868(c_3994775, blockPos4)) {
                    this.setBlockState(set, c_3994775, blockPos4, this.log, structureBox);
                    if (r > 0) {
                        this.placeVine(c_3994775, random, blockPos4.east(), VineBlock.WEST);
                        this.placeVine(c_3994775, random, blockPos4.south(), VineBlock.NORTH);
                    }
                }

                BlockPos blockPos5 = blockPos2.south();
                if (m_6738868(c_3994775, blockPos5)) {
                    this.setBlockState(set, c_3994775, blockPos5, this.log, structureBox);
                    if (r > 0) {
                        this.placeVine(c_3994775, random, blockPos5.west(), VineBlock.EAST);
                        this.placeVine(c_3994775, random, blockPos5.south(), VineBlock.NORTH);
                    }
                }
            }
        }

        return true;
    }

    private void placeVine(C_3994775 c_3994775, Random random, BlockPos blockPos, BooleanProperty booleanProperty) {
        if (random.nextInt(3) > 0 && m_6934384(c_3994775, blockPos)) {
            this.setBlockState(c_3994775, blockPos, Blocks.VINE.defaultState().set(booleanProperty, true));
        }
    }

    private void placeLeaves(C_3994775 c_3994775, BlockPos blockPos, int i, StructureBox structureBox, Set<BlockPos> set) {
        int j = 2;

        for (int k = -2; k <= 0; k++) {
            this.placeLeavesRingStrict(c_3994775, blockPos.up(k), i + 1 - k, structureBox, set);
        }
    }
}

