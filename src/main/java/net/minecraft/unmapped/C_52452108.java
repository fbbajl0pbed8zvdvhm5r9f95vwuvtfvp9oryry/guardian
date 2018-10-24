package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_52452108 implements LootEntityProperty {
    private final Enchantment f_38397596;
    private final float[] f_13922185;

    private C_52452108(Enchantment enchantment, float[] fs) {
        this.f_38397596 = enchantment;
        this.f_13922185 = fs;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    public boolean test(LootContext lootContext) {
        ItemStack itemStack = lootContext.m_16290666(LootContextParameters.TOOL);
        int i = itemStack != null ? EnchantmentHelper.getLevel(this.f_38397596, itemStack) : 0;
        float f = this.f_13922185[Math.min(i, this.f_13922185.length - 1)];
        return lootContext.getRandom().nextFloat() < f;
    }

    public static LootEntityProperty.C_99902508 m_74529658(Enchantment enchantment, float... fs) {
        return () -> new C_52452108(enchantment, fs);
    }

    public static class C_67005722 extends LootEntityProperty.C_76358819<C_52452108> {
        public C_67005722() {
            super(new Identifier("table_bonus"), C_52452108.class);
        }

        public void m_09780574(JsonObject jsonObject, C_52452108 c_52452108, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("enchantment", Registry.ENCHANTMENT.getKey(c_52452108.f_38397596).toString());
            jsonObject.add("chances", jsonSerializationContext.serialize(c_52452108.f_13922185));
        }

        public C_52452108 m_15215304(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "enchantment"));
            Enchantment enchantment = Registry.ENCHANTMENT.getOrDefault(identifier);
            if (enchantment == null) {
                throw new JsonParseException("Invalid enchantment id: " + identifier);
            }

            float[] fs = JsonUtils.deserialize(jsonObject, "chances", jsonDeserializationContext, float[].class);
            return new C_52452108(enchantment, fs);
        }
    }
}

