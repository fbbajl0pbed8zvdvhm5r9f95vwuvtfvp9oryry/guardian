package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.RandomIntGenerator;
import net.minecraft.world.level.storage.loot.RandomIntGenerators;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Applies a random enchantment to the stack.
 * 
 * @see EnchantmentHelper#enchantItem
 */
public class EnchantWithLevelsFunction extends LootItemConditionalFunction {
    private final RandomIntGenerator levels;
    private final boolean treasure;

    private EnchantWithLevelsFunction(LootItemCondition[] lootItemConditions, RandomIntGenerator randomIntGenerator, boolean bl) {
        super(lootItemConditions);
        this.levels = randomIntGenerator;
        this.treasure = bl;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.ENCHANT_WITH_LEVELS;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Random random = context.getRandom();
        return EnchantmentHelper.enchantItem(random, stack, this.levels.getInt(random), this.treasure);
    }

    public static EnchantWithLevelsFunction.Builder enchantWithLevels(RandomIntGenerator randomIntGenerator) {
        return new EnchantWithLevelsFunction.Builder(randomIntGenerator);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<EnchantWithLevelsFunction.Builder> {
        private final RandomIntGenerator levels;
        private boolean treasure;

        public Builder(RandomIntGenerator randomIntGenerator) {
            this.levels = randomIntGenerator;
        }

        protected EnchantWithLevelsFunction.Builder getThis() {
            return this;
        }

        public EnchantWithLevelsFunction.Builder allowTreasure() {
            this.treasure = true;
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new EnchantWithLevelsFunction(this.getConditions(), this.levels, this.treasure);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<EnchantWithLevelsFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, EnchantWithLevelsFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.add("levels", RandomIntGenerators.serialize(value.levels, serializationContext));
            json.addProperty("treasure", value.treasure);
        }

        public EnchantWithLevelsFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            RandomIntGenerator randomIntGenerator = RandomIntGenerators.deserialize(object.get("levels"), deserializationContext);
            boolean bl = GsonHelper.getAsBoolean(object, "treasure", false);
            return new EnchantWithLevelsFunction(conditions, randomIntGenerator, bl);
        }
    }
}

