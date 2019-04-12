package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public class ItemPredicate {
    public static final ItemPredicate ANY = new ItemPredicate();
    @Nullable
    private final Tag<Item> tag;
    @Nullable
    private final Item item;
    private final NumberPredicate.Ints count;
    private final NumberPredicate.Ints durability;
    private final EnchantmentPredicate[] enchantments;
    @Nullable
    private final Potion potion;
    private final NbtPredicate nbt;

    public ItemPredicate() {
        this.tag = null;
        this.item = null;
        this.potion = null;
        this.count = NumberPredicate.Ints.ANY;
        this.durability = NumberPredicate.Ints.ANY;
        this.enchantments = new EnchantmentPredicate[0];
        this.nbt = NbtPredicate.ANY;
    }

    public ItemPredicate(
        @Nullable Tag<Item> tag,
        @Nullable Item item,
        NumberPredicate.Ints ints,
        NumberPredicate.Ints ints2,
        EnchantmentPredicate[] enchantmentPredicates,
        @Nullable Potion potion,
        NbtPredicate nbtPredicate
    ) {
        this.tag = tag;
        this.item = item;
        this.count = ints;
        this.durability = ints2;
        this.enchantments = enchantmentPredicates;
        this.potion = potion;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ItemStack itemStack) {
        if (this == ANY) {
            return true;
        }

        if (this.tag != null && !this.tag.contains(itemStack.getItem())) {
            return false;
        }

        if (this.item != null && itemStack.getItem() != this.item) {
            return false;
        }

        if (!this.count.test(itemStack.getSize())) {
            return false;
        }

        if (!this.durability.isAny() && !itemStack.isDamageable()) {
            return false;
        }

        if (!this.durability.test(itemStack.getMaxDamage() - itemStack.getDamage())) {
            return false;
        }

        if (!this.nbt.matches(itemStack)) {
            return false;
        }

        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);

        for (int i = 0; i < this.enchantments.length; i++) {
            if (!this.enchantments[i].matches(map)) {
                return false;
            }
        }

        Potion potion = PotionUtils.getPotion(itemStack);
        return this.potion == null || this.potion == potion;
    }

    public static ItemPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "item");
            NumberPredicate.Ints ints = NumberPredicate.Ints.fromJson(jsonObject.get("count"));
            NumberPredicate.Ints ints2 = NumberPredicate.Ints.fromJson(jsonObject.get("durability"));
            if (jsonObject.has("data")) {
                throw new JsonParseException("Disallowed data tag found");
            }

            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            Item item = null;
            if (jsonObject.has("item")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "item"));
                item = Registry.ITEM.m_45772998(identifier).orElseThrow(() -> new JsonSyntaxException("Unknown item id '" + identifier + "'"));
            }

            Tag<Item> tag = null;
            if (jsonObject.has("tag")) {
                Identifier identifier2 = new Identifier(JsonUtils.getString(jsonObject, "tag"));
                tag = ItemTags.getAll().get(identifier2);
                if (tag == null) {
                    throw new JsonSyntaxException("Unknown item tag '" + identifier2 + "'");
                }
            }

            EnchantmentPredicate[] enchantmentPredicates = EnchantmentPredicate.fromJsonArray(jsonObject.get("enchantments"));
            Potion potion = null;
            if (jsonObject.has("potion")) {
                Identifier identifier3 = new Identifier(JsonUtils.getString(jsonObject, "potion"));
                potion = Registry.POTION.m_45772998(identifier3).orElseThrow(() -> new JsonSyntaxException("Unknown potion '" + identifier3 + "'"));
            }

            return new ItemPredicate(tag, item, ints, ints2, enchantmentPredicates, potion, nbtPredicate);
        } else {
            return ANY;
        }
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (this.item != null) {
            jsonObject.addProperty("item", Registry.ITEM.getKey(this.item).toString());
        }

        if (this.tag != null) {
            jsonObject.addProperty("tag", this.tag.getId().toString());
        }

        jsonObject.add("count", this.count.toJson());
        jsonObject.add("durability", this.durability.toJson());
        jsonObject.add("nbt", this.nbt.toJson());
        if (this.enchantments.length > 0) {
            JsonArray jsonArray = new JsonArray();

            for (EnchantmentPredicate enchantmentPredicate : this.enchantments) {
                jsonArray.add(enchantmentPredicate.toJson());
            }

            jsonObject.add("enchantments", jsonArray);
        }

        if (this.potion != null) {
            jsonObject.addProperty("potion", Registry.POTION.getKey(this.potion).toString());
        }

        return jsonObject;
    }

    public static ItemPredicate[] fromJsonArray(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonArray jsonArray = JsonUtils.asJsonArray(jsonElement, "items");
            ItemPredicate[] itemPredicates = new ItemPredicate[jsonArray.size()];

            for (int i = 0; i < itemPredicates.length; i++) {
                itemPredicates[i] = fromJson(jsonArray.get(i));
            }

            return itemPredicates;
        } else {
            return new ItemPredicate[0];
        }
    }

    public static class Builder {
        private final List<EnchantmentPredicate> enchantments = Lists.newArrayList();
        @Nullable
        private Item item;
        @Nullable
        private Tag<Item> tag;
        private NumberPredicate.Ints count = NumberPredicate.Ints.ANY;
        private NumberPredicate.Ints durability = NumberPredicate.Ints.ANY;
        @Nullable
        private Potion potion;
        private NbtPredicate nbt = NbtPredicate.ANY;

        private Builder() {
        }

        public static ItemPredicate.Builder item() {
            return new ItemPredicate.Builder();
        }

        public ItemPredicate.Builder of(ItemLike itemLike) {
            this.item = itemLike.asItem();
            return this;
        }

        public ItemPredicate.Builder of(Tag<Item> tag) {
            this.tag = tag;
            return this;
        }

        public ItemPredicate.Builder withCount(NumberPredicate.Ints ints) {
            this.count = ints;
            return this;
        }

        public ItemPredicate.Builder m_09833517(NbtCompound nbtCompound) {
            this.nbt = new NbtPredicate(nbtCompound);
            return this;
        }

        public ItemPredicate.Builder m_72064536(EnchantmentPredicate enchantmentPredicate) {
            this.enchantments.add(enchantmentPredicate);
            return this;
        }

        public ItemPredicate build() {
            return new ItemPredicate(
                this.tag, this.item, this.count, this.durability, this.enchantments.toArray(new EnchantmentPredicate[0]), this.potion, this.nbt
            );
        }
    }
}

