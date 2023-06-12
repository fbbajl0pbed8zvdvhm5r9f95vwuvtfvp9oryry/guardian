package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * Applies a random enchantment to the stack.
 * 
 * @see EnchantmentHelper#enchantItem
 */
public class EnchantWithLevelsFunction extends LootItemConditionalFunction {
    final NumberProvider levels;
    final boolean treasure;

    EnchantWithLevelsFunction(LootItemCondition[] conditions, NumberProvider levels, boolean treasure) {
        super(conditions);
        this.levels = levels;
        this.treasure = treasure;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.ENCHANT_WITH_LEVELS;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.levels.getReferencedContextParams();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        RandomSource randomSource = context.getRandom();
        return EnchantmentHelper.enchantItem(randomSource, stack, this.levels.getInt(context), this.treasure);
    }

    public static EnchantWithLevelsFunction.Builder enchantWithLevels(NumberProvider levels) {
        return new EnchantWithLevelsFunction.Builder(levels);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<EnchantWithLevelsFunction.Builder> {
        private final NumberProvider levels;
        private boolean treasure;

        public Builder(NumberProvider levels) {
            this.levels = levels;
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
         * Serialize the {@link EnchantWithLevelsFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, EnchantWithLevelsFunction enchantWithLevelsFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, enchantWithLevelsFunction, serializationContext);
            json.add("levels", serializationContext.serialize(enchantWithLevelsFunction.levels));
            json.addProperty("treasure", enchantWithLevelsFunction.treasure);
        }

        public EnchantWithLevelsFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            NumberProvider numberProvider = GsonHelper.getAsObject(object, "levels", deserializationContext, NumberProvider.class);
            boolean bl = GsonHelper.getAsBoolean(object, "treasure", false);
            return new EnchantWithLevelsFunction(conditions, numberProvider, bl);
        }
    }
}

