package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_31499326;
import net.minecraft.unmapped.C_85645591;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EnchantWithLevelsFunction extends LootItemFunction {
    private final C_31499326 levels;
    private final boolean treasure;

    private EnchantWithLevelsFunction(LootEntityProperty[] lootEntityPropertys, C_31499326 c_31499326, boolean bl) {
        super(lootEntityPropertys);
        this.levels = c_31499326;
        this.treasure = bl;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();
        return EnchantmentHelper.addRandomEnchantment(random, itemStack, this.levels.getInt(random), this.treasure);
    }

    public static EnchantWithLevelsFunction.C_31090061 m_83301877(C_31499326 c_31499326) {
        return new EnchantWithLevelsFunction.C_31090061(c_31499326);
    }

    public static class C_31090061 extends LootItemFunction.C_16118229<EnchantWithLevelsFunction.C_31090061> {
        private final C_31499326 f_87550396;
        private boolean f_01161663;

        public C_31090061(C_31499326 c_31499326) {
            this.f_87550396 = c_31499326;
        }

        protected EnchantWithLevelsFunction.C_31090061 m_52964076() {
            return this;
        }

        public EnchantWithLevelsFunction.C_31090061 m_80506829() {
            this.f_01161663 = true;
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new EnchantWithLevelsFunction(this.m_16731334(), this.f_87550396, this.f_01161663);
        }
    }

    public static class Serializer extends LootItemFunction.C_95443618<EnchantWithLevelsFunction> {
        public Serializer() {
            super(new Identifier("enchant_with_levels"), EnchantWithLevelsFunction.class);
        }

        public void m_84281232(JsonObject jsonObject, EnchantWithLevelsFunction enchantWithLevelsFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, enchantWithLevelsFunction, jsonSerializationContext);
            jsonObject.add("levels", C_85645591.m_04300368(enchantWithLevelsFunction.levels, jsonSerializationContext));
            jsonObject.addProperty("treasure", enchantWithLevelsFunction.treasure);
        }

        public EnchantWithLevelsFunction m_34681420(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            C_31499326 c_31499326 = C_85645591.m_14066402(jsonObject.get("levels"), jsonDeserializationContext);
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "treasure", false);
            return new EnchantWithLevelsFunction(lootEntityPropertys, c_31499326, bl);
        }
    }
}

