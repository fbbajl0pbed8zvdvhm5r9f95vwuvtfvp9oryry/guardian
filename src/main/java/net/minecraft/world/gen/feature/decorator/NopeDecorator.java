package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_1898756;
import net.minecraft.util.math.BlockPos;

public class NopeDecorator extends C_1898756<NoneDecoratorConfiguration> {
    public NopeDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> m_0903937(Random random, NoneDecoratorConfiguration noneDecoratorConfiguration, BlockPos blockPos) {
        return Stream.of(blockPos);
    }
}

