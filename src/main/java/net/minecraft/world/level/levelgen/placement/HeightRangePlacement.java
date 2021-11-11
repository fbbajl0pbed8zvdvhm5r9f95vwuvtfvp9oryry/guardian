package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;

public class HeightRangePlacement extends PlacementModifier {
    public static final Codec<HeightRangePlacement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(HeightProvider.CODEC.fieldOf("height").forGetter((heightRangePlacement) -> {
            return heightRangePlacement.height;
        })).apply(instance, (Function)(HeightRangePlacement::new));
    });
    private final HeightProvider height;

    private HeightRangePlacement(HeightProvider heightProvider) {
        this.height = heightProvider;
    }

    public static HeightRangePlacement of(HeightProvider heightProvider) {
        return new HeightRangePlacement(heightProvider);
    }

    public static HeightRangePlacement uniform(VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2) {
        return of(UniformHeight.of(verticalAnchor, verticalAnchor2));
    }

    public static HeightRangePlacement triangle(VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2) {
        return of(TrapezoidHeight.of(verticalAnchor, verticalAnchor2));
    }

    public Stream<BlockPos> getPositions(PlacementContext placementContext, Random random, BlockPos blockPos) {
        return Stream.of(blockPos.atY(this.height.sample(random, placementContext)));
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.HEIGHT_RANGE;
    }
}

