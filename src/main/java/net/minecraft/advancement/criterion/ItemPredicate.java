package net.minecraft.advancement.criterion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
import net.minecraft.util.JsonUtils;

public class ItemPredicate {
    public static final ItemPredicate ANY = new ItemPredicate();
    private final Item item;
    private final Integer metadata;
    private final NumberPredicate count;
    private final NumberPredicate durability;
    private final EnchantmentPredicate[] enchantments;
    private final Potion potion;
    private final NbtPredicate nbt;

    public ItemPredicate() {
        this.item = null;
        this.metadata = null;
        this.potion = null;
        this.count = NumberPredicate.ANY;
        this.durability = NumberPredicate.ANY;
        this.enchantments = new EnchantmentPredicate[0];
        this.nbt = NbtPredicate.ANY;
    }

    public ItemPredicate(
        @Nullable Item item,
        @Nullable Integer integer,
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        EnchantmentPredicate[] enchantmentPredicates,
        @Nullable Potion potion,
        NbtPredicate nbtPredicate
    ) {
        this.item = item;
        this.metadata = integer;
        this.count = numberPredicate;
        this.durability = numberPredicate2;
        this.enchantments = enchantmentPredicates;
        this.potion = potion;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ItemStack itemStack) {
        if (this.item != null && itemStack.getItem() != this.item) {
            return false;
        }

        if (this.metadata != null && itemStack.getMetadata() != this.metadata) {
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
            Integer integer = jsonObject.has("data") ? JsonUtils.getInteger(jsonObject, "data") : null;
            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            Item item = null;
            if (jsonObject.has("item")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "item"));
                item = Item.REGISTRY.get(identifier);
                if (item == null) {
                    throw new JsonSyntaxException("Unknown item id '" + identifier + "'");
                }
            }

            EnchantmentPredicate[] enchantmentPredicates = EnchantmentPredicate.fromJsonArray(jsonObject.get("enchantments"));
            Potion potion = null;
            if (jsonObject.has("potion")) {
                Identifier identifier2 = new Identifier(JsonUtils.getString(jsonObject, "potion"));
                if (!Potion.REGISTRY.containsKey(identifier2)) {
                    throw new JsonSyntaxException("Unknown potion '" + identifier2 + "'");
                }

                potion = Potion.REGISTRY.get(identifier2);
            }

            return new ItemPredicate(item, integer, numberPredicate, numberPredicate2, enchantmentPredicates, potion, nbtPredicate);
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

