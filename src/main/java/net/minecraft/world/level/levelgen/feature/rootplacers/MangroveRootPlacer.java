package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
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
    public static final Codec<MangroveRootPlacer> CODEC = RecordCodecBuilder.create((instance) -> {
        return rootPlacerParts(instance).and((App)MangroveRootPlacement.CODEC.fieldOf("mangrove_root_placement").forGetter((mangroveRootPlacer) -> {
            return mangroveRootPlacer.mangroveRootPlacement;
        })).apply(instance, (Function4)(MangroveRootPlacer::new));
    });
    private final MangroveRootPlacement mangroveRootPlacement;

    public MangroveRootPlacer(IntProvider intProvider, BlockStateProvider blockStateProvider, Optional<AboveRootPlacement> optional, MangroveRootPlacement mangroveRootPlacement) {
        super(intProvider, blockStateProvider, optional);
        this.mangroveRootPlacement = mangroveRootPlacement;
    }

    public boolean placeRoots(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, BlockPos blockPos, BlockPos blockPos2, TreeConfiguration treeConfiguration) {
        List<BlockPos> list = Lists.newArrayList();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();

        while(mutableBlockPos.getY() < blockPos2.getY()) {
            if (!this.canPlaceRoot(levelSimulatedReader, mutableBlockPos)) {
                return false;
            }

            mutableBlockPos.move(Direction.UP);
        }

        list.add(blockPos2.below());
        Iterator var9 = Direction.Plane.HORIZONTAL.iterator();

        while(var9.hasNext()) {
            Direction direction = (Direction)var9.next();
            BlockPos blockPos3 = blockPos2.relative(direction);
            List<BlockPos> list2 = Lists.newArrayList();
            if (!this.simulateRoots(levelSimulatedReader, randomSource, blockPos3, direction, blockPos2, list2, 0)) {
                return false;
            }

            list.addAll(list2);
            list.add(blockPos2.relative(direction));
        }

        var9 = list.iterator();

        while(var9.hasNext()) {
            BlockPos blockPos4 = (BlockPos)var9.next();
            this.placeRoot(levelSimulatedReader, biConsumer, randomSource, blockPos4, treeConfiguration);
        }

        return true;
    }

    private boolean simulateRoots(LevelSimulatedReader levelSimulatedReader, RandomSource randomSource, BlockPos blockPos, Direction direction, BlockPos blockPos2, List<BlockPos> list, int i) {
        int j = this.mangroveRootPlacement.maxRootLength();
        if (i != j && list.size() <= j) {
            List<BlockPos> list2 = this.potentialRootPositions(blockPos, direction, randomSource, blockPos2);
            Iterator var10 = list2.iterator();

            while(var10.hasNext()) {
                BlockPos blockPos3 = (BlockPos)var10.next();
                if (this.canPlaceRoot(levelSimulatedReader, blockPos3)) {
                    list.add(blockPos3);
                    if (!this.simulateRoots(levelSimulatedReader, randomSource, blockPos3, direction, blockPos2, list, i + 1)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected List<BlockPos> potentialRootPositions(BlockPos blockPos, Direction direction, RandomSource randomSource, BlockPos blockPos2) {
        BlockPos blockPos3 = blockPos.below();
        BlockPos blockPos4 = blockPos.relative(direction);
        int i = blockPos.distManhattan(blockPos2);
        int j = this.mangroveRootPlacement.maxRootWidth();
        float f = this.mangroveRootPlacement.randomSkewChance();
        if (i > j - 3 && i <= j) {
            return randomSource.nextFloat() < f ? List.of(blockPos3, blockPos4.below()) : List.of(blockPos3);
        } else if (i > j) {
            return List.of(blockPos3);
        } else if (randomSource.nextFloat() < f) {
            return List.of(blockPos3);
        } else {
            return randomSource.nextBoolean() ? List.of(blockPos4) : List.of(blockPos3);
        }
    }

    protected boolean canPlaceRoot(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos) {
        return super.canPlaceRoot(levelSimulatedReader, blockPos) || levelSimulatedReader.isStateAtPosition(blockPos, (blockState) -> {
            return blockState.is(this.mangroveRootPlacement.canGrowThrough());
        });
    }

    protected void placeRoot(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, BlockPos blockPos, TreeConfiguration treeConfiguration) {
        if (levelSimulatedReader.isStateAtPosition(blockPos, (blockStatex) -> {
            return blockStatex.is(this.mangroveRootPlacement.muddyRootsIn());
        })) {
            BlockState blockState = this.mangroveRootPlacement.muddyRootsProvider().getState(randomSource, blockPos);
            biConsumer.accept(blockPos, this.getPotentiallyWaterloggedState(levelSimulatedReader, blockPos, blockState));
        } else {
            super.placeRoot(levelSimulatedReader, biConsumer, randomSource, blockPos, treeConfiguration);
        }

    }

    protected RootPlacerType<?> type() {
        return RootPlacerType.MANGROVE_ROOT_PLACER;
    }
}

