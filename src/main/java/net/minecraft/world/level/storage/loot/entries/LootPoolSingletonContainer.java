package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class LootPoolSingletonContainer extends LootPoolEntryContainer {
    public static final int DEFAULT_WEIGHT = 1;
    public static final int DEFAULT_QUALITY = 0;
    protected final int weight;
    protected final int quality;
    protected final List<LootItemFunction> functions;
    final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private final LootPoolEntry entry = new EntryBase() {
        public void createItemStack(Consumer<ItemStack> consumer, LootContext lootContext) {
            LootPoolSingletonContainer.this.createItemStack(LootItemFunction.decorate(LootPoolSingletonContainer.this.compositeFunction, consumer, lootContext), lootContext);
        }
    };

    protected LootPoolSingletonContainer(int i, int j, List<LootItemCondition> list, List<LootItemFunction> list2) {
        super(list);
        this.weight = i;
        this.quality = j;
        this.functions = list2;
        this.compositeFunction = LootItemFunctions.compose(list2);
    }

    protected static <T extends LootPoolSingletonContainer> Products.P4<RecordCodecBuilder.Mu<T>, Integer, Integer, List<LootItemCondition>, List<LootItemFunction>> singletonFields(RecordCodecBuilder.Instance<T> instance) {
        return instance.group(ExtraCodecs.strictOptionalField(Codec.INT, "weight", 1).forGetter((lootPoolSingletonContainer) -> {
            return lootPoolSingletonContainer.weight;
        }), ExtraCodecs.strictOptionalField(Codec.INT, "quality", 0).forGetter((lootPoolSingletonContainer) -> {
            return lootPoolSingletonContainer.quality;
        })).and(commonFields(instance).t1()).and((App)ExtraCodecs.strictOptionalField(LootItemFunctions.CODEC.listOf(), "functions", List.of()).forGetter((lootPoolSingletonContainer) -> {
            return lootPoolSingletonContainer.functions;
        }));
    }

    public void validate(ValidationContext validationContext) {
        super.validate(validationContext);

        for(int i = 0; i < this.functions.size(); ++i) {
            ((LootItemFunction)this.functions.get(i)).validate(validationContext.forChild(".functions[" + i + "]"));
        }

    }

    protected abstract void createItemStack(Consumer<ItemStack> var1, LootContext var2);

    public boolean expand(LootContext lootContext, Consumer<LootPoolEntry> consumer) {
        if (this.canRun(lootContext)) {
            consumer.accept(this.entry);
            return true;
        } else {
            return false;
        }
    }

    public static Builder<?> simpleBuilder(EntryConstructor entryConstructor) {
        return new DummyBuilder(entryConstructor);
    }

    private static class DummyBuilder extends Builder<DummyBuilder> {
        private final EntryConstructor constructor;

        public DummyBuilder(EntryConstructor entryConstructor) {
            this.constructor = entryConstructor;
        }

        protected DummyBuilder getThis() {
            return this;
        }

        public LootPoolEntryContainer build() {
            return this.constructor.build(this.weight, this.quality, this.getConditions(), this.getFunctions());
        }
    }

    @FunctionalInterface
    protected interface EntryConstructor {
        LootPoolSingletonContainer build(int var1, int var2, List<LootItemCondition> var3, List<LootItemFunction> var4);
    }

    public abstract static class Builder<T extends Builder<T>> extends LootPoolEntryContainer.Builder<T> implements FunctionUserBuilder<T> {
        protected int weight = 1;
        protected int quality = 0;
        private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();

        public T apply(LootItemFunction.Builder builder) {
            this.functions.add((Object)builder.build());
            return (Builder)this.getThis();
        }

        protected List<LootItemFunction> getFunctions() {
            return this.functions.build();
        }

        public T setWeight(int i) {
            this.weight = i;
            return (Builder)this.getThis();
        }

        public T setQuality(int i) {
            this.quality = i;
            return (Builder)this.getThis();
        }
    }

    protected abstract class EntryBase implements LootPoolEntry {
        public int getWeight(float f) {
            return Math.max(Mth.floor((float)LootPoolSingletonContainer.this.weight + (float)LootPoolSingletonContainer.this.quality * f), 0);
        }
    }
}

