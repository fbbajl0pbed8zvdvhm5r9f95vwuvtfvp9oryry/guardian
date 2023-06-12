package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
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
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * LootItemFunction that adds an effect to any suspicious stew items. A random effect is chosen from the given map every time.
 */
public class SetStewEffectFunction extends LootItemConditionalFunction {
    final Map<MobEffect, NumberProvider> effectDurationMap;

    SetStewEffectFunction(LootItemCondition[] conditions, Map<MobEffect, NumberProvider> effectDurationMap) {
        super(conditions);
        this.effectDurationMap = ImmutableMap.copyOf(effectDurationMap);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_STEW_EFFECT;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.effectDurationMap
            .values()
            .stream()
            .flatMap(numProvider -> numProvider.getReferencedContextParams().stream())
            .collect(ImmutableSet.toImmutableSet());
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.is(Items.SUSPICIOUS_STEW) && !this.effectDurationMap.isEmpty()) {
            RandomSource randomSource = context.getRandom();
            int i = randomSource.nextInt(this.effectDurationMap.size());
            Entry<MobEffect, NumberProvider> entry = Iterables.get(this.effectDurationMap.entrySet(), i);
            MobEffect mobEffect = entry.getKey();
            int j = entry.getValue().getInt(context);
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
        private final Map<MobEffect, NumberProvider> effectDurationMap = Maps.newLinkedHashMap();

        protected SetStewEffectFunction.Builder getThis() {
            return this;
        }

        public SetStewEffectFunction.Builder withEffect(MobEffect effect, NumberProvider durationValue) {
            this.effectDurationMap.put(effect, durationValue);
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetStewEffectFunction(this.getConditions(), this.effectDurationMap);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetStewEffectFunction> {
        /**
         * Serialize the {@link SetStewEffectFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetStewEffectFunction setStewEffectFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setStewEffectFunction, serializationContext);
            if (!setStewEffectFunction.effectDurationMap.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (MobEffect mobEffect : setStewEffectFunction.effectDurationMap.keySet()) {
                    JsonObject jsonObject = new JsonObject();
                    ResourceLocation resourceLocation = BuiltInRegistries.MOB_EFFECT.getKey(mobEffect);
                    if (resourceLocation == null) {
                        throw new IllegalArgumentException("Don't know how to serialize mob effect " + mobEffect);
                    }

                    jsonObject.add("type", new JsonPrimitive(resourceLocation.toString()));
                    jsonObject.add("duration", serializationContext.serialize(setStewEffectFunction.effectDurationMap.get(mobEffect)));
                    jsonArray.add(jsonObject);
                }

                json.add("effects", jsonArray);
            }
        }

        public SetStewEffectFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            Map<MobEffect, NumberProvider> map = Maps.newLinkedHashMap();
            if (object.has("effects")) {
                for (JsonElement jsonElement : GsonHelper.getAsJsonArray(object, "effects")) {
                    String string = GsonHelper.getAsString(jsonElement.getAsJsonObject(), "type");
                    MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT
                        .getOptional(new ResourceLocation(string))
                        .orElseThrow(() -> new JsonSyntaxException("Unknown mob effect '" + string + "'"));
                    NumberProvider numberProvider = GsonHelper.getAsObject(
                        jsonElement.getAsJsonObject(), "duration", deserializationContext, NumberProvider.class
                    );
                    map.put(mobEffect, numberProvider);
                }
            }

            return new SetStewEffectFunction(conditions, map);
        }
    }
}

