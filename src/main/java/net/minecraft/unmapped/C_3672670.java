package net.minecraft.unmapped;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface C_3672670 {
    C_3672670 f_4435038 = new C_3672670() {
        @Override
        public <T> Optional<T> m_0386374(BiFunction<World, BlockPos, T> biFunction) {
            return Optional.empty();
        }
    };

    static C_3672670 m_4648850(final World world, final BlockPos blockPos) {
        return new C_3672670() {
            @Override
            public <T> Optional<T> m_0386374(BiFunction<World, BlockPos, T> biFunction) {
                return Optional.of(biFunction.apply(world, blockPos));
            }
        };
    }

    <T> Optional<T> m_0386374(BiFunction<World, BlockPos, T> biFunction);

    default <T> T m_5677294(BiFunction<World, BlockPos, T> biFunction, T object) {
        return this.m_0386374(biFunction).orElse(object);
    }

    default void m_1622027(BiConsumer<World, BlockPos> biConsumer) {
        this.m_0386374((world, blockPos) -> {
            biConsumer.accept(world, blockPos);
            return Optional.empty();
        });
    }
}

