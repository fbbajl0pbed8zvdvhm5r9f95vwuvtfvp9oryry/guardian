package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class WaterLakeDecorator extends FeatureDecorator<LakeChanceDecoratorConfiguration> {
    public WaterLakeDecorator(Function<Dynamic<?>, ? extends LakeChanceDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        LakeChanceDecoratorConfiguration lakeChanceDecoratorConfiguration,
        BlockPos blockPos
    ) {
        if (random.nextInt(lakeChanceDecoratorConfiguration.chance) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(abstractChunkGenerator.m_00454496());
            int k = random.nextInt(16);
            return Stream.of(blockPos.add(i, j, k));
        } else {
            return Stream.empty();
        }
    }
}

