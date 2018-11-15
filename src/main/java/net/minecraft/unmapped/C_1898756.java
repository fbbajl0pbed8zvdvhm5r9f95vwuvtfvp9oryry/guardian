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

public abstract class C_1898756<DC extends DecoratorConfiguration> extends FeatureDecorator<DC> {
    public C_1898756(Function<Dynamic<?>, ? extends DC> function) {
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
        return this.m_0903937(random, decoratorConfiguration, blockPos);
    }

    protected abstract Stream<BlockPos> m_0903937(Random random, DC decoratorConfiguration, BlockPos blockPos);
}

