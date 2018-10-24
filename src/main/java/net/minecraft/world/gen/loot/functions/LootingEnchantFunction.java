package net.minecraft.world.gen.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class LootingEnchantFunction extends LootItemFunction {
    private final RandomNumberBounds count;
    private final int limit;

    private LootingEnchantFunction(LootEntityProperty[] lootEntityPropertys, RandomNumberBounds randomNumberBounds, int i) {
        super(lootEntityPropertys);
        this.count = randomNumberBounds;
        this.limit = i;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.KILLER_ENTITY);
    }

    private boolean m_43015345() {
        return this.limit > 0;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Entity entity = lootContext.m_16290666(LootContextParameters.KILLER_ENTITY);
        if (entity instanceof LivingEntity) {
            int i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
            if (i == 0) {
                return itemStack;
            }

            float f = i * this.count.getFloat(lootContext.getRandom());
            itemStack.increase(Math.round(f));
            if (this.m_43015345() && itemStack.getSize() > this.limit) {
                itemStack.setSize(this.limit);
            }
        }

        return itemStack;
    }

    public static LootingEnchantFunction.C_90917033 m_06127909(RandomNumberBounds randomNumberBounds) {
        return new LootingEnchantFunction.C_90917033(randomNumberBounds);
    }

    public static class C_90917033 extends LootItemFunction.C_16118229<LootingEnchantFunction.C_90917033> {
        private final RandomNumberBounds f_22540178;
        private int f_52589678 = 0;

        public C_90917033(RandomNumberBounds randomNumberBounds) {
            this.f_22540178 = randomNumberBounds;
        }

        protected LootingEnchantFunction.C_90917033 m_19724208() {
            return this;
        }

        public LootingEnchantFunction.C_90917033 m_93922428(int i) {
            this.f_52589678 = i;
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new LootingEnchantFunction(this.m_16731334(), this.f_22540178, this.f_52589678);
        }
    }

    public static class Serializer extends LootItemFunction.C_95443618<LootingEnchantFunction> {
        protected Serializer() {
            super(new Identifier("looting_enchant"), LootingEnchantFunction.class);
        }

        public void m_45771959(JsonObject jsonObject, LootingEnchantFunction lootingEnchantFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, lootingEnchantFunction, jsonSerializationContext);
            jsonObject.add("count", jsonSerializationContext.serialize(lootingEnchantFunction.count));
            if (lootingEnchantFunction.m_43015345()) {
                jsonObject.add("limit", jsonSerializationContext.serialize(lootingEnchantFunction.limit));
            }
        }

        public LootingEnchantFunction m_02140533(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "limit", 0);
            return new LootingEnchantFunction(
                lootEntityPropertys, JsonUtils.deserialize(jsonObject, "count", jsonDeserializationContext, RandomNumberBounds.class), i
            );
        }
    }
}

