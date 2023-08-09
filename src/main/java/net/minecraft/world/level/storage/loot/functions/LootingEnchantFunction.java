package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class LootingEnchantFunction extends LootItemConditionalFunction {
    public static final int NO_LIMIT = 0;
    public static final Codec<LootingEnchantFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(NumberProviders.CODEC.fieldOf("count").forGetter((lootingEnchantFunction) -> {
            return lootingEnchantFunction.value;
        }), ExtraCodecs.strictOptionalField(Codec.INT, "limit", 0).forGetter((lootingEnchantFunction) -> {
            return lootingEnchantFunction.limit;
        }))).apply(instance, (Function3)(LootingEnchantFunction::new));
    });
    private final NumberProvider value;
    private final int limit;

    LootingEnchantFunction(List<LootItemCondition> list, NumberProvider numberProvider, int i) {
        super(list);
        this.value = numberProvider;
        this.limit = i;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.LOOTING_ENCHANT;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Sets.union(ImmutableSet.of(LootContextParams.KILLER_ENTITY), this.value.getReferencedContextParams());
    }

    private boolean hasLimit() {
        return this.limit > 0;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Entity entity = (Entity)lootContext.getParamOrNull(LootContextParams.KILLER_ENTITY);
        if (entity instanceof LivingEntity) {
            int i = EnchantmentHelper.getMobLooting((LivingEntity)entity);
            if (i == 0) {
                return itemStack;
            }

            float f = (float)i * this.value.getFloat(lootContext);
            itemStack.grow(Math.round(f));
            if (this.hasLimit() && itemStack.getCount() > this.limit) {
                itemStack.setCount(this.limit);
            }
        }

        return itemStack;
    }

    public static Builder lootingMultiplier(NumberProvider numberProvider) {
        return new Builder(numberProvider);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final NumberProvider count;
        private int limit = 0;

        public Builder(NumberProvider numberProvider) {
            this.count = numberProvider;
        }

        protected Builder getThis() {
            return this;
        }

        public Builder setLimit(int i) {
            this.limit = i;
            return this;
        }

        public LootItemFunction build() {
            return new LootingEnchantFunction(this.getConditions(), this.count, this.limit);
        }
    }
}

