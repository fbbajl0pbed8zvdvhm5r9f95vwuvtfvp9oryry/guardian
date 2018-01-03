package net.minecraft.advancement.criterion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class EnchantmentPredicate {
    public static final EnchantmentPredicate ANY = new EnchantmentPredicate();
    private final Enchantment enchantment;
    private final NumberPredicate level;

    public EnchantmentPredicate() {
        this.enchantment = null;
        this.level = NumberPredicate.ANY;
    }

    public EnchantmentPredicate(@Nullable Enchantment enchantment, NumberPredicate numberPredicate) {
        this.enchantment = enchantment;
        this.level = numberPredicate;
    }

    public boolean matches(Map<Enchantment, Integer> map) {
        if (this.enchantment != null) {
            if (!map.containsKey(this.enchantment)) {
                return false;
            }

            int i = map.get(this.enchantment);
            if (this.level != null && !this.level.matches(i)) {
                return false;
            }
        } else if (this.level != null) {
            for (Integer integer : map.values()) {
                if (this.level.matches(integer.intValue())) {
                    return true;
                }
            }

            return false;
        }

        return true;
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        if (this.enchantment != null) {
            jsonObject.addProperty("enchantment", Enchantment.REGISTRY.getKey(this.enchantment).toString());
        }

        jsonObject.add("levels", this.level.toJson());
        return jsonObject;
    }

    public static EnchantmentPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "enchantment");
            Enchantment enchantment = null;
            if (jsonObject.has("enchantment")) {
                Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "enchantment"));
                enchantment = Enchantment.REGISTRY.get(identifier);
                if (enchantment == null) {
                    throw new JsonSyntaxException("Unknown enchantment '" + identifier + "'");
                }
            }

            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("levels"));
            return new EnchantmentPredicate(enchantment, numberPredicate);
        } else {
            return ANY;
        }
    }

    public static EnchantmentPredicate[] fromJsonArray(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonArray jsonArray = JsonUtils.asJsonArray(jsonElement, "enchantments");
            EnchantmentPredicate[] enchantmentPredicates = new EnchantmentPredicate[jsonArray.size()];

            for (int i = 0; i < enchantmentPredicates.length; i++) {
                enchantmentPredicates[i] = fromJson(jsonArray.get(i));
            }

            return enchantmentPredicates;
        } else {
            return new EnchantmentPredicate[0];
        }
    }
}

