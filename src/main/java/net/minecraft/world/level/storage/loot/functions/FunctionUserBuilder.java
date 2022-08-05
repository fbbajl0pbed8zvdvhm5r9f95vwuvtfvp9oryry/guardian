package net.minecraft.world.level.storage.loot.functions;

import java.util.Arrays;
import java.util.function.Function;

/**
 * Base interface for builders that accept loot functions.
 * 
 * @see LootItemFunction
 */
public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>> {
    T apply(LootItemFunction.Builder functionBuilder);

    default <E> T apply(Iterable<E> iterable, Function<E, LootItemFunction.Builder> function) {
        T functionUserBuilder = this.unwrap();

        for (E object : iterable) {
            functionUserBuilder = functionUserBuilder.apply(function.apply(object));
        }

        return functionUserBuilder;
    }

    default <E> T apply(E[] objects, Function<E, LootItemFunction.Builder> function) {
        return this.apply(Arrays.asList(objects), function);
    }

    T unwrap();
}

