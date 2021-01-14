package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public abstract class BaseHeightmapDecorator<DC extends DecoratorConfiguration> extends EdgeDecorator<DC> {
    public BaseHeightmapDecorator(Codec<DC> codec) {
        super(codec);
    }

    @Override
    public Stream<BlockPos> getPositions(DecorationContext helper, Random random, DC config, BlockPos pos) {
        int i = pos.getX();
        int j = pos.getZ();
        int k = helper.getHeight(this.type(config), i, j);
        return k > 0 ? Stream.of(new BlockPos(i, k, j)) : Stream.of();
    }
}

