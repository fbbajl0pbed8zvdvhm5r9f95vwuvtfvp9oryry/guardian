package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GlowLichenConfiguration implements FeatureConfiguration {
    public static final Codec<GlowLichenConfiguration> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.intRange(1, 64).fieldOf("search_range").orElse(10).forGetter(glowLichenConfiguration -> glowLichenConfiguration.searchRange),
                Codec.BOOL.fieldOf("can_place_on_floor").orElse(false).forGetter(glowLichenConfiguration -> glowLichenConfiguration.canPlaceOnFloor),
                Codec.BOOL.fieldOf("can_place_on_ceiling").orElse(false).forGetter(glowLichenConfiguration -> glowLichenConfiguration.canPlaceOnCeiling),
                Codec.BOOL.fieldOf("can_place_on_wall").orElse(false).forGetter(glowLichenConfiguration -> glowLichenConfiguration.canPlaceOnWall),
                Codec.floatRange(0.0F, 1.0F)
                    .fieldOf("chance_of_spreading")
                    .orElse(0.5F)
                    .forGetter(glowLichenConfiguration -> glowLichenConfiguration.chanceOfSpreading),
                BlockState.CODEC
                    .listOf()
                    .fieldOf("can_be_placed_on")
                    .forGetter(glowLichenConfiguration -> new ArrayList<>(glowLichenConfiguration.canBePlacedOn))
            )
            .apply(instance, GlowLichenConfiguration::new)
    );
    public final int searchRange;
    public final boolean canPlaceOnFloor;
    public final boolean canPlaceOnCeiling;
    public final boolean canPlaceOnWall;
    public final float chanceOfSpreading;
    public final List<BlockState> canBePlacedOn;
    public final List<Direction> validDirections;

    public GlowLichenConfiguration(
        int searchRange, boolean canPlaceOnFloor, boolean canPlaceOnCeiling, boolean canPlaceOnWall, float chanceOfSpreading, List<BlockState> canBePlacedOn
    ) {
        this.searchRange = searchRange;
        this.canPlaceOnFloor = canPlaceOnFloor;
        this.canPlaceOnCeiling = canPlaceOnCeiling;
        this.canPlaceOnWall = canPlaceOnWall;
        this.chanceOfSpreading = chanceOfSpreading;
        this.canBePlacedOn = canBePlacedOn;
        List<Direction> list = Lists.newArrayList();
        if (canPlaceOnCeiling) {
            list.add(Direction.UP);
        }

        if (canPlaceOnFloor) {
            list.add(Direction.DOWN);
        }

        if (canPlaceOnWall) {
            Direction.Plane.HORIZONTAL.forEach(list::add);
        }

        this.validDirections = Collections.unmodifiableList(list);
    }

    public boolean canBePlacedOn(Block block) {
        return this.canBePlacedOn.stream().anyMatch(blockState -> blockState.is(block));
    }
}

