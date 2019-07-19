package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.ModifiableWorld;

public class OakTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.OAK_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.getDefaultState();
    protected final int height;
    private final boolean hasVinesAndCocoa;
    private final BlockState log;
    private final BlockState leaves;

    public OakTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory, boolean emitNeighborBlockUpdates) {
        this(configFactory, emitNeighborBlockUpdates, 4, LOG, LEAVES, false);
    }

    public OakTreeFeature(
        Function<Dynamic<?>, ? extends DefaultFeatureConfig> function, boolean bl, int height, BlockState log, BlockState leaves, boolean hasVinesAndCocoa
    ) {
        super(function, bl);
        this.height = height;
        this.log = log;
        this.leaves = leaves;
        this.hasVinesAndCocoa = hasVinesAndCocoa;
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = this.getTreeHeight(random);
        boolean bl = true;
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            for (int j = pos.getY(); j <= pos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == pos.getY()) {
                    k = 0;
                }

                if (j >= pos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = pos.getX() - k; l <= pos.getX() + k && bl; l++) {
                    for (int m = pos.getZ() - k; m <= pos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!canTreeReplace(world, mutable.set(l, j, m))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (isDirtOrGrass(world, pos.down()) && pos.getY() < 256 - i - 1) {
                this.setToDirt(world, pos.down());
                int n = 3;
                int o = 0;

                for (int p = pos.getY() - 3 + i; p <= pos.getY() + i; p++) {
                    int q = p - (pos.getY() + i);
                    int r = 1 - q / 2;

                    for (int s = pos.getX() - r; s <= pos.getX() + r; s++) {
                        int t = s - pos.getX();

                        for (int u = pos.getZ() - r; u <= pos.getZ() + r; u++) {
                            int v = u - pos.getZ();
                            if (Math.abs(t) != r || Math.abs(v) != r || random.nextInt(2) != 0 && q != 0) {
                                BlockPos blockPos = new BlockPos(s, p, u);
                                if (isAirOrLeaves(world, blockPos) || isReplaceablePlant(world, blockPos)) {
                                    this.setBlockState(logPositions, world, blockPos, this.leaves, blockBox);
                                }
                            }
                        }
                    }
                }

                for (int w = 0; w < i; w++) {
                    if (isAirOrLeaves(world, pos.up(w)) || isReplaceablePlant(world, pos.up(w))) {
                        this.setBlockState(logPositions, world, pos.up(w), this.log, blockBox);
                        if (this.hasVinesAndCocoa && w > 0) {
                            if (random.nextInt(3) > 0 && isAir(world, pos.add(-1, w, 0))) {
                                this.makeVine(world, pos.add(-1, w, 0), VineBlock.EAST);
                            }

                            if (random.nextInt(3) > 0 && isAir(world, pos.add(1, w, 0))) {
                                this.makeVine(world, pos.add(1, w, 0), VineBlock.WEST);
                            }

                            if (random.nextInt(3) > 0 && isAir(world, pos.add(0, w, -1))) {
                                this.makeVine(world, pos.add(0, w, -1), VineBlock.SOUTH);
                            }

                            if (random.nextInt(3) > 0 && isAir(world, pos.add(0, w, 1))) {
                                this.makeVine(world, pos.add(0, w, 1), VineBlock.NORTH);
                            }
                        }
                    }
                }

                if (this.hasVinesAndCocoa) {
                    for (int x = pos.getY() - 3 + i; x <= pos.getY() + i; x++) {
                        int y = x - (pos.getY() + i);
                        int z = 2 - y / 2;
                        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                        for (int ab = pos.getX() - z; ab <= pos.getX() + z; ab++) {
                            for (int bb = pos.getZ() - z; bb <= pos.getZ() + z; bb++) {
                                mutable2.set(ab, x, bb);
                                if (isLeaves(world, mutable2)) {
                                    BlockPos blockPos2 = mutable2.west();
                                    BlockPos blockPos3 = mutable2.east();
                                    BlockPos blockPos4 = mutable2.north();
                                    BlockPos blockPos5 = mutable2.south();
                                    if (random.nextInt(4) == 0 && isAir(world, blockPos2)) {
                                        this.makeVineColumn(world, blockPos2, VineBlock.EAST);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(world, blockPos3)) {
                                        this.makeVineColumn(world, blockPos3, VineBlock.WEST);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(world, blockPos4)) {
                                        this.makeVineColumn(world, blockPos4, VineBlock.SOUTH);
                                    }

                                    if (random.nextInt(4) == 0 && isAir(world, blockPos5)) {
                                        this.makeVineColumn(world, blockPos5, VineBlock.NORTH);
                                    }
                                }
                            }
                        }
                    }

                    if (random.nextInt(5) == 0 && i > 5) {
                        for (int cb = 0; cb < 2; cb++) {
                            for (Direction direction : Direction.Type.HORIZONTAL) {
                                if (random.nextInt(4 - cb) == 0) {
                                    Direction direction2 = direction.getOpposite();
                                    this.makeCocoa(world, random.nextInt(3), pos.add(direction2.getOffsetX(), i - 5 + cb, direction2.getOffsetZ()), direction);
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
        return this.height + random.nextInt(3);
    }

    private void makeCocoa(ModifiableWorld worlf, int age, BlockPos pos, Direction direction) {
        this.setBlockState(worlf, pos, Blocks.COCOA.getDefaultState().with(CocoaBlock.AGE, age).with(CocoaBlock.FACING, direction));
    }

    private void makeVine(ModifiableWorld world, BlockPos pos, BooleanProperty directionProperty) {
        this.setBlockState(world, pos, Blocks.VINE.getDefaultState().with(directionProperty, true));
    }

    private void makeVineColumn(ModifiableTestableWorld world, BlockPos pos, BooleanProperty directionProperty) {
        this.makeVine(world, pos, directionProperty);
        int i = 4;

        for (BlockPos var5 = pos.down(); isAir(world, var5) && i > 0; i--) {
            this.makeVine(world, var5, directionProperty);
            var5 = var5.down();
        }
    }
}

