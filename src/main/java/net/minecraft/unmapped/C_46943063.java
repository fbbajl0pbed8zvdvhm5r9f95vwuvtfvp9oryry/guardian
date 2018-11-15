package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public abstract class C_46943063<DC extends DecoratorConfiguration> extends FeatureDecorator<DC> {
    public C_46943063(Function<Dynamic<?>, ? extends DC> function) {
        super(function);
    }

    @Override
    public final Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        DC decoratorConfiguration,
        BlockPos blockPos
    ) {
        return this.m_65693441(random, decoratorConfiguration, blockPos);
    }

    protected abstract Stream<BlockPos> m_65693441(Random random, DC decoratorConfiguration, BlockPos blockPos);
}

