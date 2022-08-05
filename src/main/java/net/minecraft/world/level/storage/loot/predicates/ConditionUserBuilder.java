package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;

/**
 * Base interface for builders that can accept loot conditions.
 * 
 * @see LootItemCondition
 */
public interface ConditionUserBuilder<T extends ConditionUserBuilder<T>> {
    T when(LootItemCondition.Builder conditionBuilder);

    default <E> T when(Iterable<E> iterable, Function<E, LootItemCondition.Builder> function) {
        T conditionUserBuilder = this.unwrap();

        for (E object : iterable) {
            conditionUserBuilder = conditionUserBuilder.when(function.apply(object));
        }

        return conditionUserBuilder;
    }

    T unwrap();
}

