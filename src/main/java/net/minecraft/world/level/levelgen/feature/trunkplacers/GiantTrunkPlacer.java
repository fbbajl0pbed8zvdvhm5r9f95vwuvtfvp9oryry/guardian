package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class GiantTrunkPlacer extends TrunkPlacer {
    public static final Codec<GiantTrunkPlacer> CODEC = RecordCodecBuilder.create(instance -> trunkPlacerParts(instance).apply(instance, GiantTrunkPlacer::new));

    public GiantTrunkPlacer(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.GIANT_TRUNK_PLACER;
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> biConsumer, Random random, int freeTreeHeight, BlockPos pos, TreeConfiguration config
    ) {
        BlockPos blockPos = pos.below();
        setDirtAt(level, biConsumer, random, blockPos, config);
        setDirtAt(level, biConsumer, random, blockPos.east(), config);
        setDirtAt(level, biConsumer, random, blockPos.south(), config);
        setDirtAt(level, biConsumer, random, blockPos.south().east(), config);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < freeTreeHeight; i++) {
            placeLogIfFreeWithOffset(level, biConsumer, random, mutableBlockPos, config, pos, 0, i, 0);
            if (i < freeTreeHeight - 1) {
                placeLogIfFreeWithOffset(level, biConsumer, random, mutableBlockPos, config, pos, 1, i, 0);
                placeLogIfFreeWithOffset(level, biConsumer, random, mutableBlockPos, config, pos, 1, i, 1);
                placeLogIfFreeWithOffset(level, biConsumer, random, mutableBlockPos, config, pos, 0, i, 1);
            }
        }

        return ImmutableList.of(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, true));
    }

    private static void placeLogIfFreeWithOffset(
        LevelSimulatedReader level,
        BiConsumer<BlockPos, BlockState> biConsumer,
        Random random,
        BlockPos.MutableBlockPos pos,
        TreeConfiguration config,
        BlockPos offsetPos,
        int offsetX,
        int offsetY,
        int offsetZ
    ) {
        pos.setWithOffset(offsetPos, offsetX, offsetY, offsetZ);
        placeLogIfFree(level, biConsumer, random, pos, config);
    }
}

