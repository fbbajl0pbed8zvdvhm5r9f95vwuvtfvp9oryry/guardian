package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class DarkOakTrunkPlacer extends TrunkPlacer {
    public static final Codec<DarkOakTrunkPlacer> CODEC = RecordCodecBuilder.create((instance) -> {
        return trunkPlacerParts(instance).apply(instance, (Function3)(DarkOakTrunkPlacer::new));
    });

    public DarkOakTrunkPlacer(int i, int j, int k) {
        super(i, j, k);
    }

    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.DARK_OAK_TRUNK_PLACER;
    }

    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedRW levelSimulatedRW, Random random, int i, BlockPos blockPos, Set<BlockPos> set, BoundingBox boundingBox, TreeConfiguration treeConfiguration) {
        List<FoliagePlacer.FoliageAttachment> list = Lists.newArrayList();
        BlockPos blockPos2 = blockPos.below();
        setDirtAt(levelSimulatedRW, random, blockPos2, treeConfiguration);
        setDirtAt(levelSimulatedRW, random, blockPos2.east(), treeConfiguration);
        setDirtAt(levelSimulatedRW, random, blockPos2.south(), treeConfiguration);
        setDirtAt(levelSimulatedRW, random, blockPos2.south().east(), treeConfiguration);
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int j = i - random.nextInt(4);
        int k = 2 - random.nextInt(3);
        int l = blockPos.getX();
        int m = blockPos.getY();
        int n = blockPos.getZ();
        int o = l;
        int p = n;
        int q = m + i - 1;

        int t;
        int u;
        for(t = 0; t < i; ++t) {
            if (t >= j && k > 0) {
                o += direction.getStepX();
                p += direction.getStepZ();
                --k;
            }

            u = m + t;
            BlockPos blockPos3 = new BlockPos(o, u, p);
            if (TreeFeature.isAirOrLeaves(levelSimulatedRW, blockPos3)) {
                placeLog(levelSimulatedRW, random, blockPos3, set, boundingBox, treeConfiguration);
                placeLog(levelSimulatedRW, random, blockPos3.east(), set, boundingBox, treeConfiguration);
                placeLog(levelSimulatedRW, random, blockPos3.south(), set, boundingBox, treeConfiguration);
                placeLog(levelSimulatedRW, random, blockPos3.east().south(), set, boundingBox, treeConfiguration);
            }
        }

        list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(o, q, p), 0, true));

        for(t = -1; t <= 2; ++t) {
            for(u = -1; u <= 2; ++u) {
                if ((t < 0 || t > 1 || u < 0 || u > 1) && random.nextInt(3) <= 0) {
                    int v = random.nextInt(3) + 2;

                    for(int w = 0; w < v; ++w) {
                        placeLog(levelSimulatedRW, random, new BlockPos(l + t, q - w - 1, n + u), set, boundingBox, treeConfiguration);
                    }

                    list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(o + t, q, p + u), 0, false));
                }
            }
        }

        return list;
    }
}

