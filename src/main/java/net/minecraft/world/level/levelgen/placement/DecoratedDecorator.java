package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;

public class DecoratedDecorator extends FeatureDecorator<DecoratedDecoratorConfiguration> {
    public DecoratedDecorator(Codec<DecoratedDecoratorConfiguration> codec) {
        super(codec);
    }

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    public Stream<BlockPos> getPositions(DecorationContext helper, Random random, DecoratedDecoratorConfiguration config, BlockPos pos) {
        return config.outer().getPositions(helper, random, pos).flatMap(decoratorPos -> config.inner().getPositions(helper, random, decoratorPos));
    }
}

