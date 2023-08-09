package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import org.apache.commons.lang3.mutable.MutableInt;

public class LootPool {
    public static final Codec<LootPool> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter((lootPool) -> {
            return lootPool.entries;
        }), ExtraCodecs.strictOptionalField(LootItemConditions.CODEC.listOf(), "conditions", List.of()).forGetter((lootPool) -> {
            return lootPool.conditions;
        }), ExtraCodecs.strictOptionalField(LootItemFunctions.CODEC.listOf(), "functions", List.of()).forGetter((lootPool) -> {
            return lootPool.functions;
        }), NumberProviders.CODEC.fieldOf("rolls").forGetter((lootPool) -> {
            return lootPool.rolls;
        }), NumberProviders.CODEC.fieldOf("bonus_rolls").orElse(ConstantValue.exactly(0.0F)).forGetter((lootPool) -> {
            return lootPool.bonusRolls;
        })).apply(instance, (Function5)(LootPool::new));
    });
    private final List<LootPoolEntryContainer> entries;
    private final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositeCondition;
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private final NumberProvider rolls;
    private final NumberProvider bonusRolls;

    LootPool(List<LootPoolEntryContainer> list, List<LootItemCondition> list2, List<LootItemFunction> list3, NumberProvider numberProvider, NumberProvider numberProvider2) {
        this.entries = list;
        this.conditions = list2;
        this.compositeCondition = LootItemConditions.andConditions(list2);
        this.functions = list3;
        this.compositeFunction = LootItemFunctions.compose(list3);
        this.rolls = numberProvider;
        this.bonusRolls = numberProvider2;
    }

    private void addRandomItem(Consumer<ItemStack> consumer, LootContext lootContext) {
        RandomSource randomSource = lootContext.getRandom();
        List<LootPoolEntry> list = Lists.newArrayList();
        MutableInt mutableInt = new MutableInt();
        Iterator var6 = this.entries.iterator();

        while(var6.hasNext()) {
            LootPoolEntryContainer lootPoolEntryContainer = (LootPoolEntryContainer)var6.next();
            lootPoolEntryContainer.expand(lootContext, (lootPoolEntryx) -> {
                int i = lootPoolEntryx.getWeight(lootContext.getLuck());
                if (i > 0) {
                    list.add(lootPoolEntryx);
                    mutableInt.add(i);
                }

            });
        }

        int i = list.size();
        if (mutableInt.intValue() != 0 && i != 0) {
            if (i == 1) {
                ((LootPoolEntry)list.get(0)).createItemStack(consumer, lootContext);
            } else {
                int j = randomSource.nextInt(mutableInt.intValue());
                Iterator var8 = list.iterator();

                LootPoolEntry lootPoolEntry;
                do {
                    if (!var8.hasNext()) {
                        return;
                    }

                    lootPoolEntry = (LootPoolEntry)var8.next();
                    j -= lootPoolEntry.getWeight(lootContext.getLuck());
                } while(j >= 0);

                lootPoolEntry.createItemStack(consumer, lootContext);
            }
        }
    }

    public void addRandomItems(Consumer<ItemStack> consumer, LootContext lootContext) {
        if (this.compositeCondition.test(lootContext)) {
            Consumer<ItemStack> consumer2 = LootItemFunction.decorate(this.compositeFunction, consumer, lootContext);
            int i = this.rolls.getInt(lootContext) + Mth.floor(this.bonusRolls.getFloat(lootContext) * lootContext.getLuck());

            for(int j = 0; j < i; ++j) {
                this.addRandomItem(consumer2, lootContext);
            }

        }
    }

    public void validate(ValidationContext validationContext) {
        int k;
        for(k = 0; k < this.conditions.size(); ++k) {
            ((LootItemCondition)this.conditions.get(k)).validate(validationContext.forChild(".condition[" + k + "]"));
        }

        for(k = 0; k < this.functions.size(); ++k) {
            ((LootItemFunction)this.functions.get(k)).validate(validationContext.forChild(".functions[" + k + "]"));
        }

        for(k = 0; k < this.entries.size(); ++k) {
            ((LootPoolEntryContainer)this.entries.get(k)).validate(validationContext.forChild(".entries[" + k + "]"));
        }

        this.rolls.validate(validationContext.forChild(".rolls"));
        this.bonusRolls.validate(validationContext.forChild(".bonusRolls"));
    }

    public static Builder lootPool() {
        return new Builder();
    }

    public static class Builder implements FunctionUserBuilder<Builder>, ConditionUserBuilder<Builder> {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
        private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();
        private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();
        private NumberProvider rolls = ConstantValue.exactly(1.0F);
        private NumberProvider bonusRolls = ConstantValue.exactly(0.0F);

        public Builder setRolls(NumberProvider numberProvider) {
            this.rolls = numberProvider;
            return this;
        }

        public Builder unwrap() {
            return this;
        }

        public Builder setBonusRolls(NumberProvider numberProvider) {
            this.bonusRolls = numberProvider;
            return this;
        }

        public Builder add(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add((Object)builder.build());
            return this;
        }

        public Builder when(LootItemCondition.Builder builder) {
            this.conditions.add((Object)builder.build());
            return this;
        }

        public Builder apply(LootItemFunction.Builder builder) {
            this.functions.add((Object)builder.build());
            return this;
        }

        public LootPool build() {
            return new LootPool(this.entries.build(), this.conditions.build(), this.functions.build(), this.rolls, this.bonusRolls);
        }
    }
}

