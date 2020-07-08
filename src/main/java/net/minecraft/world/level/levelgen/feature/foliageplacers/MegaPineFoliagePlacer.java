package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.UniformInt;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class MegaPineFoliagePlacer extends FoliagePlacer {
    public static final Codec<MegaPineFoliagePlacer> CODEC = RecordCodecBuilder.create((instance) -> {
        return foliagePlacerParts(instance).and((App)UniformInt.codec(0, 16, 8).fieldOf("crown_height").forGetter((megaPineFoliagePlacer) -> {
            return megaPineFoliagePlacer.crownHeight;
        })).apply(instance, (Function3)(MegaPineFoliagePlacer::new));
    });
    private final UniformInt crownHeight;

    public MegaPineFoliagePlacer(UniformInt uniformInt, UniformInt uniformInt2, UniformInt uniformInt3) {
        super(uniformInt, uniformInt2);
        this.crownHeight = uniformInt3;
    }

    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.MEGA_PINE_FOLIAGE_PLACER;
    }

    protected void createFoliage(LevelSimulatedRW levelSimulatedRW, Random random, TreeConfiguration treeConfiguration, int i, FoliagePlacer.FoliageAttachment foliageAttachment, int j, int k, Set<BlockPos> set, int l, BoundingBox boundingBox) {
        BlockPos blockPos = foliageAttachment.foliagePos();
        int m = 0;

        for(int n = blockPos.getY() - j + l; n <= blockPos.getY() + l; ++n) {
            int o = blockPos.getY() - n;
            int p = k + foliageAttachment.radiusOffset() + Mth.floor((float)o / (float)j * 3.5F);
            int r;
            if (o > 0 && p == m && (n & 1) == 0) {
                r = p + 1;
            } else {
                r = p;
            }

            this.placeLeavesRow(levelSimulatedRW, random, treeConfiguration, new BlockPos(blockPos.getX(), n, blockPos.getZ()), r, set, 0, foliageAttachment.doubleTrunk(), boundingBox);
            m = p;
        }

    }

    public int foliageHeight(Random random, int i, TreeConfiguration treeConfiguration) {
        return this.crownHeight.sample(random);
    }

    protected boolean shouldSkipLocation(Random random, int i, int j, int k, int l, boolean bl) {
        if (i + k >= 7) {
            return true;
        } else {
            return i * i + k * k > l * l;
        }
    }
}

