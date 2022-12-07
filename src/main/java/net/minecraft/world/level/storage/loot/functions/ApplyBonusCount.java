package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that modifies the stack's count based on an enchantment level on the {@linkplain LootContextParams#TOOL tool} using various formulas.
 */
public class ApplyBonusCount extends LootItemConditionalFunction {
    static final Map<ResourceLocation, ApplyBonusCount.FormulaDeserializer> FORMULAS = Maps.newHashMap();
    final Enchantment enchantment;
    final ApplyBonusCount.Formula formula;

    ApplyBonusCount(LootItemCondition[] conditions, Enchantment enchantment, ApplyBonusCount.Formula formula) {
        super(conditions);
        this.enchantment = enchantment;
        this.formula = formula;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.APPLY_BONUS;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ItemStack itemStack = context.getParamOrNull(LootContextParams.TOOL);
        if (itemStack != null) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, itemStack);
            int j = this.formula.calculateNewCount(context.getRandom(), stack.getCount(), i);
            stack.setCount(j);
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(Enchantment enchantment, float probability, int extraRounds) {
        return simpleBuilder(
            lootItemConditions -> new ApplyBonusCount(lootItemConditions, enchantment, new ApplyBonusCount.BinomialWithBonusCount(extraRounds, probability))
        );
    }

    public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Enchantment enchantment) {
        return simpleBuilder(lootItemConditions -> new ApplyBonusCount(lootItemConditions, enchantment, new ApplyBonusCount.OreDrops()));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment) {
        return simpleBuilder(lootItemConditions -> new ApplyBonusCount(lootItemConditions, enchantment, new ApplyBonusCount.UniformBonusCount(1)));
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment, int bonusMultiplier) {
        return simpleBuilder(lootItemConditions -> new ApplyBonusCount(lootItemConditions, enchantment, new ApplyBonusCount.UniformBonusCount(bonusMultiplier)));
    }

    static {
        FORMULAS.put(ApplyBonusCount.BinomialWithBonusCount.TYPE, ApplyBonusCount.BinomialWithBonusCount::deserialize);
        FORMULAS.put(ApplyBonusCount.OreDrops.TYPE, ApplyBonusCount.OreDrops::deserialize);
        FORMULAS.put(ApplyBonusCount.UniformBonusCount.TYPE, ApplyBonusCount.UniformBonusCount::deserialize);
    }

    /**
     * Applies a bonus based on a binomial distribution with {@code n = enchantmentLevel + extraRounds} and {@code p = probability}.
     */
    static final class BinomialWithBonusCount implements ApplyBonusCount.Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("binomial_with_bonus_count");
        private final int extraRounds;
        private final float probability;

        public BinomialWithBonusCount(int extraRounds, float probability) {
            this.extraRounds = extraRounds;
            this.probability = probability;
        }

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            for (int i = 0; i < enchantmentLevel + this.extraRounds; i++) {
                if (random.nextFloat() < this.probability) {
                    originalCount++;
                }
            }

            return originalCount;
        }

        @Override
        public void serializeParams(JsonObject json, JsonSerializationContext serializationContext) {
            json.addProperty("extra", this.extraRounds);
            json.addProperty("probability", this.probability);
        }

        public static ApplyBonusCount.Formula deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            int i = GsonHelper.getAsInt(json, "extra");
            float f = GsonHelper.getAsFloat(json, "probability");
            return new ApplyBonusCount.BinomialWithBonusCount(i, f);
        }

        @Override
        public ResourceLocation getType() {
            return TYPE;
        }
    }

    interface Formula {
        int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel);

        void serializeParams(JsonObject json, JsonSerializationContext serializationContext);

        ResourceLocation getType();
    }

    interface FormulaDeserializer {
        ApplyBonusCount.Formula deserialize(JsonObject json, JsonDeserializationContext deserializationContext);
    }

    /**
     * Applies a bonus count with a special formula used for fortune ore drops.
     */
    static final class OreDrops implements ApplyBonusCount.Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("ore_drops");

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            if (enchantmentLevel > 0) {
                int i = random.nextInt(enchantmentLevel + 2) - 1;
                if (i < 0) {
                    i = 0;
                }

                return originalCount * (i + 1);
            } else {
                return originalCount;
            }
        }

        @Override
        public void serializeParams(JsonObject json, JsonSerializationContext serializationContext) {
        }

        public static ApplyBonusCount.Formula deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            return new ApplyBonusCount.OreDrops();
        }

        @Override
        public ResourceLocation getType() {
            return TYPE;
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<ApplyBonusCount> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, ApplyBonusCount value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.addProperty("enchantment", BuiltInRegistries.ENCHANTMENT.getKey(value.enchantment).toString());
            json.addProperty("formula", value.formula.getType().toString());
            JsonObject jsonObject = new JsonObject();
            value.formula.serializeParams(jsonObject, serializationContext);
            if (jsonObject.size() > 0) {
                json.add("parameters", jsonObject);
            }
        }

        public ApplyBonusCount deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "enchantment"));
            Enchantment enchantment = BuiltInRegistries.ENCHANTMENT
                .getOptional(resourceLocation)
                .orElseThrow(() -> new JsonParseException("Invalid enchantment id: " + resourceLocation));
            ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(object, "formula"));
            ApplyBonusCount.FormulaDeserializer formulaDeserializer = ApplyBonusCount.FORMULAS.get(resourceLocation2);
            if (formulaDeserializer == null) {
                throw new JsonParseException("Invalid formula id: " + resourceLocation2);
            }

            ApplyBonusCount.Formula formula;
            if (object.has("parameters")) {
                formula = formulaDeserializer.deserialize(GsonHelper.getAsJsonObject(object, "parameters"), deserializationContext);
            } else {
                formula = formulaDeserializer.deserialize(new JsonObject(), deserializationContext);
            }

            return new ApplyBonusCount(conditions, enchantment, formula);
        }
    }

    /**
     * Adds a bonus count based on the enchantment level scaled by a constant multiplier.
     */
    static final class UniformBonusCount implements ApplyBonusCount.Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("uniform_bonus_count");
        private final int bonusMultiplier;

        public UniformBonusCount(int bonusMultiplier) {
            this.bonusMultiplier = bonusMultiplier;
        }

        @Override
        public int calculateNewCount(RandomSource random, int originalCount, int enchantmentLevel) {
            return originalCount + random.nextInt(this.bonusMultiplier * enchantmentLevel + 1);
        }

        @Override
        public void serializeParams(JsonObject json, JsonSerializationContext serializationContext) {
            json.addProperty("bonusMultiplier", this.bonusMultiplier);
        }

        public static ApplyBonusCount.Formula deserialize(JsonObject json, JsonDeserializationContext deserializationContext) {
            int i = GsonHelper.getAsInt(json, "bonusMultiplier");
            return new ApplyBonusCount.UniformBonusCount(i);
        }

        @Override
        public ResourceLocation getType() {
            return TYPE;
        }
    }
}

