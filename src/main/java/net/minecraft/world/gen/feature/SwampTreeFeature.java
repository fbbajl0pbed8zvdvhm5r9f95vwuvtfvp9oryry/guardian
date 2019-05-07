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
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.StructureBox;

public class SwampTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.OAK_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.defaultState();

    public SwampTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function, false);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_3994775 c_3994775, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = random.nextInt(4) + 5;
        blockPos = c_3994775.getHeight(HeightMap.Type.OCEAN_FLOOR, blockPos);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 3;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            mutable.set(l, j, m);
                            if (!m_1598654(c_3994775, mutable)) {
                                if (m_2933732(c_3994775, mutable)) {
                                    if (j > blockPos.getY()) {
                                        bl = false;
                                    }
                                } else {
                                    bl = false;
                                }
                            }
                        } else {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (m_1939281(c_3994775, blockPos.down()) && blockPos.getY() < 256 - i - 1) {
                this.m_9719545(c_3994775, blockPos.down());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 2 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (m_1598654(c_3994775, blockPos2) || m_4339188(c_3994775, blockPos2)) {
                                    this.setBlockState(set, c_3994775, blockPos2, LEAVES, structureBox);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockPos blockPos3 = blockPos.up(u);
                    if (m_1598654(c_3994775, blockPos3) || m_2933732(c_3994775, blockPos3)) {
                        this.setBlockState(set, c_3994775, blockPos3, LOG, structureBox);
                    }
                }

                for (int v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; v++) {
                    int w = v - (blockPos.getY() + i);
                    int x = 2 - w / 2;
                    BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                    for (int y = blockPos.getX() - x; y <= blockPos.getX() + x; y++) {
                        for (int z = blockPos.getZ() - x; z <= blockPos.getZ() + x; z++) {
                            mutable2.set(y, v, z);
                            if (m_8104219(c_3994775, mutable2)) {
                                BlockPos blockPos4 = mutable2.west();
                                BlockPos blockPos5 = mutable2.east();
                                BlockPos blockPos6 = mutable2.north();
                                BlockPos blockPos7 = mutable2.south();
                                if (random.nextInt(4) == 0 && m_6934384(c_3994775, blockPos4)) {
                                    this.placeVines(c_3994775, blockPos4, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && m_6934384(c_3994775, blockPos5)) {
                                    this.placeVines(c_3994775, blockPos5, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && m_6934384(c_3994775, blockPos6)) {
                                    this.placeVines(c_3994775, blockPos6, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && m_6934384(c_3994775, blockPos7)) {
                                    this.placeVines(c_3994775, blockPos7, VineBlock.NORTH);
                                }
                            }
                        }
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void placeVines(C_3994775 c_3994775, BlockPos blockPos, BooleanProperty booleanProperty) {
        BlockState blockState = Blocks.VINE.defaultState().set(booleanProperty, true);
        this.setBlockState(c_3994775, blockPos, blockState);
        int i = 4;

        for (BlockPos var6 = blockPos.down(); m_6934384(c_3994775, var6) && i > 0; i--) {
            this.setBlockState(c_3994775, var6, blockState);
            var6 = var6.down();
        }
    }
}

