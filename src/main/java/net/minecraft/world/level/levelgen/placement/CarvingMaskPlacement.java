package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.GenerationStep;

public class CarvingMaskPlacement extends PlacementModifier {
    public static final Codec<CarvingMaskPlacement> CODEC;
    private final GenerationStep.Carving step;

    private CarvingMaskPlacement(GenerationStep.Carving carving) {
        this.step = carving;
    }

    public static CarvingMaskPlacement forStep(GenerationStep.Carving carving) {
        return new CarvingMaskPlacement(carving);
    }

    public Stream<BlockPos> getPositions(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        ChunkPos chunkPos = new ChunkPos(blockPos);
        return placementContext.getCarvingMask(chunkPos, this.step).stream(chunkPos);
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.CARVING_MASK_PLACEMENT;
    }

    static {
        CODEC = GenerationStep.Carving.CODEC.fieldOf("step").xmap(CarvingMaskPlacement::new, (carvingMaskPlacement) -> {
            return carvingMaskPlacement.step;
        }).codec();
    }
}

