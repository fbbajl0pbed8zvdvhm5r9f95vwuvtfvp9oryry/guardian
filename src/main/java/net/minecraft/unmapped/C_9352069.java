package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_9352069 extends LootItemFunction {
    private static final Map<Identifier, C_9352069.C_7852426> f_5635112 = Maps.newHashMap();
    private final Enchantment f_8501616;
    private final C_9352069.C_8359415 f_8166904;

    private C_9352069(LootEntityProperty[] lootEntityPropertys, Enchantment enchantment, C_9352069.C_8359415 c_8359415) {
        super(lootEntityPropertys);
        this.f_8501616 = enchantment;
        this.f_8166904 = c_8359415;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        ItemStack itemStack2 = lootContext.m_9437712(LootContextParameters.TOOL);
        if (itemStack2 != null) {
            int i = EnchantmentHelper.getLevel(this.f_8501616, itemStack2);
            int j = this.f_8166904.m_7904967(lootContext.getRandom(), itemStack.getSize(), i);
            itemStack.setSize(j);
        }

        return itemStack;
    }

    public static LootItemFunction.C_0997128<?> m_0648137(Enchantment enchantment, float f, int i) {
        return m_8166050(lootEntityPropertys -> new C_9352069(lootEntityPropertys, enchantment, new C_9352069.C_9266402(i, f)));
    }

    public static LootItemFunction.C_0997128<?> m_6371805(Enchantment enchantment) {
        return m_8166050(lootEntityPropertys -> new C_9352069(lootEntityPropertys, enchantment, new C_9352069.C_6438180()));
    }

    public static LootItemFunction.C_0997128<?> m_1951026(Enchantment enchantment) {
        return m_8166050(lootEntityPropertys -> new C_9352069(lootEntityPropertys, enchantment, new C_9352069.C_2956816(1)));
    }

    public static LootItemFunction.C_0997128<?> m_3965349(Enchantment enchantment, int i) {
        return m_8166050(lootEntityPropertys -> new C_9352069(lootEntityPropertys, enchantment, new C_9352069.C_2956816(i)));
    }

    static {
        f_5635112.put(C_9352069.C_9266402.f_8230909, C_9352069.C_9266402::m_5093928);
        f_5635112.put(C_9352069.C_6438180.f_8112383, C_9352069.C_6438180::m_6632499);
        f_5635112.put(C_9352069.C_2956816.f_7507657, C_9352069.C_2956816::m_6675701);
    }

    static final class C_2956816 implements C_9352069.C_8359415 {
        public static final Identifier f_7507657 = new Identifier("uniform_bonus_count");
        private final int f_2885791;

        public C_2956816(int i) {
            this.f_2885791 = i;
        }

        @Override
        public int m_7904967(Random random, int i, int j) {
            return i + random.nextInt(this.f_2885791 * j + 1);
        }

        @Override
        public void m_3434975(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("bonusMultiplier", this.f_2885791);
        }

        public static C_9352069.C_8359415 m_6675701(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = JsonUtils.getInteger(jsonObject, "bonusMultiplier");
            return new C_9352069.C_2956816(i);
        }

        @Override
        public Identifier m_5063912() {
            return f_7507657;
        }
    }

    public static class C_5693163 extends LootItemFunction.C_2184782<C_9352069> {
        public C_5693163() {
            super(new Identifier("apply_bonus"), C_9352069.class);
        }

        public void m_3867471(JsonObject jsonObject, C_9352069 c_9352069, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_9352069, jsonSerializationContext);
            jsonObject.addProperty("enchantment", Registry.ENCHANTMENT.getKey(c_9352069.f_8501616).toString());
            jsonObject.addProperty("formula", c_9352069.f_8166904.m_5063912().toString());
            JsonObject jsonObject2 = new JsonObject();
            c_9352069.f_8166904.m_3434975(jsonObject2, jsonSerializationContext);
            if (jsonObject2.size() > 0) {
                jsonObject.add("parameters", jsonObject2);
            }
        }

        public C_9352069 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "enchantment"));
            Enchantment enchantment = Registry.ENCHANTMENT.getOrDefault(identifier);
            if (enchantment == null) {
                throw new JsonParseException("Invalid enchantment id: " + identifier);
            }

            Identifier identifier2 = new Identifier(JsonUtils.getString(jsonObject, "formula"));
            C_9352069.C_7852426 c_7852426 = C_9352069.f_5635112.get(identifier2);
            if (c_7852426 == null) {
                throw new JsonParseException("Invalid formula id: " + identifier2);
            }

            C_9352069.C_8359415 c_8359415;
            if (jsonObject.has("parameters")) {
                c_8359415 = c_7852426.deserialize(JsonUtils.getJsonObject(jsonObject, "parameters"), jsonDeserializationContext);
            } else {
                c_8359415 = c_7852426.deserialize(new JsonObject(), jsonDeserializationContext);
            }

            return new C_9352069(lootEntityPropertys, enchantment, c_8359415);
        }
    }

    static final class C_6438180 implements C_9352069.C_8359415 {
        public static final Identifier f_8112383 = new Identifier("ore_drops");

        private C_6438180() {
        }

        @Override
        public int m_7904967(Random random, int i, int j) {
            if (j > 0) {
                int k = random.nextInt(j + 2) - 1;
                if (k < 0) {
                    k = 0;
                }

                return i * (k + 1);
            } else {
                return i;
            }
        }

        @Override
        public void m_3434975(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
        }

        public static C_9352069.C_8359415 m_6632499(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new C_9352069.C_6438180();
        }

        @Override
        public Identifier m_5063912() {
            return f_8112383;
        }
    }

    interface C_7852426 {
        C_9352069.C_8359415 deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }

    interface C_8359415 {
        int m_7904967(Random random, int i, int j);

        void m_3434975(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext);

        Identifier m_5063912();
    }

    static final class C_9266402 implements C_9352069.C_8359415 {
        public static final Identifier f_8230909 = new Identifier("binomial_with_bonus_count");
        private final int f_5138444;
        private final float f_0109178;

        public C_9266402(int i, float f) {
            this.f_5138444 = i;
            this.f_0109178 = f;
        }

        @Override
        public int m_7904967(Random random, int i, int j) {
            for (int k = 0; k < j + this.f_5138444; k++) {
                if (random.nextFloat() < this.f_0109178) {
                    i++;
                }
            }

            return i;
        }

        @Override
        public void m_3434975(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("extra", this.f_5138444);
            jsonObject.addProperty("probability", this.f_0109178);
        }

        public static C_9352069.C_8359415 m_5093928(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = JsonUtils.getInteger(jsonObject, "extra");
            float f = JsonUtils.getFloat(jsonObject, "probability");
            return new C_9352069.C_9266402(i, f);
        }

        @Override
        public Identifier m_5063912() {
            return f_8230909;
        }
    }
}

