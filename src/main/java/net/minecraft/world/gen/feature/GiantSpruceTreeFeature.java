package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_3994775;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.structure.StructureBox;

public class GiantSpruceTreeFeature extends GiantTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.defaultState();
    private static final BlockState PODZOL = Blocks.PODZOL.defaultState();
    private final boolean sparseLeaves;

    public GiantSpruceTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, boolean bl2) {
        super(function, bl, 13, 15, LOG, LEAVES);
        this.sparseLeaves = bl2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_3994775 c_3994775, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = this.getRandomHeight(random);
        if (!this.canGrowAt(c_3994775, blockPos, i)) {
            return false;
        }

        this.placeLeaves(c_3994775, blockPos.getX(), blockPos.getZ(), blockPos.getY() + i, 0, random, structureBox, set);

        for (int j = 0; j < i; j++) {
            if (m_1598654(c_3994775, blockPos.up(j))) {
                this.setBlockState(set, c_3994775, blockPos.up(j), this.log, structureBox);
            }

            if (j < i - 1) {
                if (m_1598654(c_3994775, blockPos.add(1, j, 0))) {
                    this.setBlockState(set, c_3994775, blockPos.add(1, j, 0), this.log, structureBox);
                }

                if (m_1598654(c_3994775, blockPos.add(1, j, 1))) {
                    this.setBlockState(set, c_3994775, blockPos.add(1, j, 1), this.log, structureBox);
                }

                if (m_1598654(c_3994775, blockPos.add(0, j, 1))) {
                    this.setBlockState(set, c_3994775, blockPos.add(0, j, 1), this.log, structureBox);
                }
            }
        }

        this.placeSoil(c_3994775, random, blockPos);
        return true;
    }

    private void placeLeaves(C_3994775 c_3994775, int i, int j, int k, int l, Random random, StructureBox structureBox, Set<BlockPos> set) {
        int m = random.nextInt(5) + (this.sparseLeaves ? this.baseHeight : 3);
        int n = 0;

        for (int o = k - m; o <= k; o++) {
            int p = k - o;
            int q = l + MathHelper.floor((float)p / m * 3.5F);
            this.placeLeavesRingStrict(c_3994775, new BlockPos(i, o, j), q + (p > 0 && q == n && (o & 1) == 0 ? 1 : 0), structureBox, set);
            n = q;
        }
    }

    public void placeSoil(C_3994775 c_3994775, Random random, BlockPos blockPos) {
        this.placePodzolPatch(c_3994775, blockPos.west().north());
        this.placePodzolPatch(c_3994775, blockPos.east(2).north());
        this.placePodzolPatch(c_3994775, blockPos.west().south(2));
        this.placePodzolPatch(c_3994775, blockPos.east(2).south(2));

        for (int i = 0; i < 5; i++) {
            int j = random.nextInt(64);
            int k = j % 8;
            int l = j / 8;
            if (k == 0 || k == 7 || l == 0 || l == 7) {
                this.placePodzolPatch(c_3994775, blockPos.add(-3 + k, 0, -3 + l));
            }
        }
    }

    private void placePodzolPatch(C_3994775 c_3994775, BlockPos blockPos) {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (Math.abs(i) != 2 || Math.abs(j) != 2) {
                    this.placePodzol(c_3994775, blockPos.add(i, 0, j));
                }
            }
        }
    }

    private void placePodzol(C_3994775 c_3994775, BlockPos blockPos) {
        for (int i = 2; i >= -3; i--) {
            BlockPos blockPos2 = blockPos.up(i);
            if (m_1939281(c_3994775, blockPos2)) {
                this.setBlockState(c_3994775, blockPos2, PODZOL);
                break;
            }

            if (!m_6934384(c_3994775, blockPos2) && i < 0) {
                break;
            }
        }
    }
}

