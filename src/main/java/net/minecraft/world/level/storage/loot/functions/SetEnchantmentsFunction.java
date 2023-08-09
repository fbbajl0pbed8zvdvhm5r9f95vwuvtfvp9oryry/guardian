package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetEnchantmentsFunction extends LootItemConditionalFunction {
    public static final Codec<SetEnchantmentsFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(ExtraCodecs.strictOptionalField(Codec.unboundedMap(BuiltInRegistries.ENCHANTMENT.holderByNameCodec(), NumberProviders.CODEC), "enchantments", Map.of()).forGetter((setEnchantmentsFunction) -> {
            return setEnchantmentsFunction.enchantments;
        }), Codec.BOOL.fieldOf("add").orElse(false).forGetter((setEnchantmentsFunction) -> {
            return setEnchantmentsFunction.add;
        }))).apply(instance, (Function3)(SetEnchantmentsFunction::new));
    });
    private final Map<Holder<Enchantment>, NumberProvider> enchantments;
    private final boolean add;

    SetEnchantmentsFunction(List<LootItemCondition> list, Map<Holder<Enchantment>, NumberProvider> map, boolean bl) {
        super(list);
        this.enchantments = Map.copyOf(map);
        this.add = bl;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_ENCHANTMENTS;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)this.enchantments.values().stream().flatMap((numberProvider) -> {
            return numberProvider.getReferencedContextParams().stream();
        }).collect(ImmutableSet.toImmutableSet());
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Object2IntMap<Enchantment> object2IntMap = new Object2IntOpenHashMap();
        this.enchantments.forEach((holder, numberProvider) -> {
            object2IntMap.put((Enchantment)holder.value(), numberProvider.getInt(lootContext));
        });
        if (itemStack.getItem() == Items.BOOK) {
            ItemStack itemStack2 = new ItemStack(Items.ENCHANTED_BOOK);
            object2IntMap.forEach((enchantment, integer) -> {
                EnchantedBookItem.addEnchantment(itemStack2, new EnchantmentInstance(enchantment, integer));
            });
            return itemStack2;
        } else {
            Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);
            if (this.add) {
                object2IntMap.forEach((enchantment, integer) -> {
                    updateEnchantment(map, enchantment, Math.max((Integer)map.getOrDefault(enchantment, 0) + integer, 0));
                });
            } else {
                object2IntMap.forEach((enchantment, integer) -> {
                    updateEnchantment(map, enchantment, Math.max(integer, 0));
                });
            }

            EnchantmentHelper.setEnchantments(map, itemStack);
            return itemStack;
        }
    }

    private static void updateEnchantment(Map<Enchantment, Integer> map, Enchantment enchantment, int i) {
        if (i == 0) {
            map.remove(enchantment);
        } else {
            map.put(enchantment, i);
        }

    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableMap.Builder<Holder<Enchantment>, NumberProvider> enchantments;
        private final boolean add;

        public Builder() {
            this(false);
        }

        public Builder(boolean bl) {
            this.enchantments = ImmutableMap.builder();
            this.add = bl;
        }

        protected Builder getThis() {
            return this;
        }

        public Builder withEnchantment(Enchantment enchantment, NumberProvider numberProvider) {
            this.enchantments.put(enchantment.builtInRegistryHolder(), numberProvider);
            return this;
        }

        public LootItemFunction build() {
            return new SetEnchantmentsFunction(this.getConditions(), this.enchantments.build(), this.add);
        }
    }
}

