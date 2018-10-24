package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;

public interface C_7908918 {
    default Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of();
    }

    default void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        lootContextParameterSet.m_1527526(c_1059317, this);
    }
}

