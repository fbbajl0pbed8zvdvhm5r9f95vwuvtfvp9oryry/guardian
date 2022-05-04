package net.minecraft.world.level.storage.loot.functions;

import java.util.Arrays;
import java.util.Iterator;
import java.util.function.Function;

public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>> {
    T apply(LootItemFunction.Builder var1);

    default <E> T apply(Iterable<E> iterable, Function<E, LootItemFunction.Builder> function) {
        T functionUserBuilder = this.unwrap();

        Object object;
        for(Iterator var4 = iterable.iterator(); var4.hasNext(); functionUserBuilder = functionUserBuilder.apply((LootItemFunction.Builder)function.apply(object))) {
            object = var4.next();
        }

        return functionUserBuilder;
    }

    default <E> T apply(E[] objects, Function<E, LootItemFunction.Builder> function) {
        return this.apply((Iterable)Arrays.asList(objects), function);
    }

    T unwrap();
}

