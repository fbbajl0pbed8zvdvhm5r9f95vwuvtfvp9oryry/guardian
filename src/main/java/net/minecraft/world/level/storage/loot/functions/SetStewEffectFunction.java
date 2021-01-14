package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.RandomValueBounds;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that adds an effect to any suspicious stew items. A random effect is chosen from the given map every time.
 */
public class SetStewEffectFunction extends LootItemConditionalFunction {
    private final Map<MobEffect, RandomValueBounds> effectDurationMap;

    private SetStewEffectFunction(LootItemCondition[] conditions, Map<MobEffect, RandomValueBounds> effectDurationMap) {
        super(conditions);
        this.effectDurationMap = ImmutableMap.copyOf(effectDurationMap);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_STEW_EFFECT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.getItem() == Items.SUSPICIOUS_STEW && !this.effectDurationMap.isEmpty()) {
            Random random = context.getRandom();
            int i = random.nextInt(this.effectDurationMap.size());
            Entry<MobEffect, RandomValueBounds> entry = Iterables.get(this.effectDurationMap.entrySet(), i);
            MobEffect mobEffect = entry.getKey();
            int j = entry.getValue().getInt(random);
            if (!mobEffect.isInstantenous()) {
                j *= 20;
            }

            SuspiciousStewItem.saveMobEffect(stack, mobEffect, j);
            return stack;
        } else {
            return stack;
        }
    }

    public static SetStewEffectFunction.Builder stewEffect() {
        return new SetStewEffectFunction.Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetStewEffectFunction.Builder> {
        private final Map<MobEffect, RandomValueBounds> effectDurationMap = Maps.newHashMap();

        protected SetStewEffectFunction.Builder getThis() {
            return this;
        }

        public SetStewEffectFunction.Builder withEffect(MobEffect mobEffect, RandomValueBounds randomValueBounds) {
            this.effectDurationMap.put(mobEffect, randomValueBounds);
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetStewEffectFunction(this.getConditions(), this.effectDurationMap);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetStewEffectFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetStewEffectFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            if (!value.effectDurationMap.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (MobEffect mobEffect : value.effectDurationMap.keySet()) {
                    JsonObject jsonObject = new JsonObject();
                    ResourceLocation resourceLocation = Registry.MOB_EFFECT.getKey(mobEffect);
                    if (resourceLocation == null) {
                        throw new IllegalArgumentException("Don't know how to serialize mob effect " + mobEffect);
                    }

                    jsonObject.add("type", new JsonPrimitive(resourceLocation.toString()));
                    jsonObject.add("duration", serializationContext.serialize(value.effectDurationMap.get(mobEffect)));
                    jsonArray.add(jsonObject);
                }

                json.add("effects", jsonArray);
            }
        }

        public SetStewEffectFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            Map<MobEffect, RandomValueBounds> map = Maps.newHashMap();
            if (object.has("effects")) {
                for (JsonElement jsonElement : GsonHelper.getAsJsonArray(object, "effects")) {
                    String string = GsonHelper.getAsString(jsonElement.getAsJsonObject(), "type");
                    MobEffect mobEffect = Registry.MOB_EFFECT
                        .getOptional(new ResourceLocation(string))
                        .orElseThrow(() -> new JsonSyntaxException("Unknown mob effect '" + string + "'"));
                    RandomValueBounds randomValueBounds = GsonHelper.getAsObject(
                        jsonElement.getAsJsonObject(), "duration", deserializationContext, RandomValueBounds.class
                    );
                    map.put(mobEffect, randomValueBounds);
                }
            }

            return new SetStewEffectFunction(conditions, map);
        }
    }
}

