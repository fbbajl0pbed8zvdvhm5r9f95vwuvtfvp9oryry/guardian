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
import net.minecraft.unmapped.C_18321779;
import net.minecraft.unmapped.C_21188872;
import net.minecraft.unmapped.C_36034722;
import net.minecraft.unmapped.C_37094534;
import net.minecraft.unmapped.C_48880818;
import net.minecraft.unmapped.C_55466442;
import net.minecraft.unmapped.C_56494039;
import net.minecraft.unmapped.C_72191628;
import net.minecraft.unmapped.C_74391760;
import net.minecraft.unmapped.C_84681933;
import net.minecraft.unmapped.C_89068746;
import net.minecraft.unmapped.C_89673415;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class LootItemFunctions {
    private static final Map<Identifier, LootItemCondition.C_14810642<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootItemCondition>, LootItemCondition.C_14810642<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();
    public static final BiFunction<ItemStack, LootContext, ItemStack> f_95715501 = (itemStack, lootContext) -> itemStack;

    public static <T extends LootItemCondition> void registerSerializer(LootItemCondition.C_14810642<? extends T> c_14810642) {
        Identifier identifier = c_14810642.m_64880151();
        Class<T> class_ = (Class<T>)c_14810642.m_92055396();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item function name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item function class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, c_14810642);
        SERIALIZERS_BY_TYPE.put(class_, c_14810642);
    }

    public static LootItemCondition.C_14810642<?> getSerializer(Identifier identifier) {
        LootItemCondition.C_14810642<?> c_14810642 = SERIALIZERS_BY_ID.get(identifier);
        if (c_14810642 == null) {
            throw new IllegalArgumentException("Unknown loot item function '" + identifier + "'");
        } else {
            return c_14810642;
        }
    }

    public static <T extends LootItemCondition> LootItemCondition.C_14810642<T> getSerializer(T lootItemCondition) {
        LootItemCondition.C_14810642<T> c_14810642 = (LootItemCondition.C_14810642<T>)SERIALIZERS_BY_TYPE.get(lootItemCondition.getClass());
        if (c_14810642 == null) {
            throw new IllegalArgumentException("Unknown loot item function " + lootItemCondition);
        } else {
            return c_14810642;
        }
    }

    public static BiFunction<ItemStack, LootContext, ItemStack> m_56479855(BiFunction<ItemStack, LootContext, ItemStack>[] biFunctions) {
        switch (biFunctions.length) {
            case 0:
                return f_95715501;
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
        registerSerializer(new C_56494039.C_69617555());
        registerSerializer(new C_21188872.C_43001445());
        registerSerializer(new C_36034722.C_15718268());
        registerSerializer(new C_55466442.C_22439234());
        registerSerializer(new C_48880818.C_30989123());
        registerSerializer(new C_18321779.C_79326572());
        registerSerializer(new C_89068746.C_83285506());
        registerSerializer(new C_89673415.C_95225258());
        registerSerializer(new C_74391760.C_05062147());
        registerSerializer(new C_37094534.C_95186482());
        registerSerializer(new C_84681933.C_58755975());
        registerSerializer(new C_72191628.C_15812670());
    }

    public static class Serializer implements JsonDeserializer<LootItemCondition>, JsonSerializer<LootItemCondition> {
        public LootItemCondition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "function");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "function"));

            LootItemCondition.C_14810642<?> c_14810642;
            try {
                c_14810642 = LootItemFunctions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown function '" + identifier + "'");
            }

            return c_14810642.m_33571652(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(LootItemCondition lootItemCondition, Type type, JsonSerializationContext jsonSerializationContext) {
            LootItemCondition.C_14810642<LootItemCondition> c_14810642 = LootItemFunctions.getSerializer(lootItemCondition);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("function", c_14810642.m_64880151().toString());
            c_14810642.m_62133965(jsonObject, lootItemCondition, jsonSerializationContext);
            return jsonObject;
        }
    }
}

