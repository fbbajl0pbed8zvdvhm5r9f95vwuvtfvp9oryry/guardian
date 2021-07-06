package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public abstract class RepeatingDecorator<DC extends DecoratorConfiguration> extends FeatureDecorator<DC> {
    public RepeatingDecorator(Codec<DC> codec) {
        super(codec);
    }

    protected abstract int count(Random random, DC config, BlockPos pos);

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    @Override
    public Stream<BlockPos> getPositions(DecorationContext context, Random random, DC config, BlockPos pos) {
        return IntStream.range(0, this.count(random, config, pos)).mapToObj(i -> pos);
    }
}

