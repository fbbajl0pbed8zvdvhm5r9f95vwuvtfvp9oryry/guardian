package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * LootItemFunction that sets a stack's enchantments. If {@code add} is set, will add to any already existing enchantment levels instead of replacing them (ignored for enchanted books).
 */
public class SetEnchantmentsFunction extends LootItemConditionalFunction {
    final Map<Enchantment, NumberProvider> enchantments;
    final boolean add;

    SetEnchantmentsFunction(LootItemCondition[] conditions, Map<Enchantment, NumberProvider> enchantmentLevels, boolean add) {
        super(conditions);
        this.enchantments = ImmutableMap.copyOf(enchantmentLevels);
        this.add = add;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_ENCHANTMENTS;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.enchantments
            .values()
            .stream()
            .flatMap(numProvider -> numProvider.getReferencedContextParams().stream())
            .collect(ImmutableSet.toImmutableSet());
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Object2IntMap<Enchantment> object2IntMap = new Object2IntOpenHashMap<>();
        this.enchantments.forEach((enchantment2, numberProvider) -> object2IntMap.put(enchantment2, numberProvider.getInt(context)));
        if (stack.getItem() == Items.BOOK) {
            ItemStack itemStack = new ItemStack(Items.ENCHANTED_BOOK);
            object2IntMap.forEach((enchantment, lvl) -> EnchantedBookItem.addEnchantment(itemStack, new EnchantmentInstance(enchantment, lvl)));
            return itemStack;
        }

        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(stack);
        if (this.add) {
            object2IntMap.forEach((enchantment, lvl) -> updateEnchantment(map, enchantment, Math.max(map.getOrDefault(enchantment, 0) + lvl, 0)));
        } else {
            object2IntMap.forEach((enchantment, lvl) -> updateEnchantment(map, enchantment, Math.max(lvl, 0)));
        }

        EnchantmentHelper.setEnchantments(map, stack);
        return stack;
    }

    private static void updateEnchantment(Map<Enchantment, Integer> existingEnchantments, Enchantment enchantment, int level) {
        if (level == 0) {
            existingEnchantments.remove(enchantment);
        } else {
            existingEnchantments.put(enchantment, level);
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetEnchantmentsFunction.Builder> {
        private final Map<Enchantment, NumberProvider> enchantments = Maps.newHashMap();
        private final boolean add;

        public Builder() {
            this(false);
        }

        public Builder(boolean add) {
            this.add = add;
        }

        protected SetEnchantmentsFunction.Builder getThis() {
            return this;
        }

        public SetEnchantmentsFunction.Builder withEnchantment(Enchantment enchantment, NumberProvider levelProvider) {
            this.enchantments.put(enchantment, levelProvider);
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetEnchantmentsFunction(this.getConditions(), this.enchantments, this.add);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetEnchantmentsFunction> {
        /**
         * Serialize the {@link LootItemConditionalFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetEnchantmentsFunction lootItemConditionalFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, lootItemConditionalFunction, serializationContext);
            JsonObject jsonObject = new JsonObject();
            lootItemConditionalFunction.enchantments.forEach((enchantment, numProvider) -> {
                ResourceLocation resourceLocation = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
                if (resourceLocation == null) {
                    throw new IllegalArgumentException("Don't know how to serialize enchantment " + enchantment);
                }

                jsonObject.add(resourceLocation.toString(), serializationContext.serialize(numProvider));
            });
            json.add("enchantments", jsonObject);
            json.addProperty("add", lootItemConditionalFunction.add);
        }

        public SetEnchantmentsFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            Map<Enchantment, NumberProvider> map = Maps.newHashMap();
            if (object.has("enchantments")) {
                JsonObject jsonObject = GsonHelper.getAsJsonObject(object, "enchantments");

                for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                    String string = entry.getKey();
                    JsonElement jsonElement = entry.getValue();
                    Enchantment enchantment = BuiltInRegistries.ENCHANTMENT
                        .getOptional(new ResourceLocation(string))
                        .orElseThrow(() -> new JsonSyntaxException("Unknown enchantment '" + string + "'"));
                    NumberProvider numberProvider = deserializationContext.deserialize(jsonElement, NumberProvider.class);
                    map.put(enchantment, numberProvider);
                }
            }

            boolean bl = GsonHelper.getAsBoolean(object, "add", false);
            return new SetEnchantmentsFunction(conditions, map, bl);
        }
    }
}

