package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AboveRootPlacement(BlockStateProvider aboveRootProvider, float aboveRootPlacementChance) {
    public static final Codec<AboveRootPlacement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("above_root_provider").forGetter((aboveRootPlacement) -> {
            return aboveRootPlacement.aboveRootProvider;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("above_root_placement_chance").forGetter((aboveRootPlacement) -> {
            return aboveRootPlacement.aboveRootPlacementChance;
        })).apply(instance, (BiFunction)(AboveRootPlacement::new));
    });

    public AboveRootPlacement(BlockStateProvider blockStateProvider, float f) {
        this.aboveRootProvider = blockStateProvider;
        this.aboveRootPlacementChance = f;
    }

    public BlockStateProvider aboveRootProvider() {
        return this.aboveRootProvider;
    }

    public float aboveRootPlacementChance() {
        return this.aboveRootPlacementChance;
    }
}

