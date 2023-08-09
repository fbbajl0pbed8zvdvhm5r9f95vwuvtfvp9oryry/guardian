package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record BonusLevelTableCondition(Holder<Enchantment> enchantment, List<Float> values) implements LootItemCondition {
    public static final Codec<BonusLevelTableCondition> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BuiltInRegistries.ENCHANTMENT.holderByNameCodec().fieldOf("enchantment").forGetter(BonusLevelTableCondition::enchantment), Codec.FLOAT.listOf().fieldOf("chances").forGetter(BonusLevelTableCondition::values)).apply(instance, (BiFunction)(BonusLevelTableCondition::new));
    });

    public BonusLevelTableCondition(Holder<Enchantment> holder, List<Float> list) {
        this.enchantment = holder;
        this.values = list;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.TABLE_BONUS;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    public boolean test(LootContext lootContext) {
        ItemStack itemStack = (ItemStack)lootContext.getParamOrNull(LootContextParams.TOOL);
        int i = itemStack != null ? EnchantmentHelper.getItemEnchantmentLevel((Enchantment)this.enchantment.value(), itemStack) : 0;
        float f = (Float)this.values.get(Math.min(i, this.values.size() - 1));
        return lootContext.getRandom().nextFloat() < f;
    }

    public static LootItemCondition.Builder bonusLevelFlatChance(Enchantment enchantment, float... fs) {
        List<Float> list = new ArrayList(fs.length);
        float[] var3 = fs;
        int var4 = fs.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            float f = var3[var5];
            list.add(f);
        }

        return () -> {
            return new BonusLevelTableCondition(enchantment.builtInRegistryHolder(), list);
        };
    }

    public Holder<Enchantment> enchantment() {
        return this.enchantment;
    }

    public List<Float> values() {
        return this.values;
    }
}

