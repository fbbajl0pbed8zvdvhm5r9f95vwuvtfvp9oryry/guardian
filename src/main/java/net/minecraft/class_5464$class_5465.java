package net.minecraft;

import com.google.common.collect.ImmutableSet;
import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.BlockPileFeatureConfig;
import net.minecraft.world.gen.feature.RandomPatchFeatureConfig;
import net.minecraft.world.gen.feature.SpringFeatureConfig;
import net.minecraft.world.gen.placer.ColumnPlacer;
import net.minecraft.world.gen.placer.DoublePlantPlacer;
import net.minecraft.world.gen.placer.SimpleBlockPlacer;
import net.minecraft.world.gen.stateprovider.SimpleBlockStateProvider;
import net.minecraft.world.gen.stateprovider.WeightedBlockStateProvider;

public final class class_5464$class_5465 {
    public static final RandomPatchFeatureConfig field_26141 = new RandomPatchFeatureConfig.Builder(
            new SimpleBlockStateProvider(class_5464$class_5467.field_26200), SimpleBlockPlacer.INSTANCE
        )
        .tries(32)
        .build();
    public static final RandomPatchFeatureConfig field_26142 = new RandomPatchFeatureConfig.Builder(
            new WeightedBlockStateProvider().addState(class_5464$class_5467.field_26200, 1).addState(class_5464$class_5467.field_26227, 4),
            SimpleBlockPlacer.INSTANCE
        )
        .tries(32)
        .build();
    public static final RandomPatchFeatureConfig field_26143 = new RandomPatchFeatureConfig.Builder(
            new WeightedBlockStateProvider().addState(class_5464$class_5467.field_26200, 3).addState(class_5464$class_5467.field_26227, 1),
            SimpleBlockPlacer.INSTANCE
        )
        .blacklist(ImmutableSet.of(class_5464$class_5467.field_26228))
        .tries(32)
        .build();
    public static final RandomPatchFeatureConfig field_26144 = new RandomPatchFeatureConfig.Builder(
            new WeightedBlockStateProvider().addState(class_5464$class_5467.field_26173, 2).addState(class_5464$class_5467.field_26174, 1),
            SimpleBlockPlacer.INSTANCE
        )
        .tries(64)
        .build();
    public static final RandomPatchFeatureConfig field_26145 = new RandomPatchFeatureConfig.Builder(
            new SimpleBlockStateProvider(class_5464$class_5467.field_26175), SimpleBlockPlacer.INSTANCE
        )
        .tries(4)
        .build();
    public static final RandomPatchFeatureConfig field_26146 = new RandomPatchFeatureConfig.Builder(
            new SimpleBlockStateProvider(class_5464$class_5467.field_26178), SimpleBlockPlacer.INSTANCE
        )
        .tries(64)
        .whitelist(ImmutableSet.of(class_5464$class_5467.field_26245.getBlock()))
        .cannotProject()
        .build();
    public static final RandomPatchFeatureConfig field_26147 = new RandomPatchFeatureConfig.Builder(
            new SimpleBlockStateProvider(class_5464$class_5467.field_26247), new DoublePlantPlacer()
        )
        .tries(64)
        .cannotProject()
        .build();
    public static final RandomPatchFeatureConfig field_26148 = new RandomPatchFeatureConfig.Builder(
            new SimpleBlockStateProvider(class_5464$class_5467.field_26189), new ColumnPlacer(2, 2)
        )
        .tries(20)
        .spreadX(4)
        .spreadY(0)
        .spreadZ(4)
        .cannotProject()
        .needsWater()
        .build();
    public static final SpringFeatureConfig field_26149 = new SpringFeatureConfig(
        class_5464$class_5467.field_26201, true, 4, 1, ImmutableSet.of(Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE)
    );
    public static final SpringFeatureConfig field_26150 = new SpringFeatureConfig(
        class_5464$class_5467.field_26201, false, 5, 0, ImmutableSet.of(Blocks.NETHERRACK)
    );
    public static final BlockPileFeatureConfig field_26151 = new BlockPileFeatureConfig(
        new WeightedBlockStateProvider()
            .addState(class_5464$class_5467.field_26183, 87)
            .addState(class_5464$class_5467.field_26196, 11)
            .addState(class_5464$class_5467.field_26197, 1)
    );
    public static final BlockPileFeatureConfig field_26152 = new BlockPileFeatureConfig(
        new WeightedBlockStateProvider()
            .addState(class_5464$class_5467.field_26198, 85)
            .addState(class_5464$class_5467.field_26183, 1)
            .addState(class_5464$class_5467.field_26197, 13)
            .addState(class_5464$class_5467.field_26196, 1)
    );
    public static final BlockPileFeatureConfig field_26153 = new BlockPileFeatureConfig(new SimpleBlockStateProvider(class_5464$class_5467.field_26199));
}

