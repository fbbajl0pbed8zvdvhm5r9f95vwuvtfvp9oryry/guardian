package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class PineFoliagePlacer extends FoliagePlacer {
    public static final Codec<PineFoliagePlacer> CODEC = RecordCodecBuilder.create((instance) -> {
        return foliagePlacerParts(instance).and(instance.group(Codec.INT.fieldOf("height").forGetter((pineFoliagePlacer) -> {
            return pineFoliagePlacer.height;
        }), Codec.INT.fieldOf("height_random").forGetter((pineFoliagePlacer) -> {
            return pineFoliagePlacer.heightRandom;
        }))).apply(instance, (Function6)(PineFoliagePlacer::new));
    });
    private final int height;
    private final int heightRandom;

    public PineFoliagePlacer(int i, int j, int k, int l, int m, int n) {
        super(i, j, k, l);
        this.height = m;
        this.heightRandom = n;
    }

    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.PINE_FOLIAGE_PLACER;
    }

    protected void createFoliage(LevelSimulatedRW levelSimulatedRW, Random random, TreeConfiguration treeConfiguration, int i, FoliagePlacer.FoliageAttachment foliageAttachment, int j, int k, Set<BlockPos> set, int l, BoundingBox boundingBox) {
        int m = 0;

        for(int n = l; n >= l - j; --n) {
            this.placeLeavesRow(levelSimulatedRW, random, treeConfiguration, foliageAttachment.foliagePos(), m, set, n, foliageAttachment.doubleTrunk(), boundingBox);
            if (m >= 1 && n == l - j + 1) {
                --m;
            } else if (m < k + foliageAttachment.radiusOffset()) {
                ++m;
            }
        }

    }

    public int foliageRadius(Random random, int i) {
        return super.foliageRadius(random, i) + random.nextInt(i + 1);
    }

    public int foliageHeight(Random random, int i, TreeConfiguration treeConfiguration) {
        return this.height + random.nextInt(this.heightRandom + 1);
    }

    protected boolean shouldSkipLocation(Random random, int i, int j, int k, int l, boolean bl) {
        return i == l && k == l && l > 0;
    }
}

