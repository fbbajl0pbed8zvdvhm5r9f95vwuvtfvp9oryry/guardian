package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.gen.loot.LootContext;

@FunctionalInterface
interface C_4108241 {
    C_4108241 f_6335482 = (lootContext, consumer) -> false;
    C_4108241 f_7108876 = (lootContext, consumer) -> true;

    boolean expand(LootContext lootContext, Consumer<C_2686562> consumer);

    default C_4108241 m_8928835(C_4108241 c_4108241) {
        Objects.requireNonNull(c_4108241);
        return (lootContext, consumer) -> this.expand(lootContext, consumer) && c_4108241.expand(lootContext, consumer);
    }

    default C_4108241 m_6936951(C_4108241 c_4108241) {
        Objects.requireNonNull(c_4108241);
        return (lootContext, consumer) -> this.expand(lootContext, consumer) || c_4108241.expand(lootContext, consumer);
    }
}

