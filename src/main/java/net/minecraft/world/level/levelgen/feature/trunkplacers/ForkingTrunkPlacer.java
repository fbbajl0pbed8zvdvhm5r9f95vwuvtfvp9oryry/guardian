package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class ForkingTrunkPlacer extends TrunkPlacer {
    public static final Codec<ForkingTrunkPlacer> CODEC = RecordCodecBuilder.create(
        instance -> trunkPlacerParts(instance).apply(instance, ForkingTrunkPlacer::new)
    );

    public ForkingTrunkPlacer(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.FORKING_TRUNK_PLACER;
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, Random random, int freeTreeHeight, BlockPos pos, TreeConfiguration config
    ) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        List<FoliagePlacer.FoliageAttachment> list = Lists.newArrayList();
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int i = freeTreeHeight - random.nextInt(4) - 1;
        int j = 3 - random.nextInt(3);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int k = pos.getX();
        int l = pos.getZ();
        int m = 0;

        for (int n = 0; n < freeTreeHeight; n++) {
            int o = pos.getY() + n;
            if (n >= i && j > 0) {
                k += direction.getStepX();
                l += direction.getStepZ();
                j--;
            }

            if (placeLog(level, blockSetter, random, mutableBlockPos.set(k, o, l), config)) {
                m = o + 1;
            }
        }

        list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(k, m, l), 1, false));
        k = pos.getX();
        l = pos.getZ();
        Direction direction2 = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (direction2 != direction) {
            int p = i - random.nextInt(2) - 1;
            int q = 1 + random.nextInt(3);
            m = 0;

            for (int r = p; r < freeTreeHeight && q > 0; q--) {
                if (r >= 1) {
                    int s = pos.getY() + r;
                    k += direction2.getStepX();
                    l += direction2.getStepZ();
                    if (placeLog(level, blockSetter, random, mutableBlockPos.set(k, s, l), config)) {
                        m = s + 1;
                    }
                }

                r++;
            }

            if (m > 1) {
                list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(k, m, l), 0, false));
            }
        }

        return list;
    }
}

