package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class MangroveRootPlacer extends RootPlacer {
    public static final int ROOT_WIDTH_LIMIT = 8;
    public static final int ROOT_LENGTH_LIMIT = 15;
    public static final Codec<MangroveRootPlacer> CODEC = RecordCodecBuilder.create(
        instance -> rootPlacerParts(instance)
            .and(MangroveRootPlacement.CODEC.fieldOf("mangrove_root_placement").forGetter(mangroveRootPlacer -> mangroveRootPlacer.mangroveRootPlacement))
            .apply(instance, MangroveRootPlacer::new)
    );
    private final MangroveRootPlacement mangroveRootPlacement;

    public MangroveRootPlacer(
        IntProvider trunkOffset, BlockStateProvider rootProvider, Optional<AboveRootPlacement> aboveRootPlacement, MangroveRootPlacement mangroveRootPlacement
    ) {
        super(trunkOffset, rootProvider, aboveRootPlacement);
        this.mangroveRootPlacement = mangroveRootPlacement;
    }

    @Override
    public boolean placeRoots(
        LevelSimulatedReader level,
        BiConsumer<BlockPos, BlockState> biConsumer,
        RandomSource random,
        BlockPos blockPos,
        BlockPos blockPos2,
        TreeConfiguration treeConfig
    ) {
        List<BlockPos> list = Lists.newArrayList();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();

        while (mutableBlockPos.getY() < blockPos2.getY()) {
            if (!this.canPlaceRoot(level, mutableBlockPos)) {
                return false;
            }

            mutableBlockPos.move(Direction.UP);
        }

        list.add(blockPos2.below());

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos3 = blockPos2.relative(direction);
            List<BlockPos> list2 = Lists.newArrayList();
            if (!this.simulateRoots(level, random, blockPos3, direction, blockPos2, list2, 0)) {
                return false;
            }

            list.addAll(list2);
            list.add(blockPos2.relative(direction));
        }

        for (BlockPos blockPos4 : list) {
            this.placeRoot(level, biConsumer, random, blockPos4, treeConfig);
        }

        return true;
    }

    private boolean simulateRoots(
        LevelSimulatedReader level, RandomSource random, BlockPos blockPos, Direction direction, BlockPos blockPos2, List<BlockPos> list, int length
    ) {
        int i = this.mangroveRootPlacement.maxRootLength();
        if (length != i && list.size() <= i) {
            for (BlockPos blockPos3 : this.potentialRootPositions(blockPos, direction, random, blockPos2)) {
                if (this.canPlaceRoot(level, blockPos3)) {
                    list.add(blockPos3);
                    if (!this.simulateRoots(level, random, blockPos3, direction, blockPos2, list, length + 1)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected List<BlockPos> potentialRootPositions(BlockPos blockPos, Direction direction, RandomSource random, BlockPos blockPos2) {
        BlockPos blockPos3 = blockPos.below();
        BlockPos blockPos4 = blockPos.relative(direction);
        int i = blockPos.distManhattan(blockPos2);
        int j = this.mangroveRootPlacement.maxRootWidth();
        float f = this.mangroveRootPlacement.randomSkewChance();
        if (i > j - 3 && i <= j) {
            return random.nextFloat() < f ? List.of(blockPos3, blockPos4.below()) : List.of(blockPos3);
        } else if (i > j) {
            return List.of(blockPos3);
        } else if (random.nextFloat() < f) {
            return List.of(blockPos3);
        } else {
            return random.nextBoolean() ? List.of(blockPos4) : List.of(blockPos3);
        }
    }

    @Override
    protected boolean canPlaceRoot(LevelSimulatedReader level, BlockPos pos) {
        return super.canPlaceRoot(level, pos) || level.isStateAtPosition(pos, blockState -> blockState.is(this.mangroveRootPlacement.canGrowThrough()));
    }

    @Override
    protected void placeRoot(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource random, BlockPos pos, TreeConfiguration treeConfig
    ) {
        if (level.isStateAtPosition(pos, blockStatex -> blockStatex.is(this.mangroveRootPlacement.muddyRootsIn()))) {
            BlockState blockState = this.mangroveRootPlacement.muddyRootsProvider().getState(random, pos);
            biConsumer.accept(pos, this.getPotentiallyWaterloggedState(level, pos, blockState));
        } else {
            super.placeRoot(level, biConsumer, random, pos, treeConfig);
        }
    }

    @Override
    protected RootPlacerType<?> type() {
        return RootPlacerType.MANGROVE_ROOT_PLACER;
    }
}

