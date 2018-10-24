package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.gen.loot.LootContext;

@FunctionalInterface
interface C_90560885 {
    C_90560885 f_11651989 = (lootContext, consumer) -> false;
    C_90560885 f_56256204 = (lootContext, consumer) -> true;

    boolean m_25495678(LootContext lootContext, Consumer<C_55419898> consumer);

    default C_90560885 m_19427846(C_90560885 c_90560885) {
        Objects.requireNonNull(c_90560885);
        return (lootContext, consumer) -> this.m_25495678(lootContext, consumer) && c_90560885.m_25495678(lootContext, consumer);
    }

    default C_90560885 m_87119577(C_90560885 c_90560885) {
        Objects.requireNonNull(c_90560885);
        return (lootContext, consumer) -> this.m_25495678(lootContext, consumer) || c_90560885.m_25495678(lootContext, consumer);
    }
}

