package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnchantRandomlyFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<Enchantment> enchantments;

    private EnchantRandomlyFunction(LootItemCondition[] lootItemConditions, Collection<Enchantment> collection) {
        super(lootItemConditions);
        this.enchantments = ImmutableList.copyOf(collection);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Random random = lootContext.getRandom();
        Enchantment enchantment3;
        if (this.enchantments.isEmpty()) {
            List<Enchantment> list = Lists.newArrayList();
            Iterator var6 = Registry.ENCHANTMENT.iterator();

            label32:
            while(true) {
                Enchantment enchantment;
                do {
                    if (!var6.hasNext()) {
                        if (list.isEmpty()) {
                            LOGGER.warn((String)"Couldn't find a compatible enchantment for {}", (Object)itemStack);
                            return itemStack;
                        }

                        enchantment3 = (Enchantment)list.get(random.nextInt(list.size()));
                        break label32;
                    }

                    enchantment = (Enchantment)var6.next();
                } while(itemStack.getItem() != Items.BOOK && !enchantment.canEnchant(itemStack));

                list.add(enchantment);
            }
        } else {
            enchantment3 = (Enchantment)this.enchantments.get(random.nextInt(this.enchantments.size()));
        }

        int i = Mth.nextInt(random, enchantment3.getMinLevel(), enchantment3.getMaxLevel());
        if (itemStack.getItem() == Items.BOOK) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
            EnchantedBookItem.addEnchantment(itemStack, new EnchantmentInstance(enchantment3, i));
        } else {
            itemStack.enchant(enchantment3, i);
        }

        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> randomApplicableEnchantment() {
        return simpleBuilder((lootItemConditions) -> {
            return new EnchantRandomlyFunction(lootItemConditions, ImmutableList.of());
        });
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<EnchantRandomlyFunction> {
        public Serializer() {
            super(new ResourceLocation("enchant_randomly"), EnchantRandomlyFunction.class);
        }

        public void serialize(JsonObject jsonObject, EnchantRandomlyFunction enchantRandomlyFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)enchantRandomlyFunction, jsonSerializationContext);
            if (!enchantRandomlyFunction.enchantments.isEmpty()) {
                JsonArray jsonArray = new JsonArray();
                Iterator var5 = enchantRandomlyFunction.enchantments.iterator();

                while(var5.hasNext()) {
                    Enchantment enchantment = (Enchantment)var5.next();
                    ResourceLocation resourceLocation = Registry.ENCHANTMENT.getKey(enchantment);
                    if (resourceLocation == null) {
                        throw new IllegalArgumentException("Don't know how to serialize enchantment " + enchantment);
                    }

                    jsonArray.add((JsonElement)(new JsonPrimitive(resourceLocation.toString())));
                }

                jsonObject.add("enchantments", jsonArray);
            }

        }

        public EnchantRandomlyFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            List<Enchantment> list = Lists.newArrayList();
            if (jsonObject.has("enchantments")) {
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "enchantments");
                Iterator var6 = jsonArray.iterator();

                while(var6.hasNext()) {
                    JsonElement jsonElement = (JsonElement)var6.next();
                    String string = GsonHelper.convertToString(jsonElement, "enchantment");
                    Enchantment enchantment = (Enchantment)Registry.ENCHANTMENT.getOptional(new ResourceLocation(string)).orElseThrow(() -> {
                        return new JsonSyntaxException("Unknown enchantment '" + string + "'");
                    });
                    list.add(enchantment);
                }
            }

            return new EnchantRandomlyFunction(lootItemConditions, list);
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Set<Enchantment> enchantments = Sets.newHashSet();

        protected Builder getThis() {
            return this;
        }

        public Builder withEnchantment(Enchantment enchantment) {
            this.enchantments.add(enchantment);
            return this;
        }

        public LootItemFunction build() {
            return new EnchantRandomlyFunction(this.getConditions(), this.enchantments);
        }
    }
}

