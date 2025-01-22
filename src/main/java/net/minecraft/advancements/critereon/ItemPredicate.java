package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public record ItemPredicate(
    Optional<HolderSet<Item>> items,
    MinMaxBounds.Ints count,
    DataComponentExactPredicate components,
    Map<DataComponentPredicate.Type<?>, DataComponentPredicate> subPredicates
) implements Predicate<ItemStack> {
    public static final Codec<ItemPredicate> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("items").forGetter(ItemPredicate::items),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY).forGetter(ItemPredicate::count),
                DataComponentExactPredicate.CODEC.optionalFieldOf("components", DataComponentExactPredicate.EMPTY).forGetter(ItemPredicate::components),
                DataComponentPredicate.CODEC.optionalFieldOf("predicates", Map.of()).forGetter(ItemPredicate::subPredicates)
            )
            .apply(instance, ItemPredicate::new)
    );

    public boolean test(ItemStack itemStack) {
        if (this.items.isPresent() && !itemStack.is(this.items.get())) {
            return false;
        }

        if (!this.count.matches(itemStack.getCount())) {
            return false;
        }

        if (!this.components.test(itemStack)) {
            return false;
        }

        for (DataComponentPredicate dataComponentPredicate : this.subPredicates.values()) {
            if (!dataComponentPredicate.matches(itemStack)) {
                return false;
            }
        }

        return true;
    }

    public static class Builder {
        private Optional<HolderSet<Item>> items = Optional.empty();
        private MinMaxBounds.Ints count = MinMaxBounds.Ints.ANY;
        private DataComponentExactPredicate components = DataComponentExactPredicate.EMPTY;
        private final ImmutableMap.Builder<DataComponentPredicate.Type<?>, DataComponentPredicate> subPredicates = ImmutableMap.builder();

        private Builder() {
        }

        public static ItemPredicate.Builder item() {
            return new ItemPredicate.Builder();
        }

        public ItemPredicate.Builder of(HolderGetter<Item> holderGetter, ItemLike... itemLikes) {
            this.items = Optional.of(HolderSet.direct(itemLike -> itemLike.asItem().builtInRegistryHolder(), itemLikes));
            return this;
        }

        public ItemPredicate.Builder of(HolderGetter<Item> holderGetter, TagKey<Item> tagKey) {
            this.items = Optional.of(holderGetter.getOrThrow(tagKey));
            return this;
        }

        public ItemPredicate.Builder withCount(MinMaxBounds.Ints ints) {
            this.count = ints;
            return this;
        }

        public <T extends DataComponentPredicate> ItemPredicate.Builder withSubPredicate(DataComponentPredicate.Type<T> type, T dataComponentPredicate) {
            this.subPredicates.put(type, dataComponentPredicate);
            return this;
        }

        public ItemPredicate.Builder hasComponents(DataComponentExactPredicate dataComponentExactPredicate) {
            this.components = dataComponentExactPredicate;
            return this;
        }

        public ItemPredicate build() {
            return new ItemPredicate(this.items, this.count, this.components, this.subPredicates.build());
        }
    }
}

