package net.minecraft.advancement.criterion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.util.JsonUtils;

public class ItemPredicate {
    public static final ItemPredicate ANY = new ItemPredicate();
    @Nullable
    private final Tag<Item> tag;
    @Nullable
    private final Item item;
    private final NumberPredicate count;
    private final NumberPredicate durability;
    private final EnchantmentPredicate[] enchantments;
    @Nullable
    private final Potion potion;
    private final NbtPredicate nbt;

    public ItemPredicate() {
        this.tag = null;
        this.item = null;
        this.potion = null;
        this.count = NumberPredicate.ANY;
        this.durability = NumberPredicate.ANY;
        this.enchantments = new EnchantmentPredicate[0];
        this.nbt = NbtPredicate.ANY;
    }

    public ItemPredicate(
        @Nullable Tag<Item> tag,
        @Nullable Item item,
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        EnchantmentPredicate[] enchantmentPredicates,
        @Nullable Potion potion,
        NbtPredicate nbtPredicate
    ) {
        this.tag = tag;
        this.item = item;
        this.count = numberPredicate;
        this.durability = numberPredicate2;
        this.enchantments = enchantmentPredicates;
        this.potion = potion;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ItemStack itemStack) {
        if (this.tag != null && !this.tag.contains(itemStack.getItem())) {
            return false;
        }

        if (this.item != null && itemStack.getItem() != this.item) {
            return false;
        }

        if (!this.count.matches(itemStack.getSize())) {
            return false;
        }

        if (this.durability != NumberPredicate.ANY && !itemStack.isDamageable()) {
            return false;
        }

        if (!this.durability.matches(itemStack.getMaxDamage() - itemStack.getDamage())) {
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
            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("count"));
            NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("durability"));
            if (jsonObject.has("data")) {
                throw new JsonParseException("Disallowed data tag found");
            }

            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            Item item = null;
            if (jsonObject.has("item")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "item"));
                item = Item.REGISTRY.get(identifier);
                if (item == null) {
                    throw new JsonSyntaxException("Unknown item id '" + identifier + "'");
                }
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
                if (!Potion.REGISTRY.containsKey(identifier3)) {
                    throw new JsonSyntaxException("Unknown potion '" + identifier3 + "'");
                }

                potion = Potion.REGISTRY.get(identifier3);
            }

            return new ItemPredicate(tag, item, numberPredicate, numberPredicate2, enchantmentPredicates, potion, nbtPredicate);
        } else {
            return ANY;
        }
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
}

