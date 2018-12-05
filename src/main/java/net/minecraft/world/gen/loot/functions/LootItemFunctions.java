package net.minecraft.world.gen.loot.functions;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_0546124;
import net.minecraft.unmapped.C_1686718;
import net.minecraft.unmapped.C_2036903;
import net.minecraft.unmapped.C_2363830;
import net.minecraft.unmapped.C_2678349;
import net.minecraft.unmapped.C_4454841;
import net.minecraft.unmapped.C_4751074;
import net.minecraft.unmapped.C_5859706;
import net.minecraft.unmapped.C_6787792;
import net.minecraft.unmapped.C_7340352;
import net.minecraft.unmapped.C_9210434;
import net.minecraft.unmapped.C_9352069;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class LootItemFunctions {
    private static final Map<Identifier, LootItemCondition.C_2492545<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootItemCondition>, LootItemCondition.C_2492545<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();
    public static final BiFunction<ItemStack, LootContext, ItemStack> f_8926916 = (itemStack, lootContext) -> itemStack;

    public static <T extends LootItemCondition> void registerSerializer(LootItemCondition.C_2492545<? extends T> c_2492545) {
        Identifier identifier = c_2492545.m_2280717();
        Class<T> class_ = (Class<T>)c_2492545.m_9145146();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item function name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item function class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, c_2492545);
        SERIALIZERS_BY_TYPE.put(class_, c_2492545);
    }

    public static LootItemCondition.C_2492545<?> getSerializer(Identifier identifier) {
        LootItemCondition.C_2492545<?> c_2492545 = SERIALIZERS_BY_ID.get(identifier);
        if (c_2492545 == null) {
            throw new IllegalArgumentException("Unknown loot item function '" + identifier + "'");
        } else {
            return c_2492545;
        }
    }

    public static <T extends LootItemCondition> LootItemCondition.C_2492545<T> getSerializer(T lootItemCondition) {
        LootItemCondition.C_2492545<T> c_2492545 = (LootItemCondition.C_2492545<T>)SERIALIZERS_BY_TYPE.get(lootItemCondition.getClass());
        if (c_2492545 == null) {
            throw new IllegalArgumentException("Unknown loot item function " + lootItemCondition);
        } else {
            return c_2492545;
        }
    }

    public static BiFunction<ItemStack, LootContext, ItemStack> m_7446558(BiFunction<ItemStack, LootContext, ItemStack>[] biFunctions) {
        switch (biFunctions.length) {
            case 0:
                return f_8926916;
            case 1:
                return biFunctions[0];
            case 2:
                BiFunction<ItemStack, LootContext, ItemStack> biFunction = biFunctions[0];
                BiFunction<ItemStack, LootContext, ItemStack> biFunction2 = biFunctions[1];
                return (itemStack, lootContext) -> biFunction2.apply(biFunction.apply(itemStack, lootContext), lootContext);
            default:
                return (itemStack, lootContext) -> {
                    for (BiFunction<ItemStack, LootContext, ItemStack> biFunctionx : biFunctions) {
                        itemStack = biFunctionx.apply(itemStack, lootContext);
                    }

                    return itemStack;
                };
        }
    }

    static {
        registerSerializer(new SetCountFunction.Serializer());
        registerSerializer(new EnchantWithLevelsFunction.Serializer());
        registerSerializer(new EnchantRandomlyFunction.Serializer());
        registerSerializer(new SetNbtFunction.Serializer());
        registerSerializer(new FurnaceSmeltFunction.Serializer());
        registerSerializer(new LootingEnchantFunction.Serializer());
        registerSerializer(new SetDamageFunction.Serializer());
        registerSerializer(new SetAttributesFunction.Serializer());
        registerSerializer(new C_7340352.C_7279058());
        registerSerializer(new C_4454841.C_4383716());
        registerSerializer(new C_5859706.C_6221354());
        registerSerializer(new C_1686718.C_8546458());
        registerSerializer(new C_4751074.C_2921708());
        registerSerializer(new C_0546124.C_5352212());
        registerSerializer(new C_9352069.C_5693163());
        registerSerializer(new C_9210434.C_4881986());
        registerSerializer(new C_2363830.C_6031240());
        registerSerializer(new C_2036903.C_6970688());
        registerSerializer(new C_6787792.C_7457762());
        registerSerializer(new C_2678349.C_9316872());
    }

    public static class Serializer implements JsonDeserializer<LootItemCondition>, JsonSerializer<LootItemCondition> {
        public LootItemCondition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "function");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "function"));

            LootItemCondition.C_2492545<?> c_2492545;
            try {
                c_2492545 = LootItemFunctions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown function '" + identifier + "'");
            }

            return c_2492545.m_1604062(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(LootItemCondition lootItemCondition, Type type, JsonSerializationContext jsonSerializationContext) {
            LootItemCondition.C_2492545<LootItemCondition> c_2492545 = LootItemFunctions.getSerializer(lootItemCondition);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("function", c_2492545.m_2280717().toString());
            c_2492545.m_3867471(jsonObject, lootItemCondition, jsonSerializationContext);
            return jsonObject;
        }
    }
}

