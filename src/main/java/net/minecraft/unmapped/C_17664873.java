package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;

public interface C_17664873 {
    default Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of();
    }

    default void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        lootContextParameterSet.m_51602086(c_16997094, this);
    }
}

