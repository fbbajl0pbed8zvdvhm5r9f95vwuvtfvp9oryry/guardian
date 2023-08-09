package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.App;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

public class EnchantRandomlyFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<HolderSet<Enchantment>> ENCHANTMENT_SET_CODEC;
    public static final Codec<EnchantRandomlyFunction> CODEC;
    private final Optional<HolderSet<Enchantment>> enchantments;

    EnchantRandomlyFunction(List<LootItemCondition> list, Optional<HolderSet<Enchantment>> optional) {
        super(list);
        this.enchantments = optional;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.ENCHANT_RANDOMLY;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        RandomSource randomSource = lootContext.getRandom();
        Optional<Holder<Enchantment>> optional = this.enchantments.flatMap((holderSet) -> {
            return holderSet.getRandomElement(randomSource);
        }).or(() -> {
            boolean bl = itemStack.is(Items.BOOK);
            List<Holder.Reference<Enchantment>> list = BuiltInRegistries.ENCHANTMENT.holders().filter((reference) -> {
                return ((Enchantment)reference.value()).isDiscoverable();
            }).filter((reference) -> {
                return bl || ((Enchantment)reference.value()).canEnchant(itemStack);
            }).toList();
            return Util.getRandomSafe(list, randomSource);
        });
        if (optional.isEmpty()) {
            LOGGER.warn((String)"Couldn't find a compatible enchantment for {}", (Object)itemStack);
            return itemStack;
        } else {
            return enchantItem(itemStack, (Enchantment)((Holder)optional.get()).value(), randomSource);
        }
    }

    private static ItemStack enchantItem(ItemStack itemStack, Enchantment enchantment, RandomSource randomSource) {
        int i = Mth.nextInt(randomSource, enchantment.getMinLevel(), enchantment.getMaxLevel());
        if (itemStack.is(Items.BOOK)) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
            EnchantedBookItem.addEnchantment(itemStack, new EnchantmentInstance(enchantment, i));
        } else {
            itemStack.enchant(enchantment, i);
        }

        return itemStack;
    }

    public static Builder randomEnchantment() {
        return new Builder();
    }

    public static LootItemConditionalFunction.Builder<?> randomApplicableEnchantment() {
        return simpleBuilder((list) -> {
            return new EnchantRandomlyFunction(list, Optional.empty());
        });
    }

    static {
        ENCHANTMENT_SET_CODEC = BuiltInRegistries.ENCHANTMENT.holderByNameCodec().listOf().xmap(HolderSet::direct, (holderSet) -> {
            return holderSet.stream().toList();
        });
        CODEC = RecordCodecBuilder.create((instance) -> {
            return commonFields(instance).and((App)ExtraCodecs.strictOptionalField(ENCHANTMENT_SET_CODEC, "enchantments").forGetter((enchantRandomlyFunction) -> {
                return enchantRandomlyFunction.enchantments;
            })).apply(instance, (BiFunction)(EnchantRandomlyFunction::new));
        });
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final List<Holder<Enchantment>> enchantments = new ArrayList();

        protected Builder getThis() {
            return this;
        }

        public Builder withEnchantment(Enchantment enchantment) {
            this.enchantments.add(enchantment.builtInRegistryHolder());
            return this;
        }

        public LootItemFunction build() {
            return new EnchantRandomlyFunction(this.getConditions(), this.enchantments.isEmpty() ? Optional.empty() : Optional.of(HolderSet.direct(this.enchantments)));
        }
    }
}

