package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public abstract class VerticalDecorator<DC extends DecoratorConfiguration> extends FeatureDecorator<DC> {
    public VerticalDecorator(Codec<DC> codec) {
        super(codec);
    }

    protected abstract int y(DecorationContext context, Random random, DC config, int y);

    /**
     * Applies this decorator to the given position, and returns a stream of (potentially multiple) possible decorated positions.
     */
    @Override
    public final Stream<BlockPos> getPositions(DecorationContext context, Random random, DC config, BlockPos pos) {
        return Stream.of(new BlockPos(pos.getX(), this.y(context, random, config, pos.getY()), pos.getZ()));
    }
}

