package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;

public class DecoratedDecorator extends FeatureDecorator<DecoratedDecoratorConfiguration> {
    public DecoratedDecorator(Codec<DecoratedDecoratorConfiguration> codec) {
        super(codec);
    }

    public Stream<BlockPos> getPositions(DecorationContext helper, Random random, DecoratedDecoratorConfiguration config, BlockPos pos) {
        return config.outer().getPositions(helper, random, pos).flatMap(blockPos -> config.inner().getPositions(helper, random, blockPos));
    }
}

