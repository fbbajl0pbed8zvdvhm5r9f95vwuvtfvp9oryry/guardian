package net.minecraft.unmapped;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface C_69568211 {
    C_69568211 f_60482895 = new C_69568211() {
        @Override
        public <T> Optional<T> m_25449637(BiFunction<World, BlockPos, T> biFunction) {
            return Optional.empty();
        }
    };

    static C_69568211 m_63963117(final World world, final BlockPos blockPos) {
        return new C_69568211() {
            @Override
            public <T> Optional<T> m_25449637(BiFunction<World, BlockPos, T> biFunction) {
                return Optional.of(biFunction.apply(world, blockPos));
            }
        };
    }

    <T> Optional<T> m_25449637(BiFunction<World, BlockPos, T> biFunction);

    default <T> T m_16477879(BiFunction<World, BlockPos, T> biFunction, T object) {
        return this.m_25449637(biFunction).orElse(object);
    }

    default void m_37657725(BiConsumer<World, BlockPos> biConsumer) {
        this.m_25449637((world, blockPos) -> {
            biConsumer.accept(world, blockPos);
            return Optional.empty();
        });
    }
}

