package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

/**
 * LootItemFunction that applies a random enchantment to the stack. If an empty list is given, chooses from all enchantments.
 */
public class EnchantRandomlyFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<HolderSet<Enchantment>> ENCHANTMENT_SET_CODEC = BuiltInRegistries.ENCHANTMENT
        .holderByNameCodec()
        .listOf()
        .xmap(HolderSet::direct, holderSet -> holderSet.stream().toList());
    public static final Codec<EnchantRandomlyFunction> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                ExtraCodecs.strictOptionalField(ENCHANTMENT_SET_CODEC, "enchantments")
                    .forGetter(enchantRandomlyFunction -> enchantRandomlyFunction.enchantments)
            )
            .apply(instance, EnchantRandomlyFunction::new)
    );
    private final Optional<HolderSet<Enchantment>> enchantments;

    EnchantRandomlyFunction(List<LootItemCondition> conditions, Optional<HolderSet<Enchantment>> enchantments) {
        super(conditions);
        this.enchantments = enchantments;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.ENCHANT_RANDOMLY;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        RandomSource randomSource = context.getRandom();
        Optional<Holder<Enchantment>> optional = this.enchantments
            .<Holder<Enchantment>>flatMap(holderSet -> holderSet.getRandomElement(randomSource))
            .or(
                () -> {
                    boolean bl = stack.is(Items.BOOK);
                    List<Holder.Reference<Enchantment>> list = BuiltInRegistries.ENCHANTMENT
                        .holders()
                        .filter(reference -> reference.value().isDiscoverable())
                        .filter(reference -> bl || reference.value().canEnchant(stack))
                        .toList();
                    return Util.getRandomSafe(list, randomSource);
                }
            );
        if (optional.isEmpty()) {
            LOGGER.warn("Couldn't find a compatible enchantment for {}", stack);
            return stack;
        } else {
            return enchantItem(stack, optional.get().value(), randomSource);
        }
    }

    private static ItemStack enchantItem(ItemStack stack, Enchantment enchantment, RandomSource random) {
        int i = Mth.nextInt(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
        if (stack.is(Items.BOOK)) {
            stack = new ItemStack(Items.ENCHANTED_BOOK);
            EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, i));
        } else {
            stack.enchant(enchantment, i);
        }

        return stack;
    }

    public static EnchantRandomlyFunction.Builder randomEnchantment() {
        return new EnchantRandomlyFunction.Builder();
    }

    public static LootItemConditionalFunction.Builder<?> randomApplicableEnchantment() {
        return simpleBuilder(list -> new EnchantRandomlyFunction(list, Optional.empty()));
    }

    public static class Builder extends LootItemConditionalFunction.Builder<EnchantRandomlyFunction.Builder> {
        private final List<Holder<Enchantment>> enchantments = new ArrayList<>();

        protected EnchantRandomlyFunction.Builder getThis() {
            return this;
        }

        public EnchantRandomlyFunction.Builder withEnchantment(Enchantment enchantment) {
            this.enchantments.add(enchantment.builtInRegistryHolder());
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new EnchantRandomlyFunction(
                this.getConditions(), this.enchantments.isEmpty() ? Optional.empty() : Optional.of(HolderSet.direct(this.enchantments))
            );
        }
    }
}

