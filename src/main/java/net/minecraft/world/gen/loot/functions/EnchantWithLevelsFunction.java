package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1018704;
import net.minecraft.unmapped.C_5539692;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EnchantWithLevelsFunction extends LootItemFunction {
    private final C_1018704 levels;
    private final boolean treasure;

    private EnchantWithLevelsFunction(LootEntityProperty[] lootEntityPropertys, C_1018704 c_1018704, boolean bl) {
        super(lootEntityPropertys);
        this.levels = c_1018704;
        this.treasure = bl;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();
        return EnchantmentHelper.addRandomEnchantment(random, itemStack, this.levels.getInt(random), this.treasure);
    }

    public static EnchantWithLevelsFunction.C_0386226 m_0976600(C_1018704 c_1018704) {
        return new EnchantWithLevelsFunction.C_0386226(c_1018704);
    }

    public static class C_0386226 extends LootItemFunction.C_0997128<EnchantWithLevelsFunction.C_0386226> {
        private final C_1018704 f_9632015;
        private boolean f_9762057;

        public C_0386226(C_1018704 c_1018704) {
            this.f_9632015 = c_1018704;
        }

        protected EnchantWithLevelsFunction.C_0386226 m_4423247() {
            return this;
        }

        public EnchantWithLevelsFunction.C_0386226 m_7911271() {
            this.f_9762057 = true;
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new EnchantWithLevelsFunction(this.m_2146175(), this.f_9632015, this.f_9762057);
        }
    }

    public static class Serializer extends LootItemFunction.C_2184782<EnchantWithLevelsFunction> {
        public Serializer() {
            super(new Identifier("enchant_with_levels"), EnchantWithLevelsFunction.class);
        }

        public void m_6694184(JsonObject jsonObject, EnchantWithLevelsFunction enchantWithLevelsFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, enchantWithLevelsFunction, jsonSerializationContext);
            jsonObject.add("levels", C_5539692.m_2278500(enchantWithLevelsFunction.levels, jsonSerializationContext));
            jsonObject.addProperty("treasure", enchantWithLevelsFunction.treasure);
        }

        public EnchantWithLevelsFunction m_2226714(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            C_1018704 c_1018704 = C_5539692.m_3257235(jsonObject.get("levels"), jsonDeserializationContext);
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "treasure", false);
            return new EnchantWithLevelsFunction(lootEntityPropertys, c_1018704, bl);
        }
    }
}

