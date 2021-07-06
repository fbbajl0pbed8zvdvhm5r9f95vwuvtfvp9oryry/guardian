package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Column;

public class CaveSurfaceDecorator extends FeatureDecorator<CaveDecoratorConfiguration> {
    public CaveSurfaceDecorator(Codec<CaveDecoratorConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    public Stream<BlockPos> getPositions(DecorationContext context, Random random, CaveDecoratorConfiguration config, BlockPos pos) {
        Optional<Column> optional = Column.scan(
            context.getLevel(), pos, config.floorToCeilingSearchRange, BlockBehaviour.BlockStateBase::isAir, state -> state.getMaterial().isSolid()
        );
        if (!optional.isPresent()) {
            return Stream.of();
        }

        OptionalInt optionalInt = config.surface == CaveSurface.CEILING ? optional.get().getCeiling() : optional.get().getFloor();
        return !optionalInt.isPresent() ? Stream.of() : Stream.of(pos.atY(optionalInt.getAsInt() - config.surface.getY()));
    }
}

