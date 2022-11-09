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

public class ApplyBonusCount extends LootItemConditionalFunction {
    static final Map<ResourceLocation, FormulaDeserializer> FORMULAS = Maps.newHashMap();
    final Enchantment enchantment;
    final Formula formula;

    ApplyBonusCount(LootItemCondition[] lootItemConditions, Enchantment enchantment, Formula formula) {
        super(lootItemConditions);
        this.enchantment = enchantment;
        this.formula = formula;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.APPLY_BONUS;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        ItemStack itemStack2 = (ItemStack)lootContext.getParamOrNull(LootContextParams.TOOL);
        if (itemStack2 != null) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, itemStack2);
            int j = this.formula.calculateNewCount(lootContext.getRandom(), itemStack.getCount(), i);
            itemStack.setCount(j);
        }

        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> addBonusBinomialDistributionCount(Enchantment enchantment, float f, int i) {
        return simpleBuilder((lootItemConditions) -> {
            return new ApplyBonusCount(lootItemConditions, enchantment, new BinomialWithBonusCount(i, f));
        });
    }

    public static LootItemConditionalFunction.Builder<?> addOreBonusCount(Enchantment enchantment) {
        return simpleBuilder((lootItemConditions) -> {
            return new ApplyBonusCount(lootItemConditions, enchantment, new OreDrops());
        });
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment) {
        return simpleBuilder((lootItemConditions) -> {
            return new ApplyBonusCount(lootItemConditions, enchantment, new UniformBonusCount(1));
        });
    }

    public static LootItemConditionalFunction.Builder<?> addUniformBonusCount(Enchantment enchantment, int i) {
        return simpleBuilder((lootItemConditions) -> {
            return new ApplyBonusCount(lootItemConditions, enchantment, new UniformBonusCount(i));
        });
    }

    static {
        FORMULAS.put(ApplyBonusCount.BinomialWithBonusCount.TYPE, BinomialWithBonusCount::deserialize);
        FORMULAS.put(ApplyBonusCount.OreDrops.TYPE, OreDrops::deserialize);
        FORMULAS.put(ApplyBonusCount.UniformBonusCount.TYPE, UniformBonusCount::deserialize);
    }

    private interface Formula {
        int calculateNewCount(RandomSource var1, int var2, int var3);

        void serializeParams(JsonObject var1, JsonSerializationContext var2);

        ResourceLocation getType();
    }

    static final class UniformBonusCount implements Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("uniform_bonus_count");
        private final int bonusMultiplier;

        public UniformBonusCount(int i) {
            this.bonusMultiplier = i;
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            return i + randomSource.nextInt(this.bonusMultiplier * j + 1);
        }

        public void serializeParams(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("bonusMultiplier", (Number)this.bonusMultiplier);
        }

        public static Formula deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = GsonHelper.getAsInt(jsonObject, "bonusMultiplier");
            return new UniformBonusCount(i);
        }

        public ResourceLocation getType() {
            return TYPE;
        }
    }

    private static final class OreDrops implements Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("ore_drops");

        OreDrops() {
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            if (j > 0) {
                int k = randomSource.nextInt(j + 2) - 1;
                if (k < 0) {
                    k = 0;
                }

                return i * (k + 1);
            } else {
                return i;
            }
        }

        public void serializeParams(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
        }

        public static Formula deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new OreDrops();
        }

        public ResourceLocation getType() {
            return TYPE;
        }
    }

    static final class BinomialWithBonusCount implements Formula {
        public static final ResourceLocation TYPE = new ResourceLocation("binomial_with_bonus_count");
        private final int extraRounds;
        private final float probability;

        public BinomialWithBonusCount(int i, float f) {
            this.extraRounds = i;
            this.probability = f;
        }

        public int calculateNewCount(RandomSource randomSource, int i, int j) {
            for(int k = 0; k < j + this.extraRounds; ++k) {
                if (randomSource.nextFloat() < this.probability) {
                    ++i;
                }
            }

            return i;
        }

        public void serializeParams(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("extra", (Number)this.extraRounds);
            jsonObject.addProperty("probability", (Number)this.probability);
        }

        public static Formula deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = GsonHelper.getAsInt(jsonObject, "extra");
            float f = GsonHelper.getAsFloat(jsonObject, "probability");
            return new BinomialWithBonusCount(i, f);
        }

        public ResourceLocation getType() {
            return TYPE;
        }
    }

    interface FormulaDeserializer {
        Formula deserialize(JsonObject var1, JsonDeserializationContext var2);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<ApplyBonusCount> {
        public void serialize(JsonObject jsonObject, ApplyBonusCount applyBonusCount, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)applyBonusCount, jsonSerializationContext);
            jsonObject.addProperty("enchantment", BuiltInRegistries.ENCHANTMENT.getKey(applyBonusCount.enchantment).toString());
            jsonObject.addProperty("formula", applyBonusCount.formula.getType().toString());
            JsonObject jsonObject2 = new JsonObject();
            applyBonusCount.formula.serializeParams(jsonObject2, jsonSerializationContext);
            if (jsonObject2.size() > 0) {
                jsonObject.add("parameters", jsonObject2);
            }

        }

        public ApplyBonusCount deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "enchantment"));
            Enchantment enchantment = (Enchantment)BuiltInRegistries.ENCHANTMENT.getOptional(resourceLocation).orElseThrow(() -> {
                return new JsonParseException("Invalid enchantment id: " + resourceLocation);
            });
            ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "formula"));
            FormulaDeserializer formulaDeserializer = (FormulaDeserializer)ApplyBonusCount.FORMULAS.get(resourceLocation2);
            if (formulaDeserializer == null) {
                throw new JsonParseException("Invalid formula id: " + resourceLocation2);
            } else {
                Formula formula2;
                if (jsonObject.has("parameters")) {
                    formula2 = formulaDeserializer.deserialize(GsonHelper.getAsJsonObject(jsonObject, "parameters"), jsonDeserializationContext);
                } else {
                    formula2 = formulaDeserializer.deserialize(new JsonObject(), jsonDeserializationContext);
                }

                return new ApplyBonusCount(lootItemConditions, enchantment, formula2);
            }
        }
    }
}

