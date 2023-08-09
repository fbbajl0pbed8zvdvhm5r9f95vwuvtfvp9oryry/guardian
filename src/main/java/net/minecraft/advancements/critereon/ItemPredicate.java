package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;

public record ItemPredicate(Optional<TagKey<Item>> tag, Optional<HolderSet<Item>> items, MinMaxBounds.Ints count, MinMaxBounds.Ints durability, List<EnchantmentPredicate> enchantments, List<EnchantmentPredicate> storedEnchantments, Optional<Holder<Potion>> potion, Optional<NbtPredicate> nbt) {
    private static final Codec<HolderSet<Item>> ITEMS_CODEC;
    public static final Codec<ItemPredicate> CODEC;

    public ItemPredicate(Optional<TagKey<Item>> optional, Optional<HolderSet<Item>> optional2, MinMaxBounds.Ints ints, MinMaxBounds.Ints ints2, List<EnchantmentPredicate> list, List<EnchantmentPredicate> list2, Optional<Holder<Potion>> optional3, Optional<NbtPredicate> optional4) {
        this.tag = optional;
        this.items = optional2;
        this.count = ints;
        this.durability = ints2;
        this.enchantments = list;
        this.storedEnchantments = list2;
        this.potion = optional3;
        this.nbt = optional4;
    }

    static Optional<ItemPredicate> of(Optional<TagKey<Item>> optional, Optional<HolderSet<Item>> optional2, MinMaxBounds.Ints ints, MinMaxBounds.Ints ints2, List<EnchantmentPredicate> list, List<EnchantmentPredicate> list2, Optional<Holder<Potion>> optional3, Optional<NbtPredicate> optional4) {
        return optional.isEmpty() && optional2.isEmpty() && ints.isAny() && ints2.isAny() && list.isEmpty() && list2.isEmpty() && optional3.isEmpty() && optional4.isEmpty() ? Optional.empty() : Optional.of(new ItemPredicate(optional, optional2, ints, ints2, list, list2, optional3, optional4));
    }

