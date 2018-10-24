package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.Nameable;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_55466442 extends LootItemFunction {
    private final C_55466442.C_56494535 f_67558843;

    private C_55466442(LootEntityProperty[] lootEntityPropertys, C_55466442.C_56494535 c_56494535) {
        super(lootEntityPropertys);
        this.f_67558843 = c_56494535;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(this.f_67558843.f_73269653);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Object object = lootContext.m_16290666(this.f_67558843.f_73269653);
        if (object instanceof Nameable) {
            Nameable nameable = (Nameable)object;
            if (nameable.hasCustomName()) {
                itemStack.setHoverName(nameable.getDisplayName());
            }
        }

        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_07884428(C_55466442.C_56494535 c_56494535) {
        return m_79190698(lootEntityPropertys -> new C_55466442(lootEntityPropertys, c_56494535));
    }

    public static class C_22439234 extends LootItemFunction.C_95443618<C_55466442> {
        public C_22439234() {
            super(new Identifier("copy_name"), C_55466442.class);
        }

        public void m_87966116(JsonObject jsonObject, C_55466442 c_55466442, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_55466442, jsonSerializationContext);
            jsonObject.addProperty("source", c_55466442.f_67558843.f_10037065);
        }

        public C_55466442 m_18232745(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_55466442.C_56494535 c_56494535 = C_55466442.C_56494535.m_36139776(JsonUtils.getString(jsonObject, "source"));
            return new C_55466442(lootEntityPropertys, c_56494535);
        }
    }

    public enum C_56494535 {
        THIS("this", LootContextParameters.THIS_ENTITY),
        KILLER("killer", LootContextParameters.KILLER_ENTITY),
        KILLER_PLAYER("killer_player", LootContextParameters.LAST_DAMAGE_PLAYER),
        BLOCK_ENTITY("block_entity", LootContextParameters.BLOCK_ENTITY);

        public final String f_10037065;
        public final LootContextParameter<?> f_73269653;

        C_56494535(String string, LootContextParameter<?> lootContextParameter) {
            this.f_10037065 = string;
            this.f_73269653 = lootContextParameter;
        }

        public static C_55466442.C_56494535 m_36139776(String string) {
            for (C_55466442.C_56494535 c_56494535 : values()) {
                if (c_56494535.f_10037065.equals(string)) {
                    return c_56494535;
                }
            }

            throw new IllegalArgumentException("Invalid name source " + string);
        }
    }
}

