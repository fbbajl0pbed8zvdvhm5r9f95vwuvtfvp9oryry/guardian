package net.minecraft.world.gen.loot.functions;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnchantRandomlyFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private final List<Enchantment> enchantments;

    public EnchantRandomlyFunction(LootItemCondition[] lootItemConditions, @Nullable List<Enchantment> list) {
        super(lootItemConditions);
        this.enchantments = list;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        Enchantment enchantment3;
        if (this.enchantments != null && !this.enchantments.isEmpty()) {
            enchantment3 = this.enchantments.get(random.nextInt(this.enchantments.size()));
        } else {
            List<Enchantment> list = Lists.newArrayList();

            for (Enchantment enchantment : Enchantment.REGISTRY) {
                if (itemStack.getItem() == Items.BOOK || enchantment.canEnchant(itemStack)) {
                    list.add(enchantment);
                }
            }

            if (list.isEmpty()) {
                LOGGER.warn("Couldn't find a compatible enchantment for {}", new Object[]{itemStack});
                return itemStack;
            }

            enchantment3 = list.get(random.nextInt(list.size()));
        }

        int i = MathHelper.nextInt(random, enchantment3.getMinLevel(), enchantment3.getMaxLevel());
        if (itemStack.getItem() == Items.BOOK) {
            itemStack.setItem(Items.ENCHANTED_BOOK);
            Items.ENCHANTED_BOOK.addEnchantment(itemStack, new EnchantmentEntry(enchantment3, i));
        } else {
            itemStack.addEnchantment(enchantment3, i);
        }

        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<EnchantRandomlyFunction> {
        public Serializer() {
            super(new Identifier("enchant_randomly"), EnchantRandomlyFunction.class);
        }

        public void serialize(JsonObject jsonObject, EnchantRandomlyFunction enchantRandomlyFunction, JsonSerializationContext jsonSerializationContext) {
            if (enchantRandomlyFunction.enchantments != null && !enchantRandomlyFunction.enchantments.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (Enchantment enchantment : enchantRandomlyFunction.enchantments) {
                    Identifier identifier = Enchantment.REGISTRY.getKey(enchantment);
                    if (identifier == null) {
                        throw new IllegalArgumentException("Don't know how to serialize enchantment " + enchantment);
                    }

                    jsonArray.add(new JsonPrimitive(identifier.toString()));
                }

                jsonObject.add("enchantments", jsonArray);
            }
        }

        public EnchantRandomlyFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            List<Enchantment> list = null;
            if (jsonObject.has("enchantments")) {
                list = Lists.newArrayList();

                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "enchantments")) {
                    String string = JsonUtils.asString(jsonElement, "enchantment");
                    Enchantment enchantment = Enchantment.REGISTRY.get(new Identifier(string));
                    if (enchantment == null) {
                        throw new JsonSyntaxException("Unknown enchantment '" + string + "'");
                    }

                    list.add(enchantment);
                }
            }

            return new EnchantRandomlyFunction(lootItemConditions, list);
        }
    }
}

