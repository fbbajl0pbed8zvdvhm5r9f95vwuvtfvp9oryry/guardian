package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public class InSquarePlacement extends PlacementModifier {
    private static final InSquarePlacement INSTANCE = new InSquarePlacement();
    public static final Codec<InSquarePlacement> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });

    public static InSquarePlacement spread() {
        return INSTANCE;
    }

    public Stream<BlockPos> getPositions(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        int i = randomSource.nextInt(16) + blockPos.getX();
        int j = randomSource.nextInt(16) + blockPos.getZ();
        return Stream.of(new BlockPos(i, blockPos.getY(), j));
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.IN_SQUARE;
    }
}

