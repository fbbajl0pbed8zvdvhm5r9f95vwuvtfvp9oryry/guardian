package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;

public class ItemPredicate {
    public static final ItemPredicate ANY = new ItemPredicate();
    @Nullable
    private final Tag<Item> tag;
    @Nullable
    private final Set<Item> items;
    private final MinMaxBounds.Ints count;
    private final MinMaxBounds.Ints durability;
    private final EnchantmentPredicate[] enchantments;
    private final EnchantmentPredicate[] storedEnchantments;
    @Nullable
    private final Potion potion;
    private final NbtPredicate nbt;

    public ItemPredicate() {
        this.tag = null;
        this.items = null;
        this.potion = null;
        this.count = MinMaxBounds.Ints.ANY;
        this.durability = MinMaxBounds.Ints.ANY;
        this.enchantments = EnchantmentPredicate.NONE;
        this.storedEnchantments = EnchantmentPredicate.NONE;
        this.nbt = NbtPredicate.ANY;
    }

    public ItemPredicate(@Nullable Tag<Item> tag, @Nullable Set<Item> set, MinMaxBounds.Ints ints, MinMaxBounds.Ints ints2, EnchantmentPredicate[] enchantmentPredicates, EnchantmentPredicate[] enchantmentPredicates2, @Nullable Potion potion, NbtPredicate nbtPredicate) {
        this.tag = tag;
        this.items = set;
        this.count = ints;
        this.durability = ints2;
        this.enchantments = enchantmentPredicates;
        this.storedEnchantments = enchantmentPredicates2;
        this.potion = potion;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ItemStack itemStack) {
        if (this == ANY) {
            return true;
        } else if (this.tag != null && !itemStack.is(this.tag)) {
            return false;
        } else if (this.items != null && !this.items.contains(itemStack.getItem())) {
            return false;
        } else if (!this.count.matches(itemStack.getCount())) {
            return false;
        } else if (!this.durability.isAny() && !itemStack.isDamageableItem()) {
            return false;
        } else if (!this.durability.matches(itemStack.getMaxDamage() - itemStack.getDamageValue())) {
            return false;
        } else if (!this.nbt.matches(itemStack)) {
            return false;
        } else {
            Map map2;
            EnchantmentPredicate[] var3;
            int var4;
            int var5;
            EnchantmentPredicate enchantmentPredicate2;
            if (this.enchantments.length > 0) {
                map2 = EnchantmentHelper.deserializeEnchantments(itemStack.getEnchantmentTags());
                var3 = this.enchantments;
                var4 = var3.length;

                for(var5 = 0; var5 < var4; ++var5) {
                    enchantmentPredicate2 = var3[var5];
                    if (!enchantmentPredicate2.containedIn(map2)) {
                        return false;
                    }
                }
            }

            if (this.storedEnchantments.length > 0) {
                map2 = EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(itemStack));
                var3 = this.storedEnchantments;
                var4 = var3.length;

                for(var5 = 0; var5 < var4; ++var5) {
                    enchantmentPredicate2 = var3[var5];
                    if (!enchantmentPredicate2.containedIn(map2)) {
                        return false;
                    }
                }
            }

            Potion potion = PotionUtils.getPotion(itemStack);
            return this.potion == null || this.potion == potion;
        }
    }

    public static ItemPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "item");
            MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("count"));
            MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(jsonObject.get("durability"));
            if (jsonObject.has("data")) {
                throw new JsonParseException("Disallowed data tag found");
            } else {
                NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
                Set<Item> set = null;
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "items", (JsonArray)null);
                if (jsonArray != null) {
                    ImmutableSet.Builder<Item> builder = ImmutableSet.builder();
                    Iterator var8 = jsonArray.iterator();

                    while(var8.hasNext()) {
                        JsonElement jsonElement2 = (JsonElement)var8.next();
                        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.convertToString(jsonElement2, "item"));
                        builder.add((Object)((Item)Registry.ITEM.getOptional(resourceLocation).orElseThrow(() -> {
                            return new JsonSyntaxException("Unknown item id '" + resourceLocation + "'");
                        })));
                    }

                    set = builder.build();
                }

                Tag<Item> tag = null;
                if (jsonObject.has("tag")) {
                    ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "tag"));
                    tag = SerializationTags.getInstance().getTagOrThrow(Registry.ITEM_REGISTRY, resourceLocation2, (resourceLocationx) -> {
                        return new JsonSyntaxException("Unknown item tag '" + resourceLocationx + "'");
                    });
                }

                Potion potion = null;
                if (jsonObject.has("potion")) {
                    ResourceLocation resourceLocation3 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "potion"));
                    potion = (Potion)Registry.POTION.getOptional(resourceLocation3).orElseThrow(() -> {
                        return new JsonSyntaxException("Unknown potion '" + resourceLocation3 + "'");
                    });
                }

                EnchantmentPredicate[] enchantmentPredicates = EnchantmentPredicate.fromJsonArray(jsonObject.get("enchantments"));
                EnchantmentPredicate[] enchantmentPredicates2 = EnchantmentPredicate.fromJsonArray(jsonObject.get("stored_enchantments"));
                return new ItemPredicate(tag, set, ints, ints2, enchantmentPredicates, enchantmentPredicates2, potion, nbtPredicate);
            }
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            JsonArray jsonArray3;
            if (this.items != null) {
                jsonArray3 = new JsonArray();
                Iterator var3 = this.items.iterator();

                while(var3.hasNext()) {
                    Item item = (Item)var3.next();
                    jsonArray3.add(Registry.ITEM.getKey(item).toString());
                }

                jsonObject.add("items", jsonArray3);
            }

            if (this.tag != null) {
                jsonObject.addProperty("tag", SerializationTags.getInstance().getIdOrThrow(Registry.ITEM_REGISTRY, this.tag, () -> {
                    return new IllegalStateException("Unknown item tag");
                }).toString());
            }

            jsonObject.add("count", this.count.serializeToJson());
            jsonObject.add("durability", this.durability.serializeToJson());
            jsonObject.add("nbt", this.nbt.serializeToJson());
            int var5;
            EnchantmentPredicate enchantmentPredicate2;
            EnchantmentPredicate[] var7;
            int var8;
            if (this.enchantments.length > 0) {
                jsonArray3 = new JsonArray();
                var7 = this.enchantments;
                var8 = var7.length;

                for(var5 = 0; var5 < var8; ++var5) {
                    enchantmentPredicate2 = var7[var5];
                    jsonArray3.add(enchantmentPredicate2.serializeToJson());
                }

                jsonObject.add("enchantments", jsonArray3);
            }

            if (this.storedEnchantments.length > 0) {
                jsonArray3 = new JsonArray();
                var7 = this.storedEnchantments;
                var8 = var7.length;

                for(var5 = 0; var5 < var8; ++var5) {
                    enchantmentPredicate2 = var7[var5];
                    jsonArray3.add(enchantmentPredicate2.serializeToJson());
                }

                jsonObject.add("stored_enchantments", jsonArray3);
            }

            if (this.potion != null) {
                jsonObject.addProperty("potion", Registry.POTION.getKey(this.potion).toString());
            }

            return jsonObject;
        }
    }

    public static ItemPredicate[] fromJsonArray(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonArray jsonArray = GsonHelper.convertToJsonArray(jsonElement, "items");
            ItemPredicate[] itemPredicates = new ItemPredicate[jsonArray.size()];

            for(int i = 0; i < itemPredicates.length; ++i) {
                itemPredicates[i] = fromJson(jsonArray.get(i));
            }

            return itemPredicates;
        } else {
            return new ItemPredicate[0];
        }
    }

    public static class Builder {
        private final List<EnchantmentPredicate> enchantments = Lists.newArrayList();
        private final List<EnchantmentPredicate> storedEnchantments = Lists.newArrayList();
        @Nullable
        private Set<Item> items;
        @Nullable
        private Tag<Item> tag;
        private MinMaxBounds.Ints count;
        private MinMaxBounds.Ints durability;
        @Nullable
        private Potion potion;
        private NbtPredicate nbt;

        private Builder() {
            this.count = MinMaxBounds.Ints.ANY;
            this.durability = MinMaxBounds.Ints.ANY;
            this.nbt = NbtPredicate.ANY;
        }

        public static Builder item() {
            return new Builder();
        }

        public Builder of(ItemLike... itemLikes) {
            this.items = (Set)Stream.of(itemLikes).map(ItemLike::asItem).collect(ImmutableSet.toImmutableSet());
            return this;
        }

        public Builder of(Tag<Item> tag) {
            this.tag = tag;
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
            this.potion = potion;
            return this;
        }

        public Builder hasNbt(CompoundTag compoundTag) {
            this.nbt = new NbtPredicate(compoundTag);
            return this;
        }

        public Builder hasEnchantment(EnchantmentPredicate enchantmentPredicate) {
            this.enchantments.add(enchantmentPredicate);
            return this;
        }

        public Builder hasStoredEnchantment(EnchantmentPredicate enchantmentPredicate) {
            this.storedEnchantments.add(enchantmentPredicate);
            return this;
        }

        public ItemPredicate build() {
            return new ItemPredicate(this.tag, this.items, this.count, this.durability, (EnchantmentPredicate[])this.enchantments.toArray(EnchantmentPredicate.NONE), (EnchantmentPredicate[])this.storedEnchantments.toArray(EnchantmentPredicate.NONE), this.potion, this.nbt);
        }
    }
}

