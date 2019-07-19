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
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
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

public class SetStewEffectFunction extends LootItemConditionalFunction {
    private final Map<MobEffect, RandomValueBounds> effectDurationMap;

    private SetStewEffectFunction(LootItemCondition[] lootItemConditions, Map<MobEffect, RandomValueBounds> map) {
        super(lootItemConditions);
        this.effectDurationMap = ImmutableMap.copyOf(map);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() == Items.SUSPICIOUS_STEW && !this.effectDurationMap.isEmpty()) {
            Random random = lootContext.getRandom();
            int i = random.nextInt(this.effectDurationMap.size());
            Map.Entry<MobEffect, RandomValueBounds> entry = (Map.Entry)Iterables.get(this.effectDurationMap.entrySet(), i);
            MobEffect mobEffect = (MobEffect)entry.getKey();
            int j = ((RandomValueBounds)entry.getValue()).getInt(random);
            if (!mobEffect.isInstantenous()) {
                j *= 20;
            }

            SuspiciousStewItem.saveMobEffect(itemStack, mobEffect, j);
            return itemStack;
        } else {
            return itemStack;
        }
    }

    public static Builder stewEffect() {
        return new Builder();
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetStewEffectFunction> {
        public Serializer() {
            super(new ResourceLocation("set_stew_effect"), SetStewEffectFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetStewEffectFunction setStewEffectFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)setStewEffectFunction, jsonSerializationContext);
            if (!setStewEffectFunction.effectDurationMap.isEmpty()) {
                JsonArray jsonArray = new JsonArray();
                Iterator var5 = setStewEffectFunction.effectDurationMap.keySet().iterator();

                while(var5.hasNext()) {
                    MobEffect mobEffect = (MobEffect)var5.next();
                    JsonObject jsonObject2 = new JsonObject();
                    ResourceLocation resourceLocation = Registry.MOB_EFFECT.getKey(mobEffect);
                    if (resourceLocation == null) {
                        throw new IllegalArgumentException("Don't know how to serialize mob effect " + mobEffect);
                    }

                    jsonObject2.add("type", new JsonPrimitive(resourceLocation.toString()));
                    jsonObject2.add("duration", jsonSerializationContext.serialize(setStewEffectFunction.effectDurationMap.get(mobEffect)));
                    jsonArray.add((JsonElement)jsonObject2);
                }

                jsonObject.add("effects", jsonArray);
            }

        }

        public SetStewEffectFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            Map<MobEffect, RandomValueBounds> map = Maps.newHashMap();
            if (jsonObject.has("effects")) {
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "effects");
                Iterator var6 = jsonArray.iterator();

                while(var6.hasNext()) {
                    JsonElement jsonElement = (JsonElement)var6.next();
                    String string = GsonHelper.getAsString(jsonElement.getAsJsonObject(), "type");
                    MobEffect mobEffect = (MobEffect)Registry.MOB_EFFECT.getOptional(new ResourceLocation(string)).orElseThrow(() -> {
                        return new JsonSyntaxException("Unknown mob effect '" + string + "'");
                    });
                    RandomValueBounds randomValueBounds = (RandomValueBounds)GsonHelper.getAsObject(jsonElement.getAsJsonObject(), "duration", jsonDeserializationContext, RandomValueBounds.class);
                    map.put(mobEffect, randomValueBounds);
                }
            }

            return new SetStewEffectFunction(lootItemConditions, map);
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Map<MobEffect, RandomValueBounds> effectDurationMap = Maps.newHashMap();

        protected Builder getThis() {
            return this;
        }

        public Builder withEffect(MobEffect mobEffect, RandomValueBounds randomValueBounds) {
            this.effectDurationMap.put(mobEffect, randomValueBounds);
            return this;
        }

        public LootItemFunction build() {
            return new SetStewEffectFunction(this.getConditions(), this.effectDurationMap);
        }
    }
}

