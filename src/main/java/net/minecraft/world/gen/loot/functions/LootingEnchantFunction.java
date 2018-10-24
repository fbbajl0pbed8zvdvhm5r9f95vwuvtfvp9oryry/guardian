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
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.KILLER_ENTITY);
    }

    private boolean m_2961104() {
        return this.limit > 0;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Entity entity = lootContext.m_9437712(LootContextParameters.KILLER_ENTITY);
        if (entity instanceof LivingEntity) {
            int i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
            if (i == 0) {
                return itemStack;
            }

            float f = i * this.count.getFloat(lootContext.getRandom());
            itemStack.increase(Math.round(f));
            if (this.m_2961104() && itemStack.getSize() > this.limit) {
                itemStack.setSize(this.limit);
            }
        }

        return itemStack;
    }

    public static LootingEnchantFunction.C_4509190 m_7035844(RandomNumberBounds randomNumberBounds) {
        return new LootingEnchantFunction.C_4509190(randomNumberBounds);
    }

    public static class C_4509190 extends LootItemFunction.C_0997128<LootingEnchantFunction.C_4509190> {
        private final RandomNumberBounds f_3636126;
        private int f_3145536 = 0;

        public C_4509190(RandomNumberBounds randomNumberBounds) {
            this.f_3636126 = randomNumberBounds;
        }

        protected LootingEnchantFunction.C_4509190 m_4423247() {
            return this;
        }

        public LootingEnchantFunction.C_4509190 m_3537163(int i) {
            this.f_3145536 = i;
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new LootingEnchantFunction(this.m_2146175(), this.f_3636126, this.f_3145536);
        }
    }

    public static class Serializer extends LootItemFunction.C_2184782<LootingEnchantFunction> {
        protected Serializer() {
            super(new Identifier("looting_enchant"), LootingEnchantFunction.class);
        }

        public void m_6694184(JsonObject jsonObject, LootingEnchantFunction lootingEnchantFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, lootingEnchantFunction, jsonSerializationContext);
            jsonObject.add("count", jsonSerializationContext.serialize(lootingEnchantFunction.count));
            if (lootingEnchantFunction.m_2961104()) {
                jsonObject.add("limit", jsonSerializationContext.serialize(lootingEnchantFunction.limit));
            }
        }

        public LootingEnchantFunction m_2226714(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "limit", 0);
            return new LootingEnchantFunction(
                lootEntityPropertys, JsonUtils.deserialize(jsonObject, "count", jsonDeserializationContext, RandomNumberBounds.class), i
            );
        }
    }
}

