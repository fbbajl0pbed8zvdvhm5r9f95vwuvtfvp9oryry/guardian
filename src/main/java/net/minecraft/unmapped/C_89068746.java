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

public class C_89068746 extends LootItemFunction {
    private static final Map<Identifier, C_89068746.C_10872793> f_88217837 = Maps.newHashMap();
    private final Enchantment f_08948290;
    private final C_89068746.C_39233556 f_69037568;

    private C_89068746(LootEntityProperty[] lootEntityPropertys, Enchantment enchantment, C_89068746.C_39233556 c_39233556) {
        super(lootEntityPropertys);
        this.f_08948290 = enchantment;
        this.f_69037568 = c_39233556;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.TOOL);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        ItemStack itemStack2 = lootContext.m_16290666(LootContextParameters.TOOL);
        if (itemStack2 != null) {
            int i = EnchantmentHelper.getLevel(this.f_08948290, itemStack2);
            int j = this.f_69037568.m_84628647(lootContext.getRandom(), itemStack.getSize(), i);
            itemStack.setSize(j);
        }

        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_22116478(Enchantment enchantment, float f, int i) {
        return m_79190698(lootEntityPropertys -> new C_89068746(lootEntityPropertys, enchantment, new C_89068746.C_14185169(i, f)));
    }

    public static LootItemFunction.C_16118229<?> m_34985938(Enchantment enchantment) {
        return m_79190698(lootEntityPropertys -> new C_89068746(lootEntityPropertys, enchantment, new C_89068746.C_91635734()));
    }

    public static LootItemFunction.C_16118229<?> m_77551130(Enchantment enchantment) {
        return m_79190698(lootEntityPropertys -> new C_89068746(lootEntityPropertys, enchantment, new C_89068746.C_52793594(1)));
    }

    public static LootItemFunction.C_16118229<?> m_88071939(Enchantment enchantment, int i) {
        return m_79190698(lootEntityPropertys -> new C_89068746(lootEntityPropertys, enchantment, new C_89068746.C_52793594(i)));
    }

    static {
        f_88217837.put(C_89068746.C_14185169.f_00722359, C_89068746.C_14185169::m_60444993);
        f_88217837.put(C_89068746.C_91635734.f_90530585, C_89068746.C_91635734::m_12829290);
        f_88217837.put(C_89068746.C_52793594.f_01684191, C_89068746.C_52793594::m_21058204);
    }

    interface C_10872793 {
        C_89068746.C_39233556 m_25067360(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }

    static final class C_14185169 implements C_89068746.C_39233556 {
        public static final Identifier f_00722359 = new Identifier("binomial_with_bonus_count");
        private final int f_73974472;
        private final float f_70814071;

        public C_14185169(int i, float f) {
            this.f_73974472 = i;
            this.f_70814071 = f;
        }

        @Override
        public int m_84628647(Random random, int i, int j) {
            for (int k = 0; k < j + this.f_73974472; k++) {
                if (random.nextFloat() < this.f_70814071) {
                    i++;
                }
            }

            return i;
        }

        @Override
        public void m_03864688(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("extra", this.f_73974472);
            jsonObject.addProperty("probability", this.f_70814071);
        }

        public static C_89068746.C_39233556 m_60444993(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = JsonUtils.getInteger(jsonObject, "extra");
            float f = JsonUtils.getFloat(jsonObject, "probability");
            return new C_89068746.C_14185169(i, f);
        }

        @Override
        public Identifier m_82045035() {
            return f_00722359;
        }
    }

    interface C_39233556 {
        int m_84628647(Random random, int i, int j);

        void m_03864688(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext);

        Identifier m_82045035();
    }

    static final class C_52793594 implements C_89068746.C_39233556 {
        public static final Identifier f_01684191 = new Identifier("uniform_bonus_count");
        private final int f_91795759;

        public C_52793594(int i) {
            this.f_91795759 = i;
        }

        @Override
        public int m_84628647(Random random, int i, int j) {
            return i + random.nextInt(this.f_91795759 * j + 1);
        }

        @Override
        public void m_03864688(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("bonusMultiplier", this.f_91795759);
        }

        public static C_89068746.C_39233556 m_21058204(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            int i = JsonUtils.getInteger(jsonObject, "bonusMultiplier");
            return new C_89068746.C_52793594(i);
        }

        @Override
        public Identifier m_82045035() {
            return f_01684191;
        }
    }

    public static class C_83285506 extends LootItemFunction.C_95443618<C_89068746> {
        public C_83285506() {
            super(new Identifier("apply_bonus"), C_89068746.class);
        }

        public void m_97133852(JsonObject jsonObject, C_89068746 c_89068746, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_89068746, jsonSerializationContext);
            jsonObject.addProperty("enchantment", Registry.ENCHANTMENT.getKey(c_89068746.f_08948290).toString());
            jsonObject.addProperty("formula", c_89068746.f_69037568.m_82045035().toString());
            JsonObject jsonObject2 = new JsonObject();
            c_89068746.f_69037568.m_03864688(jsonObject2, jsonSerializationContext);
            if (jsonObject2.size() > 0) {
                jsonObject.add("parameters", jsonObject2);
            }
        }

        public C_89068746 m_25858444(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "enchantment"));
            Enchantment enchantment = Registry.ENCHANTMENT.getOrDefault(identifier);
            if (enchantment == null) {
                throw new JsonParseException("Invalid enchantment id: " + identifier);
            }

            Identifier identifier2 = new Identifier(JsonUtils.getString(jsonObject, "formula"));
            C_89068746.C_10872793 c_10872793 = C_89068746.f_88217837.get(identifier2);
            if (c_10872793 == null) {
                throw new JsonParseException("Invalid formula id: " + identifier2);
            }

            C_89068746.C_39233556 c_39233556;
            if (jsonObject.has("parameters")) {
                c_39233556 = c_10872793.m_25067360(JsonUtils.getJsonObject(jsonObject, "parameters"), jsonDeserializationContext);
            } else {
                c_39233556 = c_10872793.m_25067360(new JsonObject(), jsonDeserializationContext);
            }

            return new C_89068746(lootEntityPropertys, enchantment, c_39233556);
        }
    }

    static final class C_91635734 implements C_89068746.C_39233556 {
        public static final Identifier f_90530585 = new Identifier("ore_drops");

        private C_91635734() {
        }

        @Override
        public int m_84628647(Random random, int i, int j) {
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
        public void m_03864688(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
        }

        public static C_89068746.C_39233556 m_12829290(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new C_89068746.C_91635734();
        }

        @Override
        public Identifier m_82045035() {
            return f_90530585;
        }
    }
}

