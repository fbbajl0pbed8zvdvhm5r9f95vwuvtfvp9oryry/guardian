package net.minecraft.world.gen.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnchantRandomlyFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<Enchantment> enchantments;

    private EnchantRandomlyFunction(LootEntityProperty[] lootEntityPropertys, Collection<Enchantment> collection) {
        super(lootEntityPropertys);
        this.enchantments = ImmutableList.copyOf(collection);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();
        Enchantment enchantment2;
        if (this.enchantments.isEmpty()) {
            List<Enchantment> list = Lists.newArrayList();

            for (Enchantment enchantment : Registry.ENCHANTMENT) {
                if (itemStack.getItem() == Items.BOOK || enchantment.canEnchant(itemStack)) {
                    list.add(enchantment);
                }
            }

            if (list.isEmpty()) {
                LOGGER.warn("Couldn't find a compatible enchantment for {}", itemStack);
                return itemStack;
            }

            enchantment2 = list.get(random.nextInt(list.size()));
        } else {
            enchantment2 = this.enchantments.get(random.nextInt(this.enchantments.size()));
        }

        int i = MathHelper.nextInt(random, enchantment2.getMinLevel(), enchantment2.getMaxLevel());
        if (itemStack.getItem() == Items.BOOK) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
            EnchantedBookItem.addEnchantment(itemStack, new EnchantmentEntry(enchantment2, i));
        } else {
            itemStack.addEnchantment(enchantment2, i);
        }

        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_23200015() {
        return m_79190698(lootEntityPropertys -> new EnchantRandomlyFunction(lootEntityPropertys, ImmutableList.of()));
    }

    public static class Serializer extends LootItemFunction.C_95443618<EnchantRandomlyFunction> {
        public Serializer() {
            super(new Identifier("enchant_randomly"), EnchantRandomlyFunction.class);
        }

        public void m_47451813(JsonObject jsonObject, EnchantRandomlyFunction enchantRandomlyFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, enchantRandomlyFunction, jsonSerializationContext);
            if (!enchantRandomlyFunction.enchantments.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (Enchantment enchantment : enchantRandomlyFunction.enchantments) {
                    Identifier identifier = Registry.ENCHANTMENT.getKey(enchantment);
                    if (identifier == null) {
                        throw new IllegalArgumentException("Don't know how to serialize enchantment " + enchantment);
                    }

                    jsonArray.add(new JsonPrimitive(identifier.toString()));
                }

                jsonObject.add("enchantments", jsonArray);
            }
        }

        public EnchantRandomlyFunction m_40290827(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            List<Enchantment> list = Lists.newArrayList();
            if (jsonObject.has("enchantments")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "enchantments")) {
                    String string = JsonUtils.asString(jsonElement, "enchantment");
                    Enchantment enchantment = Registry.ENCHANTMENT.getOrDefault(new Identifier(string));
                    if (enchantment == null) {
                        throw new JsonSyntaxException("Unknown enchantment '" + string + "'");
                    }

                    list.add(enchantment);
                }
            }

            return new EnchantRandomlyFunction(lootEntityPropertys, list);
        }
    }
}

