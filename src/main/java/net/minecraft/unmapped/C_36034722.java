package net.minecraft.unmapped;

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
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SuspiciousStewItem;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_36034722 extends LootItemFunction {
    private final Map<StatusEffect, RandomNumberBounds> f_68300758;

    private C_36034722(LootEntityProperty[] lootEntityPropertys, Map<StatusEffect, RandomNumberBounds> map) {
        super(lootEntityPropertys);
        this.f_68300758 = ImmutableMap.copyOf(map);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() == Items.SUSPICIOUS_STEW && !this.f_68300758.isEmpty()) {
            Random random = lootContext.getRandom();
            int i = random.nextInt(this.f_68300758.size());
            Entry<StatusEffect, RandomNumberBounds> entry = Iterables.get(this.f_68300758.entrySet(), i);
            StatusEffect statusEffect = entry.getKey();
            int j = entry.getValue().getInt(random);
            if (!statusEffect.isInstant()) {
                j *= 20;
            }

            SuspiciousStewItem.addEffectToItem(itemStack, statusEffect, j);
            return itemStack;
        } else {
            return itemStack;
        }
    }

    public static C_36034722.C_51448534 m_49657560() {
        return new C_36034722.C_51448534();
    }

    public static class C_15718268 extends LootItemFunction.C_95443618<C_36034722> {
        public C_15718268() {
            super(new Identifier("set_stew_effect"), C_36034722.class);
        }

        public void m_72494371(JsonObject jsonObject, C_36034722 c_36034722, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_36034722, jsonSerializationContext);
            if (!c_36034722.f_68300758.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (StatusEffect statusEffect : c_36034722.f_68300758.keySet()) {
                    JsonObject jsonObject2 = new JsonObject();
                    Identifier identifier = Registry.STATUS_EFFECT.getKey(statusEffect);
                    if (identifier == null) {
                        throw new IllegalArgumentException("Don't know how to serialize mob effect " + statusEffect);
                    }

                    jsonObject2.add("type", new JsonPrimitive(identifier.toString()));
                    jsonObject2.add("duration", jsonSerializationContext.serialize(c_36034722.f_68300758.get(statusEffect)));
                    jsonArray.add(jsonObject2);
                }

                jsonObject.add("effects", jsonArray);
            }
        }

        public C_36034722 m_48192692(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Map<StatusEffect, RandomNumberBounds> map = Maps.newHashMap();
            if (jsonObject.has("effects")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "effects")) {
                    String string = JsonUtils.getString(jsonElement.getAsJsonObject(), "type");
                    StatusEffect statusEffect = Registry.STATUS_EFFECT
                        .m_45772998(new Identifier(string))
                        .orElseThrow(() -> new JsonSyntaxException("Unknown mob effect '" + string + "'"));
                    RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(
                        jsonElement.getAsJsonObject(), "duration", jsonDeserializationContext, RandomNumberBounds.class
                    );
                    map.put(statusEffect, randomNumberBounds);
                }
            }

            return new C_36034722(lootEntityPropertys, map);
        }
    }

    public static class C_51448534 extends LootItemFunction.C_16118229<C_36034722.C_51448534> {
        private final Map<StatusEffect, RandomNumberBounds> f_49207522 = Maps.newHashMap();

        protected C_36034722.C_51448534 m_96573407() {
            return this;
        }

        public C_36034722.C_51448534 m_38369133(StatusEffect statusEffect, RandomNumberBounds randomNumberBounds) {
            this.f_49207522.put(statusEffect, randomNumberBounds);
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new C_36034722(this.m_16731334(), this.f_49207522);
        }
    }
}

