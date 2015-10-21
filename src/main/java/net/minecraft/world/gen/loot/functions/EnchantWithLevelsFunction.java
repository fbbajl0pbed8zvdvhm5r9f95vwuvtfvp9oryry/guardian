package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class EnchantWithLevelsFunction extends LootItemFunction {
    private final RandomNumberBounds levels;
    private final boolean treasure;

    public EnchantWithLevelsFunction(LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds, boolean bl) {
        super(lootItemConditions);
        this.levels = randomNumberBounds;
        this.treasure = bl;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        EnchantmentHelper.addRandomEnchantment(random, itemStack, this.levels.getInt(random), this.treasure);
        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<EnchantWithLevelsFunction> {
        public Serializer() {
            super(new Identifier("enchant_with_levels"), EnchantWithLevelsFunction.class);
        }

        public void serialize(JsonObject jsonObject, EnchantWithLevelsFunction enchantWithLevelsFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("levels", jsonSerializationContext.serialize(enchantWithLevelsFunction.levels));
            jsonObject.addProperty("treasure", enchantWithLevelsFunction.treasure);
        }

        public EnchantWithLevelsFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(jsonObject, "levels", jsonDeserializationContext, RandomNumberBounds.class);
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "treasure", false);
            return new EnchantWithLevelsFunction(lootItemConditions, randomNumberBounds, bl);
        }
    }
}

