package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.gen.loot.LootContext;

@FunctionalInterface
interface C_4108241 {
    C_4108241 ALWAYS_FALSE = (lootContext, consumer) -> false;
    C_4108241 ALWAYS_TRUE = (lootContext, consumer) -> true;

    boolean expand(LootContext lootContext, Consumer<C_2686562> consumer);

    default C_4108241 and(C_4108241 c_4108241) {
        Objects.requireNonNull(c_4108241);
        return (lootContext, consumer) -> this.expand(lootContext, consumer) && c_4108241.expand(lootContext, consumer);
    }

    default C_4108241 m_6936951(C_4108241 c_4108241) {
        Objects.requireNonNull(c_4108241);
        return (lootContext, consumer) -> this.expand(lootContext, consumer) || c_4108241.expand(lootContext, consumer);
    }
}