    public boolean matches(ItemStack itemStack) {
        if (this.tag.isPresent() && !itemStack.is((TagKey)this.tag.get())) {
            return false;
        } else if (this.items.isPresent() && !itemStack.is((HolderSet)this.items.get())) {
            return false;
        } else if (!this.count.matches(itemStack.getCount())) {
            return false;
        } else if (!this.durability.isAny() && !itemStack.isDamageableItem()) {
            return false;
        } else if (!this.durability.matches(itemStack.getMaxDamage() - itemStack.getDamageValue())) {
            return false;
        } else if (this.nbt.isPresent() && !((NbtPredicate)this.nbt.get()).matches(itemStack)) {
            return false;
        } else {
            Map map2;
            Iterator var3;
            EnchantmentPredicate enchantmentPredicate2;
            if (!this.enchantments.isEmpty()) {
                map2 = EnchantmentHelper.deserializeEnchantments(itemStack.getEnchantmentTags());
                var3 = this.enchantments.iterator();

                while(var3.hasNext()) {
                    enchantmentPredicate2 = (EnchantmentPredicate)var3.next();
                    if (!enchantmentPredicate2.containedIn(map2)) {
                        return false;
                    }
                }
            }

            if (!this.storedEnchantments.isEmpty()) {
                map2 = EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(itemStack));
                var3 = this.storedEnchantments.iterator();

                while(var3.hasNext()) {
                    enchantmentPredicate2 = (EnchantmentPredicate)var3.next();
                    if (!enchantmentPredicate2.containedIn(map2)) {
                        return false;
                    }
                }
            }

            return !this.potion.isPresent() || ((Holder)this.potion.get()).value() == PotionUtils.getPotion(itemStack);
        }
    }

    public static Optional<ItemPredicate> fromJson(@Nullable JsonElement jsonElement) {
        return jsonElement != null && !jsonElement.isJsonNull() ? Optional.of((ItemPredicate)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new)) : Optional.empty();
    }

    public JsonElement serializeToJson() {
        return (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new);
    }

    public static JsonElement serializeToJsonArray(List<ItemPredicate> list) {
        return (JsonElement)Util.getOrThrow(CODEC.listOf().encodeStart(JsonOps.INSTANCE, list), IllegalStateException::new);
    }

    public static List<ItemPredicate> fromJsonArray(@Nullable JsonElement jsonElement) {
        return jsonElement != null && !jsonElement.isJsonNull() ? (List)Util.getOrThrow(CODEC.listOf().parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new) : List.of();
    }

    public Optional<TagKey<Item>> tag() {
        return this.tag;
    }

    public Optional<HolderSet<Item>> items() {
        return this.items;
    }

    public MinMaxBounds.Ints count() {
        return this.count;
    }

    public MinMaxBounds.Ints durability() {
        return this.durability;
    }

    public List<EnchantmentPredicate> enchantments() {
        return this.enchantments;
    }

    public List<EnchantmentPredicate> storedEnchantments() {
        return this.storedEnchantments;
    }

    public Optional<Holder<Potion>> potion() {
        return this.potion;
    }

    public Optional<NbtPredicate> nbt() {
        return this.nbt;
    }

    static {
        ITEMS_CODEC = BuiltInRegistries.ITEM.holderByNameCodec().listOf().xmap(HolderSet::direct, (holderSet) -> {
            return holderSet.stream().toList();
        });
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.strictOptionalField(TagKey.codec(Registries.ITEM), "tag").forGetter(ItemPredicate::tag), ExtraCodecs.strictOptionalField(ITEMS_CODEC, "items").forGetter(ItemPredicate::items), ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "count", MinMaxBounds.Ints.ANY).forGetter(ItemPredicate::count), ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "durability", MinMaxBounds.Ints.ANY).forGetter(ItemPredicate::durability), ExtraCodecs.strictOptionalField(EnchantmentPredicate.CODEC.listOf(), "enchantments", List.of()).forGetter(ItemPredicate::enchantments), ExtraCodecs.strictOptionalField(EnchantmentPredicate.CODEC.listOf(), "stored_enchantments", List.of()).forGetter(ItemPredicate::storedEnchantments), ExtraCodecs.strictOptionalField(BuiltInRegistries.POTION.holderByNameCodec(), "potion").forGetter(ItemPredicate::potion), ExtraCodecs.strictOptionalField(NbtPredicate.CODEC, "nbt").forGetter(ItemPredicate::nbt)).apply(instance, (Function8)(ItemPredicate::new));
        });
    }

    public static class Builder {
        private final ImmutableList.Builder<EnchantmentPredicate> enchantments = ImmutableList.builder();
        private final ImmutableList.Builder<EnchantmentPredicate> storedEnchantments = ImmutableList.builder();
        private Optional<HolderSet<Item>> items = Optional.empty();
        private Optional<TagKey<Item>> tag = Optional.empty();
        private MinMaxBounds.Ints count;
        private MinMaxBounds.Ints durability;
        private Optional<Holder<Potion>> potion;
        private Optional<NbtPredicate> nbt;

        private Builder() {
            this.count = MinMaxBounds.Ints.ANY;
            this.durability = MinMaxBounds.Ints.ANY;
            this.potion = Optional.empty();
            this.nbt = Optional.empty();
        }

        public static Builder item() {
            return new Builder();
        }

        public Builder of(ItemLike... itemLikes) {
            this.items = Optional.of(HolderSet.direct((itemLike) -> {
                return itemLike.asItem().builtInRegistryHolder();
            }, (Object[])itemLikes));
            return this;
        }

        public Builder of(TagKey<Item> tagKey) {
            this.tag = Optional.of(tagKey);
            return this;
        }

        public Builder withCount(MinMaxBounds.Ints ints) {
            this.count = ints;
            return this;
        }

        public Builder hasDurability(MinMaxBounds.Ints ints) {
            this.durability = ints;
            return this;
        }

        public Builder isPotion(Potion potion) {
            this.potion = Optional.of(potion.builtInRegistryHolder());
            return this;
        }

        public Builder hasNbt(CompoundTag compoundTag) {
            this.nbt = Optional.of(new NbtPredicate(compoundTag));
            return this;
        }

        public Builder hasEnchantment(EnchantmentPredicate enchantmentPredicate) {
            this.enchantments.add((Object)enchantmentPredicate);
            return this;
        }

        public Builder hasStoredEnchantment(EnchantmentPredicate enchantmentPredicate) {
            this.storedEnchantments.add((Object)enchantmentPredicate);
            return this;
        }

        public Optional<ItemPredicate> build() {
            return ItemPredicate.of(this.tag, this.items, this.count, this.durability, this.enchantments.build(), this.storedEnchantments.build(), this.potion, this.nbt);
        }
    }
}

