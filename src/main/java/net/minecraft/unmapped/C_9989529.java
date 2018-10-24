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

public class C_9989529 implements LootEntityProperty {
    private final Enchantment f_2904060;
    private final float[] f_7503151;

    private C_9989529(Enchantment enchantment, float[] fs) {
        this.f_2904060 = enchantment;
        this.f_7503151 = fs;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    public boolean test(LootContext lootContext) {
        ItemStack itemStack = lootContext.m_9437712(LootContextParameters.TOOL);
        int i = itemStack != null ? EnchantmentHelper.getLevel(this.f_2904060, itemStack) : 0;
        float f = this.f_7503151[Math.min(i, this.f_7503151.length - 1)];
        return lootContext.getRandom().nextFloat() < f;
    }

    public static LootEntityProperty.C_4630898 m_7362119(Enchantment enchantment, float... fs) {
        return () -> new C_9989529(enchantment, fs);
    }

    public static class C_1918787 extends LootEntityProperty.C_8711434<C_9989529> {
        public C_1918787() {
            super(new Identifier("table_bonus"), C_9989529.class);
        }

        public void m_7088413(JsonObject jsonObject, C_9989529 c_9989529, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("enchantment", Registry.ENCHANTMENT.getKey(c_9989529.f_2904060).toString());
            jsonObject.add("chances", jsonSerializationContext.serialize(c_9989529.f_7503151));
        }

        public C_9989529 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "enchantment"));
            Enchantment enchantment = Registry.ENCHANTMENT.getOrDefault(identifier);
            if (enchantment == null) {
                throw new JsonParseException("Invalid enchantment id: " + identifier);
            }

            float[] fs = JsonUtils.deserialize(jsonObject, "chances", jsonDeserializationContext, float[].class);
            return new C_9989529(enchantment, fs);
        }
    }
}

