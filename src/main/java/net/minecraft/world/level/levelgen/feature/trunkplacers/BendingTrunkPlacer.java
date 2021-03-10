package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.UniformInt;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class BendingTrunkPlacer extends TrunkPlacer {
    public static final Codec<BendingTrunkPlacer> CODEC = RecordCodecBuilder.create((instance) -> {
        return trunkPlacerParts(instance).and(instance.group(Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("min_height_for_leaves", 1).forGetter((bendingTrunkPlacer) -> {
            return bendingTrunkPlacer.minHeightForLeaves;
        }), UniformInt.codec(1, 32, 32).fieldOf("bend_length").forGetter((bendingTrunkPlacer) -> {
            return bendingTrunkPlacer.bendLength;
        }))).apply(instance, (Function5)(BendingTrunkPlacer::new));
    });
    private final int minHeightForLeaves;
    private final UniformInt bendLength;

    public BendingTrunkPlacer(int i, int j, int k, int l, UniformInt uniformInt) {
        super(i, j, k);
        this.minHeightForLeaves = l;
        this.bendLength = uniformInt;
    }

    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.BENDING_TRUNK_PLACER;
    }

    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedRW levelSimulatedRW, Random random, int i, BlockPos blockPos, Set<BlockPos> set, BoundingBox boundingBox, TreeConfiguration treeConfiguration) {
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int j = i - 1;
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        BlockPos blockPos2 = mutableBlockPos.below();
        setDirtAt(levelSimulatedRW, random, blockPos2, treeConfiguration);
        List<FoliagePlacer.FoliageAttachment> list = Lists.newArrayList();

        int k;
        for(k = 0; k <= j; ++k) {
            if (k + 1 >= j + random.nextInt(2)) {
                mutableBlockPos.move(direction);
            }

            if (TreeFeature.validTreePos(levelSimulatedRW, mutableBlockPos)) {
                placeLog(levelSimulatedRW, random, mutableBlockPos, set, boundingBox, treeConfiguration);
            }

            if (k >= this.minHeightForLeaves) {
                list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.immutable(), 0, false));
            }

            mutableBlockPos.move(Direction.UP);
        }

        k = this.bendLength.sample(random);

        for(int m = 0; m <= k; ++m) {
            if (TreeFeature.validTreePos(levelSimulatedRW, mutableBlockPos)) {
                placeLog(levelSimulatedRW, random, mutableBlockPos, set, boundingBox, treeConfiguration);
            }

            list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.immutable(), 0, false));
            mutableBlockPos.move(direction);
        }

        return list;
    }
}

