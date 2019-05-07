package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableWorld;
import net.minecraft.world.gen.structure.StructureBox;

public class TreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState DEFAULT_LOG = Blocks.OAK_LOG.defaultState();
    private static final BlockState DEFAULT_LEAVES = Blocks.OAK_LEAVES.defaultState();
    protected final int baseHeight;
    private final boolean placeVines;
    private final BlockState log;
    private final BlockState leaves;

    public TreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl) {
        this(function, bl, 4, DEFAULT_LOG, DEFAULT_LEAVES, false);
    }

    public TreeFeature(
        Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2
    ) {
        super(function, bl);
        this.baseHeight = i;
        this.log = blockState;
        this.leaves = blockState2;
        this.placeVines = bl2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, C_97772630 c_97772630, Random random, BlockPos blockPos, StructureBox structureBox) {
        int i = this.getTreeHeight(random);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!m_11495834(c_97772630, mutable.set(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (m_81421218(c_97772630, blockPos.down()) && blockPos.getY() < 256 - i - 1) {
                this.m_15780585(c_97772630, blockPos.down());
                int n = 3;
                int o = 0;

                for (int p = blockPos.getY() - 3 + i; p <= blockPos.getY() + i; p++) {
                    int q = p - (blockPos.getY() + i);
                    int r = 1 - q / 2;

                    for (int s = blockPos.getX() - r; s <= blockPos.getX() + r; s++) {
                        int t = s - blockPos.getX();

                        for (int u = blockPos.getZ() - r; u <= blockPos.getZ() + r; u++) {
                            int v = u - blockPos.getZ();
                            if (Math.abs(t) != r || Math.abs(v) != r || random.nextInt(2) != 0 && q != 0) {
                                BlockPos blockPos2 = new BlockPos(s, p, u);
                                if (m_97620912(c_97772630, blockPos2) || m_14290139(c_97772630, blockPos2)) {
                                    this.setBlockState(set, c_97772630, blockPos2, this.leaves, structureBox);
                                }
                            }
                        }
                    }
                }

                for (int w = 0; w < i; w++) {
                    if (m_97620912(c_97772630, blockPos.up(w)) || m_14290139(c_97772630, blockPos.up(w))) {
                        this.setBlockState(set, c_97772630, blockPos.up(w), this.log, structureBox);
                        if (this.placeVines && w > 0) {
                            if (random.nextInt(3) > 0 && m_65628508(c_97772630, blockPos.add(-1, w, 0))) {
                                this.placeVine(c_97772630, blockPos.add(-1, w, 0), VineBlock.EAST);
                            }

                            if (random.nextInt(3) > 0 && m_65628508(c_97772630, blockPos.add(1, w, 0))) {
                                this.placeVine(c_97772630, blockPos.add(1, w, 0), VineBlock.WEST);
                            }

                            if (random.nextInt(3) > 0 && m_65628508(c_97772630, blockPos.add(0, w, -1))) {
                                this.placeVine(c_97772630, blockPos.add(0, w, -1), VineBlock.SOUTH);
                            }

                            if (random.nextInt(3) > 0 && m_65628508(c_97772630, blockPos.add(0, w, 1))) {
                                this.placeVine(c_97772630, blockPos.add(0, w, 1), VineBlock.NORTH);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int x = blockPos.getY() - 3 + i; x <= blockPos.getY() + i; x++) {
                        int y = x - (blockPos.getY() + i);
                        int z = 2 - y / 2;
                        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                        for (int ab = blockPos.getX() - z; ab <= blockPos.getX() + z; ab++) {
                            for (int bb = blockPos.getZ() - z; bb <= blockPos.getZ() + z; bb++) {
                                mutable2.set(ab, x, bb);
                                if (m_57648954(c_97772630, mutable2)) {
                                    BlockPos blockPos3 = mutable2.west();
                                    BlockPos blockPos4 = mutable2.east();
                                    BlockPos blockPos5 = mutable2.north();
                                    BlockPos blockPos6 = mutable2.south();
                                    if (random.nextInt(4) == 0 && m_65628508(c_97772630, blockPos3)) {
                                        this.placeVines(c_97772630, blockPos3, VineBlock.EAST);
                                    }

                                    if (random.nextInt(4) == 0 && m_65628508(c_97772630, blockPos4)) {
                                        this.placeVines(c_97772630, blockPos4, VineBlock.WEST);
                                    }

                                    if (random.nextInt(4) == 0 && m_65628508(c_97772630, blockPos5)) {
                                        this.placeVines(c_97772630, blockPos5, VineBlock.SOUTH);
                                    }

                                    if (random.nextInt(4) == 0 && m_65628508(c_97772630, blockPos6)) {
                                        this.placeVines(c_97772630, blockPos6, VineBlock.NORTH);
                                    }
                                }
                            }
                        }
                    }

                    if (random.nextInt(5) == 0 && i > 5) {
                        for (int cb = 0; cb < 2; cb++) {
                            for (Direction direction : Direction.Plane.HORIZONTAL) {
                                if (random.nextInt(4 - cb) == 0) {
                                    Direction direction2 = direction.getOpposite();
                                    this.placeCocoa(
                                        c_97772630, random.nextInt(3), blockPos.add(direction2.getOffsetX(), i - 5 + cb, direction2.getOffsetZ()), direction
                                    );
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

    protected int getTreeHeight(Random random) {
        return this.baseHeight + random.nextInt(3);
    }

    private void placeCocoa(ModifiableWorld modifiableWorld, int i, BlockPos blockPos, Direction direction) {
        this.setBlockState(modifiableWorld, blockPos, Blocks.COCOA.defaultState().set(CocoaBlock.AGE, i).set(CocoaBlock.FACING, direction));
    }

    private void placeVine(ModifiableWorld modifiableWorld, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.setBlockState(modifiableWorld, blockPos, Blocks.VINE.defaultState().set(booleanProperty, true));
    }

    private void placeVines(C_97772630 c_97772630, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.placeVine(c_97772630, blockPos, booleanProperty);
        int i = 4;

        for (BlockPos var5 = blockPos.down(); m_65628508(c_97772630, var5) && i > 0; i--) {
            this.placeVine(c_97772630, var5, booleanProperty);
            var5 = var5.down();
        }
    }
}

