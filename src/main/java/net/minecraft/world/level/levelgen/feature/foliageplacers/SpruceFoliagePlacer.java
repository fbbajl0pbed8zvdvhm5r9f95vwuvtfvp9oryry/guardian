package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class SpruceFoliagePlacer extends FoliagePlacer {
    public static final Codec<SpruceFoliagePlacer> CODEC = RecordCodecBuilder.create(
        instance -> foliagePlacerParts(instance)
            .and(IntProvider.codec(0, 24).fieldOf("trunk_height").forGetter(spruceFoliagePlacer -> spruceFoliagePlacer.trunkHeight))
            .apply(instance, SpruceFoliagePlacer::new)
    );
    private final IntProvider trunkHeight;

    public SpruceFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider trunkHeight) {
        super(radius, offset);
        this.trunkHeight = trunkHeight;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.SPRUCE_FOLIAGE_PLACER;
    }

    @Override
    protected void createFoliage(
        LevelSimulatedReader level,
        BiConsumer<BlockPos, BlockState> biConsumer,
        Random random,
        TreeConfiguration config,
        int i,
        FoliagePlacer.FoliageAttachment foliageAttachment,
        int j,
        int k,
        int l
    ) {
        BlockPos blockPos = foliageAttachment.pos();
        int m = random.nextInt(2);
        int n = 1;
        int o = 0;

        for (int p = l; p >= -j; p--) {
            this.placeLeavesRow(level, biConsumer, random, config, blockPos, m, p, foliageAttachment.doubleTrunk());
            if (m >= n) {
                m = o;
                o = 1;
                n = Math.min(n + 1, k + foliageAttachment.radiusOffset());
            } else {
                m++;
            }
        }
    }

    @Override
    public int foliageHeight(Random random, int height, TreeConfiguration config) {
        return Math.max(4, height - this.trunkHeight.sample(random));
    }

    @Override
    protected boolean shouldSkipLocation(Random random, int i, int j, int k, int l, boolean bl) {
        return i == l && k == l && l > 0;
    }
}

