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

public class C_5859706 extends LootItemFunction {
    private final Map<StatusEffect, RandomNumberBounds> f_6377765;

    private C_5859706(LootEntityProperty[] lootEntityPropertys, Map<StatusEffect, RandomNumberBounds> map) {
        super(lootEntityPropertys);
        this.f_6377765 = ImmutableMap.copyOf(map);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() == Items.SUSPICIOUS_STEW && !this.f_6377765.isEmpty()) {
            Random random = lootContext.getRandom();
            int i = random.nextInt(this.f_6377765.size());
            Entry<StatusEffect, RandomNumberBounds> entry = Iterables.get(this.f_6377765.entrySet(), i);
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

    public static C_5859706.C_0512121 m_6281271() {
        return new C_5859706.C_0512121();
    }

    public static class C_0512121 extends LootItemFunction.C_0997128<C_5859706.C_0512121> {
        private final Map<StatusEffect, RandomNumberBounds> f_7366839 = Maps.newHashMap();

        protected C_5859706.C_0512121 m_4423247() {
            return this;
        }

        public C_5859706.C_0512121 m_8925867(StatusEffect statusEffect, RandomNumberBounds randomNumberBounds) {
            this.f_7366839.put(statusEffect, randomNumberBounds);
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new C_5859706(this.m_2146175(), this.f_7366839);
        }
    }

    public static class C_6221354 extends LootItemFunction.C_2184782<C_5859706> {
        public C_6221354() {
            super(new Identifier("set_stew_effect"), C_5859706.class);
        }

        public void m_3867471(JsonObject jsonObject, C_5859706 c_5859706, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_5859706, jsonSerializationContext);
            if (!c_5859706.f_6377765.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (StatusEffect statusEffect : c_5859706.f_6377765.keySet()) {
                    JsonObject jsonObject2 = new JsonObject();
                    Identifier identifier = Registry.STATUS_EFFECT.getKey(statusEffect);
                    if (identifier == null) {
                        throw new IllegalArgumentException("Don't know how to serialize mob effect " + statusEffect);
                    }

                    jsonObject2.add("type", new JsonPrimitive(identifier.toString()));
                    jsonObject2.add("duration", jsonSerializationContext.serialize(c_5859706.f_6377765.get(statusEffect)));
                    jsonArray.add(jsonObject2);
                }

                jsonObject.add("effects", jsonArray);
            }
        }

        public C_5859706 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Map<StatusEffect, RandomNumberBounds> map = Maps.newHashMap();
            if (jsonObject.has("effects")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "effects")) {
                    String string = JsonUtils.getString(jsonElement.getAsJsonObject(), "type");
                    StatusEffect statusEffect = Registry.STATUS_EFFECT
                        .m_6375686(new Identifier(string))
                        .orElseThrow(() -> new JsonSyntaxException("Unknown mob effect '" + string + "'"));
                    RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(
                        jsonElement.getAsJsonObject(), "duration", jsonDeserializationContext, RandomNumberBounds.class
                    );
                    map.put(statusEffect, randomNumberBounds);
                }
            }

            return new C_5859706(lootEntityPropertys, map);
        }
    }
}

