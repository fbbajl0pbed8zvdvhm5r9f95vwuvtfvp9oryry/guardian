package net.minecraft.world.level.storage.loot.predicates;

import java.util.Iterator;
import java.util.function.Function;

public interface ConditionUserBuilder<T extends ConditionUserBuilder<T>> {
    T when(LootItemCondition.Builder var1);

    default <E> T when(Iterable<E> iterable, Function<E, LootItemCondition.Builder> function) {
        T conditionUserBuilder = this.unwrap();

        Object object;
        for(Iterator var4 = iterable.iterator(); var4.hasNext(); conditionUserBuilder = conditionUserBuilder.when((LootItemCondition.Builder)function.apply(object))) {
            object = var4.next();
        }

        return conditionUserBuilder;
    }

    T unwrap();
}

